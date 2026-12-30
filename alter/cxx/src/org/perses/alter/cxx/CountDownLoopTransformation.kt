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
import org.eclipse.cdt.core.dom.ast.IASTCompoundStatement
import org.eclipse.cdt.core.dom.ast.IASTDeclarationStatement
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTExpressionStatement
import org.eclipse.cdt.core.dom.ast.IASTForStatement
import org.eclipse.cdt.core.dom.ast.IASTIdExpression
import org.eclipse.cdt.core.dom.ast.IASTNullStatement
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.eclipse.cdt.core.dom.ast.IVariable
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * Rewrites a counting-up loop whose body never mentions the counter into a counting-down one:
 * `for (i = 0; i < n; i++) S` becomes `i = n; while (i--) S`, and
 * `for (int i = 0; i < n; i++) S` becomes `for (int i = n; i--;) S`. The condition may also be
 * `i != n` or `i <= n`, and the step `++i`. An init that does not assign `i` is kept in front.
 *
 * The iteration count is kept only when `i` starts at 0 and the condition is `<` or `!=`; the final
 * value of `i` always changes. Property testing decides. CReduce has no counterpart: the token
 * slicers cannot reach `while` from `for`, and no deletion turns `i < n` into `i--`.
 */
class CountDownLoopTransformation(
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
    val condition = loop.conditionExpression as? IASTBinaryExpression ?: return null
    if (condition.operator != IASTBinaryExpression.op_lessThan &&
      condition.operator != IASTBinaryExpression.op_notequals &&
      condition.operator != IASTBinaryExpression.op_lessEqual
    ) {
      return null
    }
    val counter = variableOf(condition.operand1) ?: return null
    val bound = condition.operand2?.rawSignature ?: return null
    if (!isIncrementOf(loop.iterationExpression, counter) || mentions(loop.body, counter)) {
      return null
    }
    val counterName = (condition.operand1 as IASTIdExpression).name.toString()
    val loopOffset = loop.fileLocation?.nodeOffset ?: return null
    val bodyOffset = loop.body?.fileLocation?.nodeOffset ?: return null

    val init = loop.initializerStatement
    if (init is IASTDeclarationStatement) {
      val declaration = init.declaration as? IASTSimpleDeclaration ?: return null
      val declarator = declaration.declarators.singleOrNull() ?: return null
      if (declarator.name.resolveBinding() != counter || declarator.pointerOperators.isNotEmpty()) {
        return null
      }
      val header =
        "for (${declaration.declSpecifier.rawSignature} $counterName = $bound; $counterName--;) "
      return SingleTextReplacement(
        offset = loopOffset,
        length = bodyOffset - loopOffset,
        replacement = header,
      )
    }
    val keptInit =
      when {
        init == null || init is IASTNullStatement -> ""
        init is IASTExpressionStatement && assigns(init.expression, counter) -> ""
        else -> init.rawSignature.trimEnd().let { if (it.endsWith(";")) "$it " else "$it; " }
      }
    val header = "$keptInit$counterName = $bound; while ($counterName--) "
    // A braceless parent (`if (p) for (...) S`) would otherwise take only the new assignment.
    if (loop.parent is IASTCompoundStatement) {
      return SingleTextReplacement(
        offset = loopOffset,
        length = bodyOffset - loopOffset,
        replacement = header,
      )
    }
    val loopEnd = loop.fileLocation.nodeEnd
    return multiReplacementOrNull(
      listOf(
        SingleTextReplacement(
          offset = loopOffset,
          length = bodyOffset - loopOffset,
          replacement = "{ $header",
        ),
        SingleTextReplacement(offset = loopEnd, length = 0, replacement = " }"),
      ),
    )
  }

  private fun variableOf(expression: IASTExpression?): IVariable? =
    (expression as? IASTIdExpression)?.name?.resolveBinding() as? IVariable

  private fun isIncrementOf(
    expression: IASTExpression?,
    counter: IVariable,
  ): Boolean {
    val unary = expression as? IASTUnaryExpression ?: return false
    return (
      unary.operator == IASTUnaryExpression.op_postFixIncr ||
        unary.operator == IASTUnaryExpression.op_prefixIncr
    ) &&
      variableOf(unary.operand) == counter
  }

  private fun assigns(
    expression: IASTExpression?,
    counter: IVariable,
  ): Boolean {
    val assignment = expression as? IASTBinaryExpression ?: return false
    return assignment.operator == IASTBinaryExpression.op_assign &&
      variableOf(assignment.operand1) == counter
  }

  private fun mentions(
    body: IASTStatement?,
    counter: IVariable,
  ): Boolean {
    if (body == null) {
      return true
    }
    var found = false
    body.forEachExpression { expression ->
      if (!found && variableOf(expression) == counter) {
        found = true
      }
    }
    return found
  }
}
