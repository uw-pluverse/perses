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
import org.eclipse.cdt.core.dom.ast.IASTDeclarationStatement
import org.eclipse.cdt.core.dom.ast.IASTExpressionStatement
import org.eclipse.cdt.core.dom.ast.IASTForStatement
import org.eclipse.cdt.core.dom.ast.IASTNullStatement
import org.eclipse.cdt.core.dom.ast.IASTStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTWhileStatement
import org.perses.alter.Transformation

/**
 * Moves the expression or declaration right before a `for` loop with an empty init into its header:
 * `int i = 0; for (; c; e) S` becomes `for (int i = 0; c; e) S`, one token shorter.
 *
 * If the loop is a `while` and the two statements fill a block, the loop becomes a `for` and the
 * braces go: `{ i = 0; while (c) S }` becomes `for (i = 0; c;) S`, also one token shorter. Without
 * braces to remove, the `while` is the shorter form, see [ForToWhileTransformation].
 *
 * A variable declared there is no longer visible after the loop; property testing decides. CReduce
 * has no counterpart.
 */
class MoveStatementIntoForHeaderTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachStatement { block ->
      if (block is IASTCompoundStatement) {
        block.statements.asList().zipWithNext { previous, next ->
          moveIntoHeader(previous, next)?.let { transformations.add(it) }
        }
        replaceBlockByFor(block)?.let { transformations.add(it) }
      }
    }
    return transformations.build()
  }

  private fun moveIntoHeader(
    statement: IASTStatement,
    loop: IASTStatement,
  ): Transformation? {
    if (!fitsIntoHeader(statement)) {
      return null
    }
    val emptyInit = (loop as? IASTForStatement)?.initializerStatement as? IASTNullStatement
    val newInit = emptyInit?.let { replaceNode(it, statement.rawSignature) } ?: return null
    val removal = deleteNode(statement) ?: return null
    return multiReplacementOrNull(listOf(removal, newInit))
  }

  private fun replaceBlockByFor(block: IASTCompoundStatement): Transformation? {
    // The body of a function has to stay a block.
    if (block.statements.size != 2 || block.parent !is IASTStatement) {
      return null
    }
    val (init, loop) = block.statements
    if (!fitsIntoHeader(init) || loop !is IASTWhileStatement) {
      return null
    }
    // Null in C++ for a condition that declares a variable.
    val condition = loop.condition?.rawSignature ?: return null
    return replaceNode(block, "for (${init.rawSignature} $condition;) ${loop.body.rawSignature}")
  }

  private fun fitsIntoHeader(statement: IASTStatement): Boolean =
    statement is IASTExpressionStatement || statement is IASTDeclarationStatement
}
