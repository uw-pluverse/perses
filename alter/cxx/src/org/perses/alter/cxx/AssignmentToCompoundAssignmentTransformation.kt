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
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * Rewrites `x = x op e` and `x = e op x` to `x op= e`, one variant per such assignment, for the ten
 * operators that have a compound form. One operand of `op` must have the same text as `x`; `op` is the
 * top-level operator of the right-hand side, so `e` is the whole other operand. It saves at least two
 * tokens. The second form changes the meaning of operators such as `-`, which is fine for a
 * reduction. CReduce has no counterpart.
 */
class AssignmentToCompoundAssignmentTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachExpression { expression ->
      if (expression is IASTBinaryExpression) {
        buildRewrite(expression)?.let { transformations.add(it) }
      }
    }
    return transformations.build()
  }

  private fun buildRewrite(assignment: IASTBinaryExpression): Transformation? {
    if (assignment.operator != IASTBinaryExpression.op_assign) {
      return null
    }
    val value = assignment.operand2 as? IASTBinaryExpression ?: return null
    val compound = COMPOUND_OPERATORS[value.operator] ?: return null
    val target = assignment.operand1 ?: return null
    val left = value.operand1 ?: return null
    val right = value.operand2 ?: return null
    val other =
      when (target.rawSignature) {
        left.rawSignature -> right
        right.rawSignature -> left
        else -> return null
      }
    val targetEnd = target.fileLocation?.nodeEnd ?: return null
    val valueEnd = value.fileLocation?.nodeEnd ?: return null
    return SingleTextReplacement(
      offset = targetEnd,
      length = valueEnd - targetEnd,
      replacement = " $compound ${other.rawSignature}",
    )
  }

  private companion object {
    val COMPOUND_OPERATORS =
      mapOf(
        IASTBinaryExpression.op_plus to "+=",
        IASTBinaryExpression.op_minus to "-=",
        IASTBinaryExpression.op_multiply to "*=",
        IASTBinaryExpression.op_divide to "/=",
        IASTBinaryExpression.op_modulo to "%=",
        IASTBinaryExpression.op_shiftLeft to "<<=",
        IASTBinaryExpression.op_shiftRight to ">>=",
        IASTBinaryExpression.op_binaryAnd to "&=",
        IASTBinaryExpression.op_binaryXor to "^=",
        IASTBinaryExpression.op_binaryOr to "|=",
      )
  }
}
