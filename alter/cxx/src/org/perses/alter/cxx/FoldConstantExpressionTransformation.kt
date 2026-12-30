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
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTLiteralExpression
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.perses.alter.Transformation

/**
 * Replaces an integer expression made only of literals with its value: `(unsigned short)-1` becomes
 * `65535`, and `~5U + 1` becomes `4294967291U`. The value has the type of the expression, after
 * integer promotion, so this keeps the meaning, except that an undefined expression such as `1 / 0`
 * becomes defined. `sizeof` is left to [FoldBuiltinSizeofTransformation].
 *
 * One variant per expression that does not get more tokens, including those inside a larger one, as a
 * compiler bug can depend on, say, the cast in `(short)5 + 1`. `~5` stays at two tokens as `-6`, but is
 * easier to read. CReduce has no counterpart.
 */
class FoldConstantExpressionTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachExpression { expression ->
      if (!isLiteral(stripParentheses(expression)) && !isInParentheses(expression)) {
        foldedText(expression)
          ?.let { replaceNode(expression, it) }
          ?.let { transformations.add(it) }
      }
    }
    return transformations.build()
  }

  private fun foldedText(expression: IASTExpression): String? {
    val constant = IntegerConstant.evaluate(expression) ?: return null
    val literal = constant.toLiteral()
    val newTokenCount = if (constant.isNegative) 2 else 1
    if ((tokenCount(expression) ?: return null) < newTokenCount ||
      (constant.isNegative && isArrayOperand(expression))
    ) {
      return null
    }
    // `return(1+2)` and `a-(1-2)` would otherwise become `return3` and `a--1`.
    return if (constant.isNegative || !expression.rawSignature.first().isDigit()) {
      " $literal"
    } else {
      literal
    }
  }

  /** `5` or `-5`. */
  private fun isLiteral(expression: IASTExpression): Boolean =
    expression is IASTLiteralExpression ||
      (
        expression is IASTUnaryExpression &&
          expression.operator == IASTUnaryExpression.op_minus &&
          expression.operand is IASTLiteralExpression
      )

  private fun isInParentheses(expression: IASTExpression): Boolean =
    (expression.parent as? IASTUnaryExpression)?.operator == IASTUnaryExpression.op_bracketedPrimary

  private fun isArrayOperand(expression: IASTExpression): Boolean =
    (expression.parent as? IASTArraySubscriptExpression)?.arrayExpression === expression
}
