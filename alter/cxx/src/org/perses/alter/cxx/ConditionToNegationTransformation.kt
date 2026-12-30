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
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.perses.alter.Transformation

/**
 * Replaces a comparison, `&&` or `||` by the negation of one of its operands: `a == 0` becomes `!a`
 * or `!0`. Some of these keep the meaning, such as `a == 0` to `!a`; the others change it, and
 * property testing decides. Replacing `a != 0` by `a` is left out, as the syntax-guided reducers
 * already do that.
 *
 * An operand such as `a + b` needs parentheses, and is negated only if the result still has fewer
 * tokens. CReduce has no counterpart.
 */
class ConditionToNegationTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachExpression { expression ->
      if (expression is IASTBinaryExpression && expression.operator in CONDITION_OPERATORS) {
        val left = expression.operand1
        val right = expression.operand2
        if (left != null && right != null) {
          negate(expression, kept = left, dropped = right)?.let { transformations.add(it) }
          negate(expression, kept = right, dropped = left)?.let { transformations.add(it) }
        }
      }
    }
    return transformations.build()
  }

  private fun negate(
    condition: IASTBinaryExpression,
    kept: IASTExpression,
    dropped: IASTExpression,
  ): Transformation? {
    if (kept !is IASTBinaryExpression) {
      return replaceNode(condition, "!${kept.rawSignature}")
    }
    // `(` and `)` are added on top of the `!` that takes the place of the operator.
    return if ((tokenCount(dropped) ?: 0) > 2) {
      replaceNode(condition, "!(${kept.rawSignature})")
    } else {
      null
    }
  }

  private companion object {
    val CONDITION_OPERATORS =
      setOf(
        IASTBinaryExpression.op_equals,
        IASTBinaryExpression.op_notequals,
        IASTBinaryExpression.op_lessThan,
        IASTBinaryExpression.op_lessEqual,
        IASTBinaryExpression.op_greaterThan,
        IASTBinaryExpression.op_greaterEqual,
        IASTBinaryExpression.op_logicalAnd,
        IASTBinaryExpression.op_logicalOr,
      )
  }
}
