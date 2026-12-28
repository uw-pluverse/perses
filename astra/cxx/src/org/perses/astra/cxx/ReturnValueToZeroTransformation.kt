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
import org.eclipse.cdt.core.dom.ast.IASTLiteralExpression
import org.eclipse.cdt.core.dom.ast.IASTReturnStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.ICompositeType
import org.perses.astra.Transformation

/**
 * Returns 0 whatever the value was: `return e;` becomes `return 0;`, one variant per return. Later
 * passes can then drop whatever only `e` used.
 *
 * A single literal is left alone, as `0` would be no simpler. So is a struct or union value, which 0
 * cannot stand for.
 *
 * CReduce has no counterpart: [CallExprToValueTransformation] replaces the call, not the value returned.
 */
class ReturnValueToZeroTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachStatement { statement ->
      val value = (statement as? IASTReturnStatement)?.returnValue
      if (value != null &&
        value !is IASTLiteralExpression &&
        unwrapType(value.expressionType) !is ICompositeType
      ) {
        replaceNode(value, "0")?.let { transformations.add(it) }
      }
    }
    return transformations.build()
  }
}
