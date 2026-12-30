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
import org.eclipse.cdt.core.dom.ast.IASTIfStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * Merges an `if` that contains only another `if`: `if (a) if (b) s` becomes `if (a && b) s`, with or
 * without braces around the inner one. An `else` of either is kept, which changes when it runs, and
 * property testing decides. Two `if`s that both have an `else` are left alone, as are those that would
 * grow because both conditions need parentheses. CReduce has no counterpart.
 */
class MergeNestedIfsTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachStatement { statement ->
      if (statement is IASTIfStatement) {
        merge(statement)?.let { transformations.add(it) }
      }
    }
    return transformations.build()
  }

  private fun merge(outer: IASTIfStatement): Transformation? {
    val body = outer.thenClause ?: return null
    val inner =
      (if (body is IASTCompoundStatement) body.statements.singleOrNull() else body)
        as? IASTIfStatement ?: return null
    if (outer.elseClause != null && inner.elseClause != null) {
      return null
    }
    // Null in C++ for a condition that declares a variable.
    val conditions =
      listOf(outer.conditionExpression ?: return null, inner.conditionExpression ?: return null)
    val parenthesized = conditions.filter { needsParenthesesNextTo("&&", it) }
    // `if`, `(` and `)` go, `&&` comes.
    val removedTokens = 2 + if (body is IASTCompoundStatement) 2 else 0
    if (2 * parenthesized.size > removedTokens) {
      return null
    }
    val merged =
      conditions.joinToString(" && ") {
        if (it in parenthesized) "(${it.rawSignature})" else it.rawSignature
      }
    val start = conditions.first().fileLocation?.nodeOffset ?: return null
    val innerBodyStart = inner.thenClause?.fileLocation?.nodeOffset ?: return null
    val innerEnd = inner.fileLocation?.nodeEnd ?: return null
    val bodyEnd = body.fileLocation?.nodeEnd ?: return null
    return multiReplacementOrNull(
      listOfNotNull(
        SingleTextReplacement(start, innerBodyStart - start, "$merged) "),
        deletion(innerEnd, bodyEnd - innerEnd),
      ),
    )
  }
}
