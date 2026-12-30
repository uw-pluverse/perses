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
import org.eclipse.cdt.core.dom.ast.IASTArrayDeclarator
import org.eclipse.cdt.core.dom.ast.IASTCompositeTypeSpecifier
import org.eclipse.cdt.core.dom.ast.IASTDeclSpecifier
import org.eclipse.cdt.core.dom.ast.IASTDeclarator
import org.eclipse.cdt.core.dom.ast.IASTElaboratedTypeSpecifier
import org.eclipse.cdt.core.dom.ast.IASTEnumerationSpecifier
import org.eclipse.cdt.core.dom.ast.IASTFieldReference
import org.eclipse.cdt.core.dom.ast.IASTFunctionDeclarator
import org.eclipse.cdt.core.dom.ast.IASTName
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IBinding
import org.eclipse.cdt.core.dom.ast.ICompositeType
import org.eclipse.cdt.core.dom.ast.IField
import org.eclipse.cdt.core.dom.ast.IProblemBinding
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * A translation of CReduce's `SimplifyStruct` (clang_delta) transformation.
 *
 * It replaces a struct that has exactly one field with the type of that field. Every `struct S2` type
 * is rewritten to the inner `struct S1`, and the single-field member access is elided (`v.f.x`
 * becomes `v.x`). One variant is produced per such struct.
 *
 * CReduce requires the field to be a named struct/union. This port also accepts any type that is
 * written entirely before the field name, such as `int` or a typedef name, so `struct S { int f; } v;`
 * becomes `int v;`. The width of a bit-field is dropped. Pointer, array and function fields do not
 * qualify, because a part of their type belongs to the declarator.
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
    // struct, the single field and the replacement spelling (the type of the field).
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
      val (field, replacement, isRecord) = eligibleField
      val replacements = ArrayList<SingleTextReplacement>()
      for (specifier in specifiersByKey[key].orEmpty()) {
        val declaration = specifier.parent
        // `struct S1;` is harmless, but compilers warn about `int;`, and property tests often reject
        // programs with such a warning.
        val declaresNothing =
          declaration is IASTSimpleDeclaration && declaration.declarators.isEmpty()
        val rewrite =
          if (declaresNothing && !isRecord) {
            deleteNode(declaration)
          } else {
            replaceNode(specifier, replacement)
          }
        rewrite?.let { replacements.add(it) }
      }
      for (reference in translationUnit.getReferences(field)) {
        val fieldReference = reference.parent as? IASTFieldReference ?: continue
        replacements.addAll(elideFieldAccess(fieldReference))
      }
      multiReplacementOrNull(toDisjointReplacements(replacements))?.let { transformations.add(it) }
    }
    return transformations.build()
  }

  /**
   * A struct's single field paired with the spelling its `struct S2` type should be replaced by.
   * [isRecord] tells whether that spelling is `struct S1`/`union S1`.
   */
  private data class FieldReplacement(
    val field: IField,
    val replacement: String,
    val isRecord: Boolean,
  )

  /**
   * Rewrites `owner.f` to `owner`, and `owner->f` to `(*owner)`. The text of the owner is not
   * touched, so that accesses nested in it, as in `a[v.f].f`, can be rewritten too.
   */
  private fun elideFieldAccess(access: IASTFieldReference): List<SingleTextReplacement> {
    val owner = access.fieldOwner ?: return emptyList()
    val ownerEnd = owner.fileLocation?.nodeEnd ?: return emptyList()
    val accessEnd = access.fileLocation?.nodeEnd ?: return emptyList()
    val isArrow = access.isPointerDereference
    val suffix =
      SingleTextReplacement(
        offset = ownerEnd,
        length = accessEnd - ownerEnd,
        replacement = if (isArrow) ")" else "",
      )
    return if (isArrow) listOfNotNull(insertBeforeNode(owner, "(*"), suffix) else listOf(suffix)
  }

  /** The single field of [composite] and its type, or null if [composite] does not qualify. */
  private fun qualifyingField(composite: IASTCompositeTypeSpecifier): FieldReplacement? {
    if (composite.key != IASTCompositeTypeSpecifier.k_struct) {
      return null
    }
    val members = composite.members.filterIsInstance<IASTSimpleDeclaration>()
    val declarator = members.flatMap { it.declarators.asList() }.singleOrNull() ?: return null
    val field = declarator.name.resolveBinding() as? IField ?: return null
    val fieldType = unwrapType(field.type)
    if (fieldType is ICompositeType && fieldType.name.isNotEmpty()) {
      return FieldReplacement(field, compositeTypeName(fieldType), isRecord = true)
    }
    val specifier = members.first { declarator in it.declarators }.declSpecifier
    // Copying a definition to every use would define the type several times.
    val definesType =
      specifier is IASTCompositeTypeSpecifier || specifier is IASTEnumerationSpecifier
    if (definesType || !isTypeBeforeName(declarator)) {
      return null
    }
    return FieldReplacement(field, specifier.rawSignature, isRecord = false)
  }

  private fun isTypeBeforeName(declarator: IASTDeclarator): Boolean =
    declarator.pointerOperators.isEmpty() &&
      declarator.nestedDeclarator == null &&
      declarator !is IASTArrayDeclarator &&
      declarator !is IASTFunctionDeclarator

  private fun typeKey(name: IASTName): Any {
    val binding = name.resolveBinding()
    if (binding is IBinding && binding !is IProblemBinding) {
      return binding
    }
    val text = name.toString()
    return if (text.isEmpty()) name else "tag:$text"
  }
}
