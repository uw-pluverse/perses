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
import org.eclipse.cdt.core.dom.ast.IASTConditionalExpression
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTExpressionList
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.perses.astra.Transformation

/**
 * Drops one of the three parts of `c ? b : a` and joins the other two by `||` or `&&`:
 * - without `b`: `c || a`
 * - without `a`: `c && b`
 * - without `c`: `b || a` and `b && a`, as either operator can be the right one here
 *
 * Most of these change the meaning, and property testing decides. Keeping only one part is left
 * out, as the syntax-guided reducers already do that. A variant is offered only if it has fewer
 * tokens, which can fail when an operand needs parentheses. CReduce has no counterpart.
 */
class ConditionalToLogicalTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachExpression { expression ->
      if (expression is IASTConditionalExpression) {
        smallerReplacements(expression).forEach { text ->
          replaceNode(expression, text)?.let { transformations.add(it) }
        }
      }
    }
    return transformations.build()
  }

  private fun smallerReplacements(conditional: IASTConditionalExpression): Set<String> {
    val condition = conditional.logicalConditionExpression ?: return emptySet()
    val negative = conditional.negativeResultExpression ?: return emptySet()
    // Null in the GNU form `c ?: a`.
    val positive = conditional.positiveResultExpression
    return if (positive == null) {
      setOf(join(condition, "||", negative), join(condition, "&&", negative))
    } else {
      setOf(
        join(condition, "||", negative, dropped = positive),
        join(condition, "&&", positive, dropped = negative),
        join(positive, "||", negative, dropped = condition),
        join(positive, "&&", negative, dropped = condition),
      )
    }.filterNotNull().toSet()
  }

  private fun join(
    left: IASTExpression,
    operator: String,
    right: IASTExpression,
    dropped: IASTExpression? = null,
  ): String? {
    val parenthesized = listOf(left, right).filter { needsParentheses(it, operator) }
    // One of `?` and `:` goes away as well.
    val removedTokens = 1 + if (dropped == null) 0 else tokenCount(dropped) ?: 0
    if (removedTokens <= 2 * parenthesized.size) {
      return null
    }
    return listOf(left, right).joinToString(" $operator ") {
      if (it in parenthesized) "(${it.rawSignature})" else it.rawSignature
    }
  }

  private fun needsParentheses(
    operand: IASTExpression,
    operator: String,
  ): Boolean =
    when (operand) {
      is IASTConditionalExpression, is IASTExpressionList -> true
      is IASTBinaryExpression ->
        operand.operator in ASSIGNMENT_OPERATORS ||
          (operator == "&&" && operand.operator == IASTBinaryExpression.op_logicalOr)
      else -> false
    }

  private companion object {
    val ASSIGNMENT_OPERATORS =
      IASTBinaryExpression.op_assign..IASTBinaryExpression.op_binaryOrAssign
  }
}
