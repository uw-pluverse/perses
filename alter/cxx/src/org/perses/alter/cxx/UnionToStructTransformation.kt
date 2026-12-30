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
import org.eclipse.cdt.core.dom.ast.IASTElaboratedTypeSpecifier
import org.eclipse.cdt.core.dom.ast.IASTName
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IBinding
import org.eclipse.cdt.core.dom.ast.IProblemBinding
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * A translation of CReduce's `UnionToStruct` (clang_delta) transformation.
 *
 * It changes a union type into a struct by rewriting the `union` keyword to `struct` everywhere the
 * type appears: its definition (`union U { ... }`), any forward declarations, and every elaborated
 * use (`union U v;`). All occurrences of one union are bundled into a single variant so the rename is
 * consistent; one variant is produced per union type.
 *
 * Unlike CReduce, no initializer fix-ups are attempted (a union variable's initializer may become
 * ill-typed as a struct); validity is not required, since variants are filtered downstream by
 * property testing.
 */
class UnionToStructTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    // Group `union` keyword occurrences by the union's binding (first-discovery order for
    // determinism). An unresolved binding keys on the specifier node itself, so distinct unions never
    // merge -- and an anonymous union is simply its own group.
    val groups = LinkedHashMap<Any, MutableList<SingleTextReplacement>>()

    fun record(
      name: IASTName,
      specifierOffset: Int,
      specifierText: String,
    ) {
      val keywordIndex = specifierText.indexOf(UNION_KEYWORD)
      if (keywordIndex < 0) {
        return
      }
      val binding = name.resolveBinding()
      val key: Any = if (binding is IBinding && binding !is IProblemBinding) binding else name
      val replacement =
        SingleTextReplacement(
          offset = specifierOffset + keywordIndex,
          length = UNION_KEYWORD.length,
          replacement = STRUCT_KEYWORD,
        )
      groups.getOrPut(key) { ArrayList() }.add(replacement)
    }

    translationUnit.forEachDeclSpecifier { declSpec ->
      when {
        declSpec is IASTCompositeTypeSpecifier &&
          declSpec.key == IASTCompositeTypeSpecifier.k_union ->
          declSpec.fileLocation?.let { record(declSpec.name, it.nodeOffset, declSpec.rawSignature) }
        declSpec is IASTElaboratedTypeSpecifier &&
          declSpec.kind == IASTElaboratedTypeSpecifier.k_union ->
          declSpec.fileLocation?.let { record(declSpec.name, it.nodeOffset, declSpec.rawSignature) }
      }
    }

    val transformations = ImmutableList.builder<Transformation>()
    for (replacements in groups.values) {
      multiReplacementOrNull(replacements)?.let { transformations.add(it) }
    }
    return transformations.build()
  }

  private companion object {
    const val UNION_KEYWORD = "union"
    const val STRUCT_KEYWORD = "struct"
  }
}
