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
import org.eclipse.cdt.core.dom.ast.IASTElaboratedTypeSpecifier
import org.eclipse.cdt.core.dom.ast.IASTName
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IBinding
import org.eclipse.cdt.core.dom.ast.IField
import org.eclipse.cdt.core.dom.ast.IProblemBinding
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * A translation of CReduce's `EmptyStructToInt` (clang_delta) transformation.
 *
 * It replaces an "empty" struct/union with `int`: its definition and every elaborated use
 * (`struct X`) are rewritten to `int`, bundled into one variant per type. A type qualifies unless its
 * definition has a *referenced* field -- so empty definitions, definitions whose fields are all
 * unreferenced, and incomplete (only forward-declared) types all qualify. This is a conceptual
 * superset of CReduce (which handles the no-field, single-unreferenced-field, and no-definition
 * cases).
 *
 * Because the whole type specifier is replaced, no separate field-reference fix-ups are needed (an
 * unreferenced field has no uses to rewrite). Produced variants need not be valid, since they are
 * filtered downstream by property testing.
 */
class EmptyStructToIntTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    // Every `struct X`/`union X` specifier occurrence (definition + elaborated uses), keyed by type
    // in first-discovery order for determinism.
    val occurrences = LinkedHashMap<Any, MutableList<SingleTextReplacement>>()
    // Types whose definition has a referenced field; those are not "empty" and must be excluded.
    val ineligibleKeys = HashSet<Any>()

    translationUnit.forEachDeclSpecifier { declSpec ->
      val name =
        when (declSpec) {
          is IASTCompositeTypeSpecifier -> declSpec.name
          is IASTElaboratedTypeSpecifier -> declSpec.name
          else -> return@forEachDeclSpecifier
        }
      val key = typeKey(name)
      replaceNode(declSpec, "int")?.let { occurrences.getOrPut(key) { ArrayList() }.add(it) }
      if (declSpec is IASTCompositeTypeSpecifier && hasReferencedField(declSpec, translationUnit)) {
        ineligibleKeys.add(key)
      }
    }

    val transformations = ImmutableList.builder<Transformation>()
    for ((key, replacements) in occurrences) {
      if (key !in ineligibleKeys) {
        // A self-referential field (`struct S { struct S *p; }`) puts an elaborated `struct S` use
        // inside the definition; drop such contained occurrences so the replacements stay disjoint.
        multiReplacementOrNull(
          toDisjointReplacements(replacements),
        )?.let { transformations.add(it) }
      }
    }
    return transformations.build()
  }

  private fun hasReferencedField(
    composite: IASTCompositeTypeSpecifier,
    translationUnit: IASTTranslationUnit,
  ): Boolean {
    for (member in composite.members) {
      if (member is IASTSimpleDeclaration) {
        for (declarator in member.declarators) {
          val binding = declarator.name.resolveBinding()
          if (binding is IField && !translationUnit.hasNoReferences(binding)) {
            return true
          }
        }
      }
    }
    return false
  }

  /** A grouping key: the resolved type binding, or the specifier name's text when unresolved. */
  private fun typeKey(name: IASTName): Any {
    val binding = name.resolveBinding()
    if (binding is IBinding && binding !is IProblemBinding) {
      return binding
    }
    val text = name.toString()
    return if (text.isEmpty()) name else "tag:$text"
  }
}
