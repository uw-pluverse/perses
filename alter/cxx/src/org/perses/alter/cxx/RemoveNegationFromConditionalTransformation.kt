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
import org.eclipse.cdt.core.dom.ast.IASTConditionalExpression
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.perses.alter.Transformation

/**
 * Removes the `!` from the condition of `!c ? a : b` by swapping the branches: `c ? b : a`.
 *
 * It skips an `a` that would need parentheses in the last position, such as `x = 1` or `x, y`: they
 * add more tokens than the `!` takes away. CReduce has no counterpart.
 */
class RemoveNegationFromConditionalTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachExpression { expression ->
      if (expression is IASTConditionalExpression) {
        swapBranches(expression)?.let { transformations.add(it) }
      }
    }
    return transformations.build()
  }

  private fun swapBranches(conditional: IASTConditionalExpression): Transformation? {
    val condition = conditional.logicalConditionExpression as? IASTUnaryExpression ?: return null
    if (condition.operator != IASTUnaryExpression.op_not) {
      return null
    }
    // Null in the GNU form `!c ?: b`.
    val positive = conditional.positiveResultExpression ?: return null
    val negative = conditional.negativeResultExpression ?: return null
    if (needsParenthesesAsLastBranch(positive)) {
      return null
    }
    return replaceNode(
      conditional,
      "${condition.operand.rawSignature} ? ${negative.rawSignature} : ${positive.rawSignature}",
    )
  }

  private fun needsParenthesesAsLastBranch(branch: IASTExpression): Boolean =
    branch !is IASTConditionalExpression && needsParenthesesNextTo("||", branch)
}
