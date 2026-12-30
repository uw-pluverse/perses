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
import org.eclipse.cdt.core.dom.ast.IASTEnumerationSpecifier
import org.eclipse.cdt.core.dom.ast.IASTEnumerationSpecifier.IASTEnumerator
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IEnumerator
import org.perses.alter.Transformation

/**
 * A translation of CReduce's `RemoveUnusedEnumMember` (clang_delta) transformation.
 *
 * It removes enum members (enumerators) that are never referenced. Each unused enumerator yields one
 * variant that deletes it together with an adjacent comma (e.g. `enum E { A, B, C };` with `B` unused
 * becomes `enum E { A, C };`).
 *
 * Like CReduce, this only checks that the *removed* enumerator is unused; it does not compensate for
 * the implicit value shift of any following enumerators (so it is potentially unsound). As with the
 * other ports, validity is not required -- produced variants are filtered by property testing.
 */
class RemoveUnusedEnumMemberTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachDeclSpecifier { declSpec ->
      if (declSpec is IASTEnumerationSpecifier) {
        val enumerators = declSpec.enumerators
        for (index in enumerators.indices) {
          if (isUnusedEnumerator(enumerators[index], translationUnit)) {
            deleteListElementWithComma(enumerators, index)?.let { transformations.add(it) }
          }
        }
      }
    }
    return transformations.build()
  }

  private fun isUnusedEnumerator(
    enumerator: IASTEnumerator,
    translationUnit: IASTTranslationUnit,
  ): Boolean {
    val binding = enumerator.name.resolveBinding()
    if (binding !is IEnumerator) {
      return false
    }
    return translationUnit.hasNoReferences(binding)
  }
}
