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
import org.eclipse.cdt.core.dom.ast.IASTBinaryExpression
import org.eclipse.cdt.core.dom.ast.IASTCompoundStatement
import org.eclipse.cdt.core.dom.ast.IASTConditionalExpression
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTExpressionList
import org.eclipse.cdt.core.dom.ast.IASTIfStatement
import org.eclipse.cdt.core.dom.ast.IASTNullStatement
import org.eclipse.cdt.core.dom.ast.IASTStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * Makes the `else` branch of an `if` without a real `then` branch its `then` branch:
 * `if (c) ; else s` becomes `if (c) s` and `if (!c) s`. The first is one token shorter, and property
 * testing decides whether the condition matters. A comparison is negated by its operator, `a < b` to
 * `a >= b`. The second variant is left out if the parentheses of `!(a && b)` make it larger than the
 * original. CReduce has no counterpart.
 */
class RemoveEmptyThenBranchTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachStatement { statement ->
      if (statement is IASTIfStatement) {
        collectVariants(statement).forEach { transformations.add(it) }
      }
    }
    return transformations.build()
  }

  private fun collectVariants(statement: IASTIfStatement): List<Transformation> {
    val thenClause = statement.thenClause ?: return emptyList()
    // Null in C++ for a condition that declares a variable.
    val condition = statement.conditionExpression ?: return emptyList()
    val thenOffset = thenClause.fileLocation?.nodeOffset ?: return emptyList()
    val elseOffset = statement.elseClause?.fileLocation?.nodeOffset ?: return emptyList()
    if (!isEmpty(thenClause)) {
      return emptyList()
    }
    val removal = deletion(thenOffset, elseOffset - thenOffset) ?: return emptyList()
    return listOfNotNull(
      removal,
      negate(condition, removedTokens = tokensOfEmpty(thenClause) + 1)
        ?.let { multiReplacementOrNull(listOf(it, removal)) },
    )
  }

  private fun isEmpty(statement: IASTStatement): Boolean =
    statement is IASTNullStatement ||
      (statement is IASTCompoundStatement && statement.statements.all { isEmpty(it) })

  private fun tokensOfEmpty(statement: IASTStatement): Int =
    if (statement is IASTCompoundStatement) {
      2 + statement.statements.sumOf { tokensOfEmpty(it) }
    } else {
      1
    }

  private fun negate(
    condition: IASTExpression,
    removedTokens: Int,
  ): SingleTextReplacement? {
    if (condition is IASTUnaryExpression && condition.operator == IASTUnaryExpression.op_not) {
      return replaceNode(condition, condition.operand.rawSignature)
    }
    if (condition is IASTBinaryExpression) {
      NEGATED_COMPARISONS[condition.operator]?.let {
        val left = condition.operand1.rawSignature
        return replaceNode(condition, "$left $it ${condition.operand2.rawSignature}")
      }
    }
    val needsParentheses =
      condition is IASTBinaryExpression ||
        condition is IASTConditionalExpression ||
        condition is IASTExpressionList
    val text = condition.rawSignature
    return when {
      !needsParentheses -> replaceNode(condition, "!$text")
      removedTokens >= 3 -> replaceNode(condition, "!($text)")
      else -> null
    }
  }

  private companion object {
    val NEGATED_COMPARISONS =
      mapOf(
        IASTBinaryExpression.op_equals to "!=",
        IASTBinaryExpression.op_notequals to "==",
        IASTBinaryExpression.op_lessThan to ">=",
        IASTBinaryExpression.op_lessEqual to ">",
        IASTBinaryExpression.op_greaterThan to "<=",
        IASTBinaryExpression.op_greaterEqual to "<",
      )
  }
}
