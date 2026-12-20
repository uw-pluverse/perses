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
import org.eclipse.cdt.core.dom.ast.IASTCompositeTypeSpecifier
import org.eclipse.cdt.core.dom.ast.IASTDeclSpecifier
import org.eclipse.cdt.core.dom.ast.IASTElaboratedTypeSpecifier
import org.eclipse.cdt.core.dom.ast.IASTFieldReference
import org.eclipse.cdt.core.dom.ast.IASTName
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IBinding
import org.eclipse.cdt.core.dom.ast.ICompositeType
import org.eclipse.cdt.core.dom.ast.IField
import org.eclipse.cdt.core.dom.ast.IProblemBinding
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * A translation of CReduce's `SimplifyStruct` (clang_delta) transformation.
 *
 * It replaces a struct that has exactly one field -- whose type is a named struct/union -- with that
 * inner type. Every `struct S2` type is rewritten to the inner `struct S1`, and the single-field
 * member access is elided (`v.f.x` becomes `v.x`). One variant is produced per such struct.
 *
 * Unlike CReduce, const/volatile qualifiers on the field are not propagated to variables of the
 * struct; the resulting variant may drop a qualifier, which is fine since variants are filtered
 * downstream by property testing.
 */
class SimplifyStructTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    // All `struct S2`/elaborated specifiers, keyed by the struct type; plus, for each qualifying
    // struct, the single field and the replacement spelling (the inner `struct S1`).
    val specifiersByKey = LinkedHashMap<Any, MutableList<IASTDeclSpecifier>>()
    val eligible = LinkedHashMap<Any, FieldReplacement>()

    translationUnit.forEachDeclSpecifier { declSpec ->
      when (declSpec) {
        is IASTCompositeTypeSpecifier -> {
          specifiersByKey.getOrPut(typeKey(declSpec.name)) { ArrayList() }.add(declSpec)
          qualifyingField(declSpec)?.let { eligible.putIfAbsent(typeKey(declSpec.name), it) }
        }
        is IASTElaboratedTypeSpecifier ->
          specifiersByKey.getOrPut(typeKey(declSpec.name)) { ArrayList() }.add(declSpec)
      }
    }

    val transformations = ImmutableList.builder<Transformation>()
    for ((key, eligibleField) in eligible) {
      val (field, replacement) = eligibleField
      val replacements = ArrayList<SingleTextReplacement>()
      // Rewrite every `struct S2` (definition + uses) to the inner type.
      for (specifier in specifiersByKey[key].orEmpty()) {
        replaceNode(specifier, replacement)?.let { replacements.add(it) }
      }
      // Elide the single-field access: `owner.f` -> `owner`.
      for (reference in translationUnit.getReferences(field)) {
        val fieldReference = reference.parent as? IASTFieldReference ?: continue
        fieldReference.fieldOwner?.let { owner ->
          replaceNode(fieldReference, owner.rawSignature)?.let { replacements.add(it) }
        }
      }
      multiReplacementOrNull(toDisjointReplacements(replacements))?.let { transformations.add(it) }
    }
    return transformations.build()
  }

  /** A struct's single field paired with the spelling its `struct S2` type should be replaced by. */
  private data class FieldReplacement(
    val field: IField,
    val replacement: String,
  )

  /** The single field of [composite] when [composite] is a struct with exactly one named-record
   *  field; returns that field paired with the inner type's spelling (`struct S1`/`union S1`). */
  private fun qualifyingField(composite: IASTCompositeTypeSpecifier): FieldReplacement? {
    if (composite.key != IASTCompositeTypeSpecifier.k_struct) {
      return null
    }
    val declarators =
      composite.members.filterIsInstance<IASTSimpleDeclaration>().flatMap {
        it.declarators.asList()
      }
    if (declarators.size != 1) {
      return null
    }
    val field = declarators[0].name.resolveBinding() as? IField ?: return null
    val fieldType = unwrapType(field.type) as? ICompositeType ?: return null
    if (fieldType.name.isEmpty()) {
      return null
    }
    return FieldReplacement(field, compositeTypeName(fieldType))
  }

  private fun typeKey(name: IASTName): Any {
    val binding = name.resolveBinding()
    if (binding is IBinding && binding !is IProblemBinding) {
      return binding
    }
    val text = name.toString()
    return if (text.isEmpty()) name else "tag:$text"
  }
}
