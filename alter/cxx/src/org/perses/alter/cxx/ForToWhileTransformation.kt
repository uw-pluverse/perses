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
import org.eclipse.cdt.core.dom.ast.IASTForStatement
import org.eclipse.cdt.core.dom.ast.IASTNullStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * Rewrites `for (; c;) S` to `while (c) S` and `for (;;) S` to `while (1) S`, one variant per `for`
 * loop with neither an init nor a step. The meaning is kept and the header is one or two tokens
 * shorter. A loop with an init or a step is left alone: moving them out does not shorten it.
 * CReduce has no counterpart, and no deletion turns `for` into `while`.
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
    val init = loop.initializerStatement
    if ((init != null && init !is IASTNullStatement) || loop.iterationExpression != null) {
      return null
    }
    val condition = loop.conditionExpression?.rawSignature ?: "1"
    val loopOffset = loop.fileLocation?.nodeOffset ?: return null
    val bodyOffset = loop.body?.fileLocation?.nodeOffset ?: return null
    return SingleTextReplacement(
      offset = loopOffset,
      length = bodyOffset - loopOffset,
      replacement = "while ($condition) ",
    )
  }
}
