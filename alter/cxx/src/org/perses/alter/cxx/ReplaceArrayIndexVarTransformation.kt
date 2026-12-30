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
import org.eclipse.cdt.core.dom.ast.IASTArraySubscriptExpression
import org.eclipse.cdt.core.dom.ast.IASTBinaryExpression
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTForStatement
import org.eclipse.cdt.core.dom.ast.IASTIdExpression
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.eclipse.cdt.core.dom.ast.IArrayType
import org.eclipse.cdt.core.dom.ast.IVariable
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * A translation of CReduce's `ReplaceArrayIndexVar` (clang_delta) transformation.
 *
 * For the pattern
 * ```
 * for (...; ...; i++) { ... a[i] ... }
 * ```
 * where `a` is a small (size `<= MaxSize`) one-dimensional constant-size array indexed by the loop's
 * induction variable `i`, it pins the index to a concrete constant: for each `0 <= k < size(a)` it
 * produces a variant rewriting *every* `a[i]` in the loop body to `a[k]`. One variant is produced per
 * `(loop, array, k)` triple, matching clang_delta's per-index enumeration.
 *
 * The induction variable is taken from the loop's iteration expression when it is an increment /
 * decrement (`i++`, `--i`) or a compound/plain assignment (`i += 2`, `i = ...`). Produced variants
 * need not be valid, since they are filtered downstream by property testing.
 */
class ReplaceArrayIndexVarTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachStatement { statement ->
      if (statement is IASTForStatement) {
        collectFromLoop(statement, transformations)
      }
    }
    return transformations.build()
  }

  private fun collectFromLoop(
    loop: IASTForStatement,
    transformations: ImmutableList.Builder<Transformation>,
  ) {
    val inductionVar = inductionVariable(loop.iterationExpression) ?: return
    val body = loop.body ?: return

    // Group the `array[i]` accesses (indexed by the induction var) by their constant-size array, in
    // discovery order for determinism.
    val accessesByArray = LinkedHashMap<IVariable, SizedArrayAccesses>()
    body.forEachExpression { expression ->
      if (expression !is IASTArraySubscriptExpression) return@forEachExpression
      val index = expression.argument as? IASTExpression ?: return@forEachExpression
      if (variableOf(index) != inductionVar) return@forEachExpression
      val base = unwrapExpression(expression.arrayExpression ?: return@forEachExpression)
      val arrayBinding =
        (base as? IASTIdExpression)?.name?.resolveBinding() as? IVariable
          ?: return@forEachExpression
      val size = constantArraySize(arrayBinding) ?: return@forEachExpression
      accessesByArray.getOrPut(arrayBinding) { SizedArrayAccesses(size) }.accesses.add(index)
    }

    for (sizedAccesses in accessesByArray.values) {
      for (k in 0 until sizedAccesses.size) {
        val replacements = ArrayList<SingleTextReplacement>()
        for (index in sizedAccesses.accesses) {
          replaceNode(index, k.toString())?.let { replacements.add(it) }
        }
        multiReplacementOrNull(replacements)?.let { transformations.add(it) }
      }
    }
  }

  /** A constant-size array's size paired with the induction-indexed accesses found for it. */
  private class SizedArrayAccesses(
    val size: Long,
  ) {
    val accesses = ArrayList<IASTExpression>()
  }

  /** The variable referenced by [expression] (modulo parens/casts), or null. */
  private fun variableOf(expression: IASTExpression?): IVariable? {
    val id = unwrapExpression(expression ?: return null) as? IASTIdExpression ?: return null
    return id.name.resolveBinding() as? IVariable
  }

  /**
   * The induction variable of a for-loop iteration expression `i++`/`--i`/`i += k`/`i = ...`, or null
   * when the expression is not such a single-variable update.
   */
  private fun inductionVariable(iteration: IASTExpression?): IVariable? {
    val expression = unwrapExpression(iteration ?: return null)
    return when {
      expression is IASTUnaryExpression && isIncrementDecrement(expression.operator) ->
        variableOf(expression.operand)
      expression is IASTBinaryExpression && isAssignmentOperator(expression.operator) ->
        variableOf(expression.operand1)
      else -> null
    }
  }

  /** The size of [binding] when it is a one-dimensional constant-size array with size `<= MaxSize`. */
  private fun constantArraySize(binding: IVariable): Long? {
    val arrayType = unwrapType(binding.type) as? IArrayType ?: return null
    if (unwrapType(arrayType.type) is IArrayType) return null // skip multi-dimensional arrays
    if (!arrayType.hasSize()) return null
    val size = arrayType.size?.numberValue()?.toLong() ?: return null
    return if (size in 1..MAX_SIZE) size else null
  }

  private fun isIncrementDecrement(operator: Int): Boolean =
    operator == IASTUnaryExpression.op_postFixIncr ||
      operator == IASTUnaryExpression.op_postFixDecr ||
      operator == IASTUnaryExpression.op_prefixIncr ||
      operator == IASTUnaryExpression.op_prefixDecr

  private fun isAssignmentOperator(operator: Int): Boolean =
    operator == IASTBinaryExpression.op_assign ||
      operator == IASTBinaryExpression.op_plusAssign ||
      operator == IASTBinaryExpression.op_minusAssign ||
      operator == IASTBinaryExpression.op_multiplyAssign ||
      operator == IASTBinaryExpression.op_divideAssign ||
      operator == IASTBinaryExpression.op_moduloAssign ||
      operator == IASTBinaryExpression.op_shiftLeftAssign ||
      operator == IASTBinaryExpression.op_shiftRightAssign ||
      operator == IASTBinaryExpression.op_binaryAndAssign ||
      operator == IASTBinaryExpression.op_binaryXorAssign ||
      operator == IASTBinaryExpression.op_binaryOrAssign

  private companion object {
    /** Matches clang_delta's `MaxSize` default: arrays larger than this are skipped. */
    const val MAX_SIZE = 15L
  }
}
