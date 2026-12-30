/*
 * Copyright (C) 2018-2026 University of Waterloo.
 *
 * This file is part of Perses.
 *
 * Perses is free software; you can redistribute it and/or modify it under the
 * terms of the GNU General Public License as published by the Free Software
 * Foundation; either version 3, or (at your option) any later version.
 *
 * Perses is distributed in the hope that it will be useful, but WITHOUT ANY
 * WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE.  See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with
 * Perses; see the file LICENSE.  If not see <http://www.gnu.org/licenses/>.
 */
package org.perses.alter.cxx

import com.google.common.collect.ImmutableList
import org.eclipse.cdt.core.dom.ast.IASTDeclaration
import org.eclipse.cdt.core.dom.ast.IASTDeclarator
import org.eclipse.cdt.core.dom.ast.IASTFunctionDefinition
import org.eclipse.cdt.core.dom.ast.IASTNode
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTStandardFunctionDeclarator
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.perses.alter.MultiTextReplacement
import org.perses.alter.Transformation

/**
 * A translation of CReduce's `MoveFunctionBody` (clang_delta `move-function-body`) transformation.
 *
 * When a function has a separate prototype declaration *and* a later, non-adjacent definition, this
 * pass moves the whole definition up to immediately after its first declaration. For example:
 *
 * ```
 * int foo();          ->   int foo();
 * int bar() { ... }        int foo() { ... }
 * int foo() { ... }        int bar() { ... }
 * ```
 *
 * One variant is produced per (first-declaration, definition) pair: the definition's source text is
 * inserted right after the first declaration's `;`, and the original definition is deleted. As
 * CReduce notes, the result may be uncompilable (the moved body can reference entities declared
 * between the prototype and the original definition site); per the //alter porting prime directive
 * that is fine — every variant is filtered by downstream property testing, so variants need not be
 * valid.
 *
 * Matching CReduce, the pass fires only when:
 * - the definition is preceded somewhere by a separate declaration of the same function, and
 * - that definition is **not** immediately preceded (as a top-level declaration) by a declaration of
 *   the same function (an already-adjacent prototype/definition needs no move).
 *
 * Grouping is keyed on the function's spelled name (syntactic, never on a resolved binding), so an
 * unresolved binding never drops or merges a pair. In C, names uniquely identify functions; C++
 * overloads sharing a name are grouped together, which at worst merges separately-named pairs and
 * never misses one. Out of scope: pairs spanning macro/`#include` boundaries (the input is one
 * in-memory file).
 */
class MoveFunctionBodyTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  private data class FunctionEvent(
    val name: String,
    val isDefinition: Boolean,
    val node: IASTNode,
  )

  /** A function's first (prototype) declaration paired with the later definition to move up to it. */
  private data class PrototypeAndDefinition(
    val prototype: IASTNode,
    val definition: IASTFunctionDefinition,
  )

  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    // First declaration node seen for each function name (its prototype, in source order).
    val firstDeclaration = LinkedHashMap<String, IASTNode>()
    // name -> its prototype and the later definition to move up; discovery-ordered for determinism.
    val pairs = LinkedHashMap<String, PrototypeAndDefinition>()
    // The name of the immediately preceding top-level function declaration, or null when the
    // previous top-level declaration was not a single function (mirrors CReduce's PrevFunctionDecl).
    var previousName: String? = null

    for (declaration in translationUnit.declarations) {
      val events = functionEvents(declaration)
      if (events.isEmpty()) {
        previousName = null
        continue
      }
      // Common case: a single function declaration/definition (a valid adjacency anchor).
      if (events.size == 1 && isSingleFunctionDeclaration(declaration, events)) {
        val event = events[0]
        previousName =
          when {
            !event.isDefinition -> {
              firstDeclaration.putIfAbsent(event.name, event.node)
              event.name
            }
            // Definition with no prior prototype, or one already adjacent to its prototype: nothing
            // to move. CReduce clears PrevFunctionDecl in both cases.
            firstDeclaration[event.name] == null -> {
              firstDeclaration[event.name] = event.node
              null
            }
            previousName == event.name -> null
            else -> {
              pairs.putIfAbsent(
                event.name,
                PrototypeAndDefinition(
                  prototype = firstDeclaration.getValue(event.name),
                  definition = event.node as IASTFunctionDefinition,
                ),
              )
              event.name
            }
          }
        continue
      }
      // Rare: several function declarators in one declaration (or mixed with non-functions). Record
      // each as a possible prototype but never treat the group as an adjacency anchor.
      for (event in events) {
        firstDeclaration.putIfAbsent(event.name, event.node)
      }
      previousName = null
    }

    val transformations = ImmutableList.builder<Transformation>()
    for ((prototype, definition) in pairs.values) {
      val definitionText = definition.rawSignature
      val insertion = insertAfterNode(prototype, "\n$definitionText") ?: continue
      val removal = deleteNode(definition) ?: continue
      transformations.add(MultiTextReplacement(ImmutableList.of(insertion, removal)))
    }
    return transformations.build()
  }

  /**
   * The function declarations introduced by a top-level [declaration], in order: one definition
   * event for an [IASTFunctionDefinition], one prototype event per named function declarator of an
   * [IASTSimpleDeclaration]. Any other declaration (variable, struct/enum, function pointer, …)
   * yields no events.
   */
  private fun functionEvents(declaration: IASTDeclaration): List<FunctionEvent> =
    when (declaration) {
      is IASTFunctionDefinition -> {
        val name = functionName(declaration.declarator)
        if (name.isNullOrEmpty()) emptyList() else listOf(FunctionEvent(name, true, declaration))
      }
      is IASTSimpleDeclaration -> {
        val events = ArrayList<FunctionEvent>()
        for (declarator in declaration.declarators) {
          if (isPrototypeDeclarator(declarator)) {
            functionName(declarator)?.takeIf { it.isNotEmpty() }?.let {
              events.add(FunctionEvent(it, false, declaration))
            }
          }
        }
        events
      }
      else -> emptyList()
    }

  /** The spelled name of a declarator, or null when it has none. */
  private fun functionName(declarator: IASTDeclarator?): String? = declarator?.name?.toString()

  /**
   * True when [declarator] declares a plain function prototype (`int foo(...)`), as opposed to a
   * function-pointer variable (`int (*fp)(...)`), which has a nested declarator holding the name.
   */
  private fun isPrototypeDeclarator(declarator: IASTNode?): Boolean =
    declarator is IASTStandardFunctionDeclarator && declarator.nestedDeclarator == null

  /** True when [declaration] is exactly one function declaration (so it can be an adjacency anchor). */
  private fun isSingleFunctionDeclaration(
    declaration: IASTDeclaration,
    events: List<FunctionEvent>,
  ): Boolean =
    when (declaration) {
      is IASTFunctionDefinition -> true
      is IASTSimpleDeclaration -> events.size == 1 && declaration.declarators.size == 1
      else -> false
    }
}
