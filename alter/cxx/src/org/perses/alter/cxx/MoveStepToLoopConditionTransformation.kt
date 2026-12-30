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
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTForStatement
import org.eclipse.cdt.core.dom.ast.IASTIdExpression
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.perses.alter.Transformation

/**
 * Moves the step of a `for` loop into its condition if the condition is just the stepped variable:
 * `for (x = 5; x; x--) S` becomes `for (x = 5; x--;) S`, one token shorter. [ForToWhileTransformation]
 * can then shorten the loop further.
 *
 * `S` now sees the variable after the step instead of before it; property testing decides. CReduce
 * has no counterpart.
 */
class MoveStepToLoopConditionTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachStatement { statement ->
      if (statement is IASTForStatement) {
        buildRewrite(statement)?.let { transformations.add(it) }
      }
    }
    return transformations.build()
  }

  private fun buildRewrite(loop: IASTForStatement): Transformation? {
    val condition = loop.conditionExpression as? IASTIdExpression ?: return null
    val step = loop.iterationExpression ?: return null
    if (steppedVariable(step) != condition.name.toString()) {
      return null
    }
    val newCondition = replaceNode(condition, step.rawSignature) ?: return null
    val removal = deleteNode(step) ?: return null
    return multiReplacementOrNull(listOf(newCondition, removal))
  }

  /** The `x` of `x++`, `++x`, `x--` or `--x`; null for any other expression. */
  private fun steppedVariable(step: IASTExpression): String? =
    (step as? IASTUnaryExpression)
      ?.takeIf { it.operator in STEP_OPERATORS }
      ?.let { it.operand as? IASTIdExpression }
      ?.name
      ?.toString()

  private companion object {
    val STEP_OPERATORS =
      setOf(
        IASTUnaryExpression.op_postFixIncr,
        IASTUnaryExpression.op_prefixIncr,
        IASTUnaryExpression.op_postFixDecr,
        IASTUnaryExpression.op_prefixDecr,
      )
  }
}
