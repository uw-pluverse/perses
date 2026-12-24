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
import org.eclipse.cdt.core.dom.ast.IASTIfStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * A translation of CReduce's `SimplifyIf` (clang_delta) transformation.
 *
 * It peels one level off an if statement: the condition is hoisted out as its own statement, the
 * `if (cond)` head is removed (so the then branch runs unconditionally), and a trailing `else`
 * keyword, if any, is removed (so the else branch becomes the following statement). For example
 * `if (g) { a } else { b }` becomes `g; { a } { b }`.
 *
 * Like CReduce, this is intentionally unsound (both branches end up running); validity is not
 * required, since variants are filtered downstream by property testing.
 *
 * Like CReduce, the condition is hoisted before the nearest enclosing statement that sits directly in
 * a block. For an if that is the braceless body of a loop or of another if, that is the outer
 * statement: in `for (;;) if (g) a;` the condition then runs once, not on every iteration. CReduce
 * stops there; such an if gets a second variant that keeps the condition in place, with braces added:
 * `for (;;) { g; a; }`.
 */
class SimplifyIfTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachStatement { statement ->
      if (statement is IASTIfStatement) {
        enclosingBlockStatement(statement)
          ?.let { buildReplacement(statement, StatementInsertionPoint(it, needsBraces = false)) }
          ?.let { transformations.add(it) }
        enclosingStatementForInsertion(statement)
          ?.takeIf { it.needsBraces }
          ?.let { buildReplacement(statement, it) }
          ?.let { transformations.add(it) }
      }
    }
    return transformations.build()
  }

  private fun buildReplacement(
    ifStatement: IASTIfStatement,
    insertionPoint: StatementInsertionPoint,
  ): Transformation? {
    // A condition that is a declaration (C++ `if (int x = ...)`) has no expression; skip it.
    val condition = ifStatement.conditionExpression ?: return null
    val thenClause = ifStatement.thenClause ?: return null
    val ifOffset = ifStatement.fileLocation?.nodeOffset ?: return null
    val thenLocation = thenClause.fileLocation ?: return null
    val (hoistTarget, needsBraces) = insertionPoint

    val replacements = ArrayList<SingleTextReplacement>()
    // Listed first so it sorts ahead of the `if (...)` removal when both are at the same offset.
    val openingBrace = if (needsBraces) "{ " else ""
    insertBeforeNode(hoistTarget, "$openingBrace${condition.rawSignature}; ")
      ?.let { replacements.add(it) }
    // Remove `if (cond)` -- everything from the if keyword up to the then branch.
    deletion(ifOffset, thenLocation.nodeOffset - ifOffset)?.let { replacements.add(it) }
    // Remove the `else` keyword between the then and else branches, if present.
    val elseClause = ifStatement.elseClause
    if (elseClause != null) {
      val elseOffset = elseClause.fileLocation?.nodeOffset
      val thenEnd = thenLocation.nodeEnd
      if (elseOffset != null && elseOffset > thenEnd) {
        deletion(thenEnd, elseOffset - thenEnd)?.let { replacements.add(it) }
      }
    }
    if (needsBraces) {
      insertAfterNode(hoistTarget, " }")?.let { replacements.add(it) }
    }
    return multiReplacementOrNull(replacements)
  }
}
