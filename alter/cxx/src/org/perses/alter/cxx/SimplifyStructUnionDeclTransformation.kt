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
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IBinding
import org.perses.alter.MultiTextReplacement
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * A translation of CReduce's `SimplifyStructUnionDecl` (clang_delta) transformation.
 *
 * It folds a global variable declared with a struct/union type into that type's definition:
 * `struct S { ... }; struct S g;` becomes `struct S { ... } g;`. Each later variable declaration of a
 * defined struct/union is, in turn, combined with the definition, yielding one variant per pair.
 *
 * Unlike CReduce, the tag name is never dropped even when it becomes removable; keeping it is always
 * valid, and validity is not required anyway since variants are filtered downstream by property
 * testing.
 */
class SimplifyStructUnionDeclTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    // First definition declaration of each record (in source order), and the later variable
    // declarations that use it.
    val definitions = HashMap<IBinding, IASTSimpleDeclaration>()
    val combinations = ArrayList<DefinitionAndUse>()

    for (declaration in translationUnit.declarations.filterIsInstance<IASTSimpleDeclaration>()) {
      when (val specifier = declaration.declSpecifier) {
        is IASTCompositeTypeSpecifier -> {
          specifier.name.resolveBinding()?.let { definitions.putIfAbsent(it, declaration) }
        }
        is IASTElaboratedTypeSpecifier -> {
          if (declaration.declarators.isNotEmpty()) {
            val binding = specifier.name.resolveBinding()
            val definition = if (binding != null) definitions[binding] else null
            if (definition != null) {
              combinations.add(DefinitionAndUse(definition, declaration))
            }
          }
        }
      }
    }

    val transformations = ImmutableList.builder<Transformation>()
    for ((definition, use) in combinations) {
      buildCombination(definition, use)?.let { transformations.add(it) }
    }
    return transformations.build()
  }

  /** A record's defining declaration and a later variable declaration that uses the record type. */
  private data class DefinitionAndUse(
    val definition: IASTSimpleDeclaration,
    val use: IASTSimpleDeclaration,
  )

  private fun buildCombination(
    definition: IASTSimpleDeclaration,
    use: IASTSimpleDeclaration,
  ): Transformation? {
    val useDeclaratorsText = use.declarators.joinToString(", ") { it.rawSignature }

    val insertion =
      if (definition.declarators.isNotEmpty()) {
        // `struct S { ... } x;` -> append `, <use>` after the last declarator.
        val location = definition.declarators.last().fileLocation ?: return null
        SingleTextReplacement(location.nodeEnd, 0, ", $useDeclaratorsText")
      } else {
        // `struct S { ... };` -> append `<use>` after the closing brace of the definition.
        val location = definition.declSpecifier.fileLocation ?: return null
        SingleTextReplacement(location.nodeEnd, 0, " $useDeclaratorsText")
      }
    val removal = deleteNode(use) ?: return null
    return MultiTextReplacement(ImmutableList.of(insertion, removal))
  }
}
