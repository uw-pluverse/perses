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
import org.eclipse.cdt.core.dom.ast.IASTBinaryExpression
import org.eclipse.cdt.core.dom.ast.IASTConditionalExpression
import org.eclipse.cdt.core.dom.ast.IASTDeclSpecifier
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTExpressionList
import org.eclipse.cdt.core.dom.ast.IASTFieldReference
import org.eclipse.cdt.core.dom.ast.IASTFunctionCallExpression
import org.eclipse.cdt.core.dom.ast.IASTFunctionDefinition
import org.eclipse.cdt.core.dom.ast.IASTIdExpression
import org.eclipse.cdt.core.dom.ast.IASTName
import org.eclipse.cdt.core.dom.ast.IASTNode
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTStandardFunctionDeclarator
import org.eclipse.cdt.core.dom.ast.IASTStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.eclipse.cdt.core.dom.ast.IArrayType
import org.eclipse.cdt.core.dom.ast.IBinding
import org.eclipse.cdt.core.dom.ast.ICompositeType
import org.eclipse.cdt.core.dom.ast.IField
import org.eclipse.cdt.core.dom.ast.IFunction
import org.eclipse.cdt.core.dom.ast.IPointerType
import org.eclipse.cdt.core.dom.ast.IVariable
import org.eclipse.cdt.core.dom.ast.gnu.c.ICASTKnRFunctionDeclarator
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * Replaces the uses of one variable, function or field `v` with another one, `w`. For each pair the
 * variants are:
 * - all uses of `v`, with its declaration removed if `v` is a variable that is not a parameter;
 * - all uses, keeping the declaration, whose initializer may matter;
 * - only the reads, so that the assignments to `v` become useless;
 * - each use on its own.
 *
 * `w` must be visible where it is used, not hidden by another declaration of the same name, and of the
 * same kind of type: numbers, pointers and arrays, or the same struct.
 *
 * A use is left alone if the result could depend on the evaluation order, as in `a++ + b` ->
 * `a++ + a`, or in `b + f()` -> `a + f()` for a global `a`, which `f` may write.
 *
 * Most variants have as many tokens as the original. They pay off only once other passes delete what
 * became useless, so this is not one of the passes of `AlterCxxReducer`, which would apply one variant
 * after another without such a cleanup.
 *
 * It follows the Identifier Replacement of Vulcan (OOPSLA 2023), which works on tokens and thus mixes
 * different variables of the same name, and tries every identifier for every other.
 */
class ReplaceIdentifierTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  private class Declared(
    val binding: IBinding,
    val name: String,
    val kind: String,
    /** The part of the program in which [name] can be used, from [offset] on; null for a field. */
    val scope: IASTNode?,
    val offset: Int,
    /** Null if the declaration cannot be removed. */
    val removal: SingleTextReplacement?,
  )

  private class Use(
    val name: IASTNode,
    val expression: IASTNode,
    val offset: Int,
    val isRead: Boolean,
  ) {
    /** From [expression] itself to the root. */
    val ancestors: Set<IASTNode> = ancestorsOf(expression)
  }

  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val declared = collectDeclared(translationUnit)
    val uses = collectUses(translationUnit)
    val calls = ArrayList<IASTFunctionCallExpression>()
    translationUnit.forEachExpression { if (it is IASTFunctionCallExpression) calls.add(it) }
    val mostUsedFirst = declared.sortedByDescending { uses[it.binding].orEmpty().size }

    val transformations = ImmutableList.builder<Transformation>()
    val singleUses = ArrayList<Transformation>()
    for (replaced in declared) {
      val usesOfReplaced = uses[replaced.binding] ?: continue
      for (replacement in mostUsedFirst) {
        if (replacement.binding == replaced.binding || replacement.kind != replaced.kind) {
          continue
        }
        val usesOfReplacement = uses[replacement.binding].orEmpty()
        val possible =
          usesOfReplaced.filter { use ->
            isVisible(replacement, use, declared) &&
              usesOfReplacement.none { conflicts(use, it) } &&
              (replacement.scope !== translationUnit || calls.none { mayConflict(use, it) })
          }
        val edits =
          possible.associateWith { replaceNode(it.name, replacement.name) }
        val all = possible.mapNotNull { edits[it] }
        if (all.isEmpty()) {
          continue
        }
        if (possible.size == usesOfReplaced.size) {
          replaced.removal?.let {
            // A use in the removed declaration itself goes with it.
            multiReplacementOrNull(toDisjointReplacements(listOf(it) + all))
              ?.let { variant -> transformations.add(variant) }
          }
        }
        if (all.size > 1) {
          multiReplacementOrNull(all)?.let { transformations.add(it) }
          val reads = possible.filter { it.isRead }.mapNotNull { edits[it] }
          if (reads.size in 2 until all.size) {
            multiReplacementOrNull(reads)?.let { transformations.add(it) }
          }
        }
        singleUses.addAll(all)
      }
    }
    return transformations.addAll(singleUses).build()
  }

  private fun collectDeclared(translationUnit: IASTTranslationUnit): List<Declared> {
    val declared = LinkedHashMap<IBinding, Declared>()

    fun add(
      name: IASTName,
      scope: IASTNode?,
      removal: SingleTextReplacement?,
    ) {
      val binding = name.resolveBinding() ?: return
      val offset = name.fileLocation?.nodeOffset ?: return
      if (binding.name.isNotEmpty() && binding !in declared) {
        declared[binding] =
          Declared(binding, binding.name, kindOf(binding) ?: return, scope, offset, removal)
      }
    }

    translationUnit.forEachDeclaration { declaration ->
      when (declaration) {
        is IASTFunctionDefinition -> {
          val declarator = innermostDeclarator(declaration.declarator)
          add(declarator.name, translationUnit, removal = null)
          val parameters =
            when (declarator) {
              is ICASTKnRFunctionDeclarator -> declarator.parameterNames.asList()
              is IASTStandardFunctionDeclarator ->
                declarator.parameters.map { innermostDeclarator(it.declarator).name }
              else -> emptyList()
            }
          parameters.forEach { add(it, declaration, removal = null) }
        }
        is IASTSimpleDeclaration ->
          if (declaration.declSpecifier.storageClass != IASTDeclSpecifier.sc_typedef) {
            declaration.declarators.forEachIndexed { index, declarator ->
              val name = innermostDeclarator(declarator).name
              val binding = name.resolveBinding()
              add(
                name,
                scope = if (binding is IField) null else enclosingScope(declaration),
                removal =
                  if (binding is IVariable && binding !is IField) {
                    removeDeclaratorAt(declaration, index)
                  } else {
                    null
                  },
              )
            }
          }
      }
    }
    return declared.values.toList()
  }

  private fun enclosingScope(declaration: IASTSimpleDeclaration): IASTNode {
    val owner = declaration.parent
    // A local declaration is wrapped in a statement, whose parent is the block or `for` loop.
    return if (owner is IASTStatement) owner.parent else owner
  }

  private fun collectUses(translationUnit: IASTTranslationUnit): Map<IBinding, List<Use>> {
    val uses = LinkedHashMap<IBinding, MutableList<Use>>()
    translationUnit.forEachExpression { expression ->
      val name =
        when (expression) {
          is IASTIdExpression -> expression.name
          is IASTFieldReference -> expression.fieldName
          else -> return@forEachExpression
        }
      val binding = name.resolveBinding() ?: return@forEachExpression
      val offset = name.fileLocation?.nodeOffset ?: return@forEachExpression
      uses
        .getOrPut(binding) { ArrayList() }
        .add(
          Use(name, expression, offset, isRead = !isWritten(expression)),
        )
    }
    return uses
  }

  private fun isWritten(expression: IASTNode): Boolean =
    when (val parent = expression.parent) {
      is IASTBinaryExpression ->
        parent.operand1 === expression &&
          parent.operator in ASSIGNMENT_OPERATORS
      is IASTUnaryExpression -> parent.operator in INCREMENTS_AND_DECREMENTS
      else -> false
    }

  private fun isVisible(
    replacement: Declared,
    use: Use,
    declared: List<Declared>,
  ): Boolean {
    if (replacement.scope == null) {
      return true
    }
    return isInScope(replacement, use) &&
      declared.none {
        // Of two variables with the same name, the inner one is declared later.
        it.name == replacement.name && it.offset > replacement.offset && isInScope(it, use)
      }
  }

  private fun isInScope(
    declared: Declared,
    use: Use,
  ): Boolean = declared.scope in use.ancestors && declared.offset < use.offset

  /** Whether [use] and [other] could not name the same variable without an undefined order. */
  private fun conflicts(
    use: Use,
    other: Use,
  ): Boolean {
    if (use.isRead && other.isRead) {
      return false
    }
    val common = use.ancestors.first { it in other.ancestors }
    val isAssignmentToOne =
      common is IASTBinaryExpression &&
        common.operator in ASSIGNMENT_OPERATORS &&
        (
          (common.operand1 === use.expression && other.isRead) ||
            (common.operand1 === other.expression && use.isRead)
        )
    return isUnordered(common) && !isAssignmentToOne
  }

  /** Whether [call] may write a global in the place of [use] either before or after [use]. */
  private fun mayConflict(
    use: Use,
    call: IASTFunctionCallExpression,
  ): Boolean {
    if (call in use.ancestors) {
      return false
    }
    val callAncestors = ancestorsOf(call)
    val common = use.ancestors.first { it in callAncestors }
    val isAssignedAfterCall =
      common is IASTBinaryExpression &&
        common.operator == IASTBinaryExpression.op_assign &&
        common.operand1 === use.expression
    return isUnordered(common) && !isAssignedAfterCall
  }

  /** Whether C leaves the evaluation order of the operands of [node] open. */
  private fun isUnordered(node: IASTNode): Boolean =
    when (node) {
      is IASTBinaryExpression ->
        node.operator != IASTBinaryExpression.op_logicalAnd &&
          node.operator != IASTBinaryExpression.op_logicalOr
      is IASTConditionalExpression, is IASTExpressionList -> false
      else -> node is IASTExpression
    }

  /** Two bindings can replace each other only if they have the same kind. */
  private fun kindOf(binding: IBinding): String? =
    when (binding) {
      is IFunction -> "function"
      is IField -> "field of ${binding.compositeTypeOwner?.name} ${kindOfType(binding)}"
      is IVariable -> kindOfType(binding)
      else -> null
    }

  private fun kindOfType(variable: IVariable): String =
    when (val type = unwrapType(variable.type)) {
      is IPointerType, is IArrayType -> "pointer"
      is ICompositeType -> "struct ${type.name}"
      else -> "number"
    }

  private companion object {
    fun ancestorsOf(node: IASTNode): Set<IASTNode> = generateSequence(node) { it.parent }.toSet()

    val INCREMENTS_AND_DECREMENTS =
      setOf(
        IASTUnaryExpression.op_prefixIncr,
        IASTUnaryExpression.op_prefixDecr,
        IASTUnaryExpression.op_postFixIncr,
        IASTUnaryExpression.op_postFixDecr,
      )
  }
}
