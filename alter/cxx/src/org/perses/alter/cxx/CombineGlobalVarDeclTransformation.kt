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
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.perses.alter.Transformation

/**
 * A translation of CReduce's `CombineGlobalVarDecl` (clang_delta) transformation.
 *
 * It merges two global variable declarations of the same type into one: `int a; int b;` becomes
 * `int a, b;`. Each later declaration of a given type is, in turn, combined with the first
 * declaration of that type, yielding one variant per such pair.
 *
 * Like CReduce, this is unsound (it only matches the first declarator's type and ignores per-variable
 * differences); validity is not required, since variants are filtered downstream by property testing.
 */
class CombineGlobalVarDeclTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val declarations = translationUnit.declarations.filterIsInstance<IASTSimpleDeclaration>()
    // A global declaration's own node spans the trailing `;`, so it is removed directly.
    return ImmutableList.copyOf(combineSameTypeVarDeclarations(declarations) { it })
  }
}
