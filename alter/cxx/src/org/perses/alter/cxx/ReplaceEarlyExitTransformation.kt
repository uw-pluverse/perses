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
import org.eclipse.cdt.core.dom.ast.IASTCompoundStatement
import org.eclipse.cdt.core.dom.ast.IASTContinueStatement
import org.eclipse.cdt.core.dom.ast.IASTDeclarationStatement
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTIfStatement
import org.eclipse.cdt.core.dom.ast.IASTReturnStatement
import org.eclipse.cdt.core.dom.ast.IASTStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * Removes a `return` or `continue` that ends the `then` branch of an `if`, and puts the rest of the
 * block under the `if` instead:
 * - `if (!c) return x; S return y;` becomes `if (c) { S } return y;`.
 * - `if (c) { A return x; } S return y;` becomes `if (c) { A } else { S } return y;`.
 * - `if (c) continue; S` becomes `if (!c) S`.
 *
 * A `return` at the end of the block stays outside the `if`, so the function returns `y` where it
 * returned `x` before; property testing decides. A variant is offered only if it does not have more
 * tokens than the original. CReduce has no counterpart.
 */
class ReplaceEarlyExitTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachStatement { block ->
      if (block is IASTCompoundStatement) {
        val statements = block.statements.asList()
        val end = statements.size - if (statements.lastOrNull() is IASTReturnStatement) 1 else 0
        for (index in 0 until end - 1) {
          val statement = statements[index] as? IASTIfStatement ?: continue
          guard(statement, statements.subList(index + 1, end))?.let { transformations.add(it) }
        }
      }
    }
    return transformations.build()
  }

  private fun guard(
    statement: IASTIfStatement,
    rest: List<IASTStatement>,
  ): Transformation? {
    val thenClause = statement.thenClause ?: return null
    if (statement.elseClause != null) {
      return null
    }
    val branch = (thenClause as? IASTCompoundStatement)?.statements?.asList() ?: listOf(thenClause)
    val exit = branch.lastOrNull() ?: return null
    val exitTokens = exitTokenCount(exit) ?: return null
    val needsBraces = rest.size > 1 || rest.single() is IASTDeclarationStatement
    val removedTokens = exitTokens - if (needsBraces) 2 else 0
    return if (branch.size > 1) {
      if (removedTokens < 1) {
        return null
      }
      multiReplacementOrNull(
        listOf(deleteNode(exit) ?: return null) +
          (wrap(rest, if (needsBraces) " else {" else " else ", needsBraces) ?: return null),
      )
    } else {
      val removedWithBranch = removedTokens + if (thenClause === exit) 0 else 2
      // Null in C++ for a condition that declares a variable.
      val condition = statement.conditionExpression ?: return null
      val negated = negate(condition, removedWithBranch) ?: return null
      multiReplacementOrNull(
        listOf(
          replaceNode(condition, negated) ?: return null,
          deleteNode(thenClause) ?: return null,
        ) + (wrap(rest, if (needsBraces) "{ " else "", needsBraces) ?: return null),
      )
    }
  }

  private fun exitTokenCount(statement: IASTStatement): Int? =
    when (statement) {
      is IASTContinueStatement -> 2
      is IASTReturnStatement -> {
        val value = statement.returnValue
        if (value == null) 2 else tokenCount(value)?.plus(2)
      }
      else -> null
    }

  /** The negated [condition], or null if it adds more than [removedTokens] tokens. */
  private fun negate(
    condition: IASTExpression,
    removedTokens: Int,
  ): String? {
    val negated = negatedCondition(condition, removedTokens) ?: return null
    val addedTokens =
      when {
        condition is IASTUnaryExpression && condition.operator == IASTUnaryExpression.op_not -> -1
        negated.startsWith("!") -> 1
        else -> 0
      }
    return negated.takeIf { addedTokens <= removedTokens }
  }

  private fun wrap(
    statements: List<IASTStatement>,
    before: String,
    needsBraces: Boolean,
  ): List<SingleTextReplacement>? {
    val start = insertBeforeNode(statements.first(), before) ?: return null
    val end = insertAfterNode(statements.last(), if (needsBraces) " }" else "") ?: return null
    return listOf(start, end)
  }
}
