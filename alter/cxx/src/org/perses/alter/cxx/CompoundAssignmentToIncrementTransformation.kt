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
 * Rewrites `x += e` to `x++` and `x -= e` to `x--`, one variant per such compound assignment. With
 * `e` being `1` the meaning is kept; otherwise the step size changes, which a miscompilation often
 * does not depend on, and property testing decides. CReduce has no counterpart.
 */
class CompoundAssignmentToIncrementTransformation(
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
    val step =
      when (assignment.operator) {
        IASTBinaryExpression.op_plusAssign -> "++"
        IASTBinaryExpression.op_minusAssign -> "--"
        else -> return null
      }
    val targetEnd = assignment.operand1?.fileLocation?.nodeEnd ?: return null
    val assignmentEnd = assignment.fileLocation?.nodeEnd ?: return null
    if (assignmentEnd <= targetEnd) {
      return null
    }
    return SingleTextReplacement(
      offset = targetEnd,
      length = assignmentEnd - targetEnd,
      replacement = step,
    )
  }
}
