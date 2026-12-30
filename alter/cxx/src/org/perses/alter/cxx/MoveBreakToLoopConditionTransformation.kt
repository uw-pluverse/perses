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
import org.eclipse.cdt.core.dom.ast.IASTBreakStatement
import org.eclipse.cdt.core.dom.ast.IASTCompoundStatement
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTForStatement
import org.eclipse.cdt.core.dom.ast.IASTIfStatement
import org.eclipse.cdt.core.dom.ast.IASTNullStatement
import org.eclipse.cdt.core.dom.ast.IASTStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTWhileStatement
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * Moves an `if (x) break;` at the start or the end of a loop body into the loop condition:
 * - `while (c) { if (x) break; S }` becomes `while (c && !x) { S }`; also for a `for` loop.
 * - `while (1) { S if (x) break; }` becomes `do { S } while (!x);`; also for `for (;;)`.
 *
 * Either is at least three tokens shorter if `x` can be negated without parentheses. The braces stay;
 * the tree reducer deletes them when a single statement is left. The meaning is kept, except when `S`
 * contains a `continue` in the second form. CReduce has no counterpart.
 */
class MoveBreakToLoopConditionTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachStatement { loop ->
      moveFirstStatement(loop)?.let { transformations.add(it) }
      moveLastStatement(loop)?.let { transformations.add(it) }
    }
    return transformations.build()
  }

  private fun moveFirstStatement(loop: IASTStatement): Transformation? {
    val body = bodyOf(loop) ?: return null
    val first = if (body is IASTCompoundStatement) body.statements.firstOrNull() else body
    val exit = exitConditionOf(first) ?: return null
    val negated = negatedCondition(exit, REMOVED_TOKENS) ?: return null
    val newCondition = addToCondition(loop, negated) ?: return null
    val removal = replaceNode(first!!, if (first === body) ";" else "") ?: return null
    return multiReplacementOrNull(listOf(newCondition, removal))
  }

  private fun moveLastStatement(loop: IASTStatement): Transformation? {
    val body = bodyOf(loop) as? IASTCompoundStatement ?: return null
    if (!isEndless(loop) || body.statements.size < 2) {
      return null
    }
    val last = body.statements.last()
    val exit = exitConditionOf(last) ?: return null
    val negated = negatedCondition(exit, REMOVED_TOKENS) ?: return null
    val loopOffset = loop.fileLocation?.nodeOffset ?: return null
    val bodyOffset = body.fileLocation?.nodeOffset ?: return null
    return multiReplacementOrNull(
      listOf(
        SingleTextReplacement(loopOffset, bodyOffset - loopOffset, "do "),
        deleteNode(last) ?: return null,
        insertAfterNode(body, " while ($negated);") ?: return null,
      ),
    )
  }

  private fun bodyOf(loop: IASTStatement): IASTStatement? =
    when (loop) {
      is IASTWhileStatement -> loop.body
      is IASTForStatement -> loop.body
      else -> null
    }

  /** The `x` of `if (x) break;`, or null if [statement] is something else. */
  private fun exitConditionOf(statement: IASTStatement?): IASTExpression? {
    if (statement !is IASTIfStatement || statement.elseClause != null) {
      return null
    }
    val branch = statement.thenClause
    val jump = if (branch is IASTCompoundStatement) branch.statements.singleOrNull() else branch
    return statement.conditionExpression.takeIf { jump is IASTBreakStatement }
  }

  private fun addToCondition(
    loop: IASTStatement,
    negated: String,
  ): SingleTextReplacement? {
    val condition =
      when (loop) {
        is IASTWhileStatement -> loop.condition
        is IASTForStatement ->
          loop.conditionExpression
            ?: return loop.initializerStatement?.let { insertAfterNode(it, " $negated") }
        else -> return null
      } ?: return null
    if (isAlwaysTrue(condition)) {
      return replaceNode(condition, negated)
    }
    val old = condition.rawSignature
    val left = if (needsParenthesesNextTo("&&", condition)) "($old)" else old
    return replaceNode(condition, "$left && $negated")
  }

  private fun isEndless(loop: IASTStatement): Boolean =
    when (loop) {
      is IASTWhileStatement -> isAlwaysTrue(loop.condition)
      is IASTForStatement -> {
        val init = loop.initializerStatement
        (init == null || init is IASTNullStatement) &&
          loop.conditionExpression.let { it == null || isAlwaysTrue(it) } &&
          loop.iterationExpression == null
      }
      else -> false
    }

  private fun isAlwaysTrue(condition: IASTExpression?): Boolean =
    integerLiteralValue(condition).let { it != null && it != 0 }

  private companion object {
    /** The tokens of `if ( ) break ;` minus the `&&` that is added. */
    const val REMOVED_TOKENS = 4
  }
}
