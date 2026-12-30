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
import org.eclipse.cdt.core.dom.ast.IASTForStatement
import org.eclipse.cdt.core.dom.ast.IASTLabelStatement
import org.eclipse.cdt.core.dom.ast.IASTNullStatement
import org.eclipse.cdt.core.dom.ast.IASTStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.perses.alter.Transformation

/**
 * Rewrites a `for` loop to a `while` loop, one variant per loop:
 * - `for (; c;) S` becomes `while (c) S`.
 * - `for (x = 0; c;) S` becomes `x = 0; while (c) S`.
 * - `for (; c; x++) ;` becomes `while (c) x++;`. A loop with a step is rewritten only if its body is
 *   empty, as the step would otherwise need braces around the new body.
 *
 * An empty condition becomes `1`. A loop with an init is left alone when it is the body of another
 * statement, as in `if (p) for ...`: the braces needed around the two statements would make the
 * program longer. CReduce has no counterpart, and no deletion turns `for` into `while`.
 */
class ForToWhileTransformation(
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
    val step = loop.iterationExpression
    if (step != null && !isEmpty(loop.body)) {
      return null
    }
    val init = loop.initializerStatement
    val movedInit =
      when {
        init == null || init is IASTNullStatement -> ""
        isInBlock(loop) -> "${init.rawSignature.trimEnd().removeSuffix(";")}; "
        else -> return null
      }
    val body = (if (step == null) loop.body else step)?.rawSignature ?: return null
    val condition = loop.conditionExpression?.rawSignature ?: "1"
    val end = if (step == null) "" else ";"
    return replaceNode(loop, "${movedInit}while ($condition) $body$end")
  }

  private fun isEmpty(body: IASTStatement?): Boolean =
    body is IASTNullStatement || (body is IASTCompoundStatement && body.statements.isEmpty())

  /** Whether another statement can be put in front of [loop], possibly after its labels. */
  private fun isInBlock(loop: IASTForStatement): Boolean {
    var parent = loop.parent
    while (parent is IASTLabelStatement) {
      parent = parent.parent
    }
    return parent is IASTCompoundStatement
  }
}
