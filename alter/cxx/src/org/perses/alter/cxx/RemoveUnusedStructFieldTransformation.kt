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
import org.eclipse.cdt.core.dom.ast.IASTCompositeTypeSpecifier
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IField
import org.perses.alter.Transformation

/**
 * A translation of CReduce's `RemoveUnusedStructField` (clang_delta) transformation.
 *
 * It removes a struct/union field that is never referenced, one variant per unused field. A sole
 * field declaration is deleted whole (e.g. `struct S { int a; };` -> `struct S { };`); one of a
 * comma-separated group drops just that declarator and an adjacent comma (`int a, b;` -> `int b;`).
 *
 * Unlike CReduce, the corresponding initializer in a variable declared with the struct is not pruned;
 * the resulting variant may be ill-typed, which is fine, since variants are filtered downstream by
 * property testing.
 */
class RemoveUnusedStructFieldTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachDeclSpecifier { declSpec ->
      if (declSpec is IASTCompositeTypeSpecifier) {
        for (member in declSpec.members) {
          if (member is IASTSimpleDeclaration) {
            collectUnusedFields(member, translationUnit, transformations)
          }
        }
      }
    }
    return transformations.build()
  }

  private fun collectUnusedFields(
    member: IASTSimpleDeclaration,
    translationUnit: IASTTranslationUnit,
    transformations: ImmutableList.Builder<Transformation>,
  ) {
    val declarators = member.declarators
    for (index in declarators.indices) {
      val binding = declarators[index].name.resolveBinding()
      if (binding is IField && translationUnit.hasNoReferences(binding)) {
        removeDeclaratorAt(member, index)?.let { transformations.add(it) }
      }
    }
  }
}
