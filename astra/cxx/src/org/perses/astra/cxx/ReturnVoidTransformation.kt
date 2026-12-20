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
package org.perses.astra.cxx

import com.google.common.collect.ImmutableList
import org.eclipse.cdt.core.dom.ast.IASTDeclSpecifier
import org.eclipse.cdt.core.dom.ast.IASTDeclaration
import org.eclipse.cdt.core.dom.ast.IASTFunctionDeclarator
import org.eclipse.cdt.core.dom.ast.IASTFunctionDefinition
import org.eclipse.cdt.core.dom.ast.IASTReturnStatement
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclSpecifier
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IFunction
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * A translation of CReduce's `ReturnVoid` (clang_delta) transformation.
 *
 * It makes a non-void function return `void`: it replaces the function's return type with `void`
 * (across every declaration of that function) and strips the `return` keyword from each return
 * statement in the body, keeping the returned expression (which may have side effects). Call sites
 * are left untouched. One variant is produced per function.
 *
 * Like CReduce, the return type is replaced by deleting everything from the start of the declaration
 * up to the function name and inserting `void ` (so a leading storage-class specifier such as
 * `static` is dropped too). Validity is not required -- produced variants are filtered downstream by
 * property testing.
 */
class ReturnVoidTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  /** All declarations of one function, grouped so a single variant rewrites them together. */
  private class FunctionGroup {
    val declarators = ArrayList<IASTFunctionDeclarator>()
    val containers = ArrayList<IASTDeclaration>()
    val definitions = ArrayList<IASTFunctionDefinition>()
  }

  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    // Group declarations by function binding, keyed by first discovery for determinism. An
    // unresolved binding keys on the declarator itself, so distinct functions never merge.
    val groups = LinkedHashMap<Any, FunctionGroup>()

    fun groupFor(declarator: IASTFunctionDeclarator): FunctionGroup {
      val binding = declarator.name.resolveBinding()
      val key: Any = if (binding is IFunction) binding else declarator
      return groups.getOrPut(key) { FunctionGroup() }
    }

    translationUnit.forEachDeclaration { declaration ->
      when (declaration) {
        is IASTFunctionDefinition -> {
          val declarator = declaration.declarator
          if (!isVoidReturn(declaration.declSpecifier, declarator)) {
            groupFor(declarator).let {
              it.declarators.add(declarator)
              it.containers.add(declaration)
              it.definitions.add(declaration)
            }
          }
        }
        is IASTSimpleDeclaration -> {
          for (declarator in declaration.declarators) {
            if (declarator is IASTFunctionDeclarator &&
              !isVoidReturn(declaration.declSpecifier, declarator)
            ) {
              groupFor(declarator).let {
                it.declarators.add(declarator)
                it.containers.add(declaration)
              }
            }
          }
        }
      }
    }

    val transformations = ImmutableList.builder<Transformation>()
    for (group in groups.values) {
      buildGroupTransformation(group)?.let { transformations.add(it) }
    }
    return transformations.build()
  }

  /** True only when the return type is *confidently* `void` (so the function should be skipped). */
  private fun isVoidReturn(
    declSpecifier: IASTDeclSpecifier,
    declarator: IASTFunctionDeclarator,
  ): Boolean =
    declSpecifier is IASTSimpleDeclSpecifier &&
      declSpecifier.type == IASTSimpleDeclSpecifier.t_void &&
      declarator.pointerOperators.isEmpty()

  private fun buildGroupTransformation(group: FunctionGroup): Transformation? {
    val replacements = ArrayList<SingleTextReplacement>()
    for (i in group.declarators.indices) {
      replaceReturnTypeWithVoid(group.containers[i], group.declarators[i])
        ?.let { replacements.add(it) }
    }
    for (definition in group.definitions) {
      definition.body?.let { collectReturnKeywordRemovals(it, replacements) }
    }
    return multiReplacementOrNull(replacements)
  }

  /**
   * Replaces everything from the start of the declaration (its declaration specifier) up to the
   * function name with `void ` -- e.g. `char *foo` or `static int foo` becomes `void foo`. When the
   * return type has no source text (an implicit-int K&R function such as `foo() {}`), this becomes a
   * plain insertion of `void ` before the name.
   */
  private fun replaceReturnTypeWithVoid(
    container: IASTDeclaration,
    declarator: IASTFunctionDeclarator,
  ): SingleTextReplacement? {
    val nameStart = declarator.name.fileLocation?.nodeOffset ?: return null
    val specOffset = container.fileLocation?.nodeOffset
    val start = if (specOffset != null && specOffset < nameStart) specOffset else nameStart
    return SingleTextReplacement(offset = start, length = nameStart - start, replacement = "void ")
  }

  /** Removes the `return` keyword from every return statement reachable within [body]. */
  private fun collectReturnKeywordRemovals(
    body: IASTStatement,
    out: MutableList<SingleTextReplacement>,
  ) {
    body.forEachStatement { statement ->
      if (statement is IASTReturnStatement) {
        val location = statement.fileLocation
        if (location != null) {
          val value = statement.returnValue
          val valueOffset = value?.fileLocation?.nodeOffset
          // Delete `return` (and any trailing space up to the kept expression). With no value or
          // an unlocatable one, fall back to deleting the literal 6-char `return` keyword.
          val deleteLength =
            if (valueOffset != null && valueOffset > location.nodeOffset) {
              valueOffset - location.nodeOffset
            } else {
              RETURN_KEYWORD_LENGTH
            }
          deletion(location.nodeOffset, deleteLength)?.let { out.add(it) }
        }
      }
    }
  }

  private companion object {
    const val RETURN_KEYWORD_LENGTH = 6
  }
}
