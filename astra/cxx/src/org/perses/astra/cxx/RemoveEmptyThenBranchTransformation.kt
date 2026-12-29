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
import org.eclipse.cdt.core.dom.ast.IASTCompoundStatement
import org.eclipse.cdt.core.dom.ast.IASTIfStatement
import org.eclipse.cdt.core.dom.ast.IASTNullStatement
import org.eclipse.cdt.core.dom.ast.IASTStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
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
      negatedCondition(condition, removedTokens = tokensOfEmpty(thenClause) + 1)
        ?.let { replaceNode(condition, it) }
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
}
