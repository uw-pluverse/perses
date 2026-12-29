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
import org.eclipse.cdt.core.dom.ast.IASTDeclarationStatement
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTForStatement
import org.eclipse.cdt.core.dom.ast.IASTIdExpression
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.eclipse.cdt.core.dom.ast.IVariable
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * Replaces a `for` loop that counts to a constant with its last iteration:
 * `for (i = 0; i < 5; i++) s` becomes `i = 4; s`. The last value follows from the bound and the
 * direction alone, so the loop may start anywhere. Braces are added where only one statement fits, and
 * for a counter declared in the loop. Later passes can then propagate the value into `s`.
 *
 * Property testing decides whether one iteration is enough. The tree reducer already tries the bare
 * body, but without a useful value of `i`. CReduce has no counterpart.
 */
class LoopToLastIterationTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachStatement { statement ->
      if (statement is IASTForStatement) {
        keepLastIteration(statement)?.let { transformations.add(it) }
      }
    }
    return transformations.build()
  }

  private fun keepLastIteration(loop: IASTForStatement): Transformation? {
    val condition = loop.conditionExpression as? IASTBinaryExpression ?: return null
    val counter = condition.operand1 as? IASTIdExpression ?: return null
    val variable = variableOf(counter) ?: return null
    val step = stepOf(loop.iterationExpression, variable) ?: return null
    val last = lastValue(condition, step) ?: return null
    val location = loop.fileLocation ?: return null
    val bodyOffset = loop.body?.fileLocation?.nodeOffset ?: return null
    val declaration = loop.initializerStatement as? IASTDeclarationStatement
    val type =
      (declaration?.declaration as? IASTSimpleDeclaration)
        ?.takeIf { it.declarators.any { d -> d.name.resolveBinding() == variable } }
        ?.let { "${it.declSpecifier.rawSignature} " }
        .orEmpty()
    val needsBraces = type.isNotEmpty() || loop.parent !is IASTCompoundStatement
    val assignment = "$type${counter.name} = $last; "
    return multiReplacementOrNull(
      listOfNotNull(
        SingleTextReplacement(
          offset = location.nodeOffset,
          length = bodyOffset - location.nodeOffset,
          replacement = if (needsBraces) "{ $assignment" else assignment,
        ),
        if (needsBraces) insertAfterNode(loop, " }") else null,
      ),
    )
  }

  /** The value of the variable in the last iteration, if the loop runs that far. */
  private fun lastValue(
    condition: IASTBinaryExpression,
    step: Int,
  ): Long? {
    val bound =
      condition.operand2
        ?.let { IntegerConstant.evaluate(it) }
        ?.toLongOrNull()
        ?.takeIf { it in Int.MIN_VALUE..UNSIGNED_MAX }
        ?: return null
    return when (condition.operator) {
      IASTBinaryExpression.op_lessThan -> (bound - 1).takeIf { step > 0 }
      IASTBinaryExpression.op_lessEqual -> bound.takeIf { step > 0 }
      IASTBinaryExpression.op_greaterThan -> (bound + 1).takeIf { step < 0 }
      IASTBinaryExpression.op_greaterEqual -> bound.takeIf { step < 0 }
      IASTBinaryExpression.op_notequals -> bound - step
      IASTBinaryExpression.op_equals -> bound
      else -> null
    }
  }

  /** 1 for `i++`, -1 for `i--`. */
  private fun stepOf(
    expression: IASTExpression?,
    variable: IVariable,
  ): Int? {
    val unary =
      (expression as? IASTUnaryExpression)
        ?.takeIf { variableOf(it.operand) == variable } ?: return null
    return when (unary.operator) {
      IASTUnaryExpression.op_postFixIncr, IASTUnaryExpression.op_prefixIncr -> 1
      IASTUnaryExpression.op_postFixDecr, IASTUnaryExpression.op_prefixDecr -> -1
      else -> null
    }
  }

  private fun variableOf(expression: IASTExpression?): IVariable? =
    (expression as? IASTIdExpression)?.name?.resolveBinding() as? IVariable

  private companion object {
    const val UNSIGNED_MAX = 0xFFFF_FFFFL
  }
}
