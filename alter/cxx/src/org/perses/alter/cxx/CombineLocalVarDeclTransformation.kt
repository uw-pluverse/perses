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
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.perses.alter.Transformation

/**
 * A translation of CReduce's `CombineLocalVarDecl` (clang_delta) transformation.
 *
 * It merges two local variable declarations of the same type within the same block into one:
 * `{ int a; int b; }` becomes `{ int a, b; }`. Combination happens per block (declarations in
 * different blocks are never merged), each later declaration combined with the first of its type,
 * yielding one variant per pair.
 *
 * Like CReduce, this is unsound (it only matches the first declarator's type); validity is not
 * required, since variants are filtered downstream by property testing.
 */
class CombineLocalVarDeclTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachStatement { statement ->
      if (statement is IASTCompoundStatement) {
        // Only direct declaration statements of this block, in source order, are combinable here.
        val declarations =
          statement.statements
            .filterIsInstance<IASTDeclarationStatement>()
            .mapNotNull { it.declaration as? IASTSimpleDeclaration }
        // A local declaration is removed via its enclosing declaration statement (it spans the `;`).
        combineSameTypeVarDeclarations(
          declarations,
        ) { it.parent as? IASTDeclarationStatement ?: it }
          .forEach { transformations.add(it) }
      }
    }
    return transformations.build()
  }
}
