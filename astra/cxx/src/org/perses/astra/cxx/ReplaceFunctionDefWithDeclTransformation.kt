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
import org.eclipse.cdt.core.dom.ast.IASTFunctionDefinition
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.perses.astra.Transformation

/**
 * A translation of CReduce's `ReplaceFunctionDefWithDecl` (clang_delta) transformation.
 *
 * It turns a function *definition* into a *declaration* by replacing its body with `;`, one variant
 * per function definition (e.g. `int f(int x) { return x; }` -> `int f(int x) ;`). This is a large
 * reduction lever: it lets entire function bodies disappear while leaving the prototype in place.
 */
class ReplaceFunctionDefWithDeclTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachDeclaration { declaration ->
      if (declaration is IASTFunctionDefinition) {
        declaration.body?.let { body ->
          replaceNode(body, ";")?.let { transformations.add(it) }
        }
      }
    }
    return transformations.build()
  }
}
