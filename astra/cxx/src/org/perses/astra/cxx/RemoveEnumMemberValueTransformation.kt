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
import org.eclipse.cdt.core.dom.ast.IASTEnumerationSpecifier
import org.eclipse.cdt.core.dom.ast.IASTEnumerationSpecifier.IASTEnumerator
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.perses.astra.Transformation

/**
 * A translation of CReduce's `RemoveEnumMemberValue` (clang_delta) transformation.
 *
 * For every enumerator that has an explicit initializer (`X = value`), it emits one variant dropping
 * the `= value` part, leaving the bare enumerator (`X`). The enumerator then takes its implicit value
 * (one more than its predecessor, or 0 if it is first).
 *
 * Like CReduce, this does not compensate for the value shift this may cause for the enumerator or its
 * successors, so it is potentially unsound. As with the other ports, validity is not required --
 * produced variants are filtered downstream by property testing.
 */
class RemoveEnumMemberValueTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachDeclSpecifier { declSpec ->
      if (declSpec is IASTEnumerationSpecifier) {
        for (enumerator in declSpec.enumerators) {
          removeEnumeratorValue(enumerator)?.let { transformations.add(it) }
        }
      }
    }
    return transformations.build()
  }

  /**
   * Deletes the `= value` initializer of [enumerator] by removing everything from the end of its name
   * to the end of its value expression. Returns null when the enumerator has no value or a required
   * file location is missing.
   */
  private fun removeEnumeratorValue(enumerator: IASTEnumerator): Transformation? {
    val value = enumerator.value ?: return null
    val nameLocation = enumerator.name.fileLocation ?: return null
    val valueLocation = value.fileLocation ?: return null
    val nameEnd = nameLocation.nodeEnd
    val valueEnd = valueLocation.nodeEnd
    return deletion(nameEnd, valueEnd - nameEnd)
  }
}
