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
import org.eclipse.cdt.core.dom.ast.ASTTypeUtil
import org.eclipse.cdt.core.dom.ast.IASTCompositeTypeSpecifier
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.ITypedef
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * A transformation that replaces uses of typedefs with their actual underlying types.
 */
class TypedefToTypeTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    val typedefMap = collectTypedefs(translationUnit)

    // 2. For each typedef, find all its references and create a single transformation
    // that replaces all of them with the real type and deletes the typedef declaration.
    for ((typedef, declaration) in typedefMap) {
      val references = translationUnit.getReferences(typedef)

      val realType = typedef.type
      val realTypeString = ASTTypeUtil.getType(realType)

      val replacements = ImmutableList.builder<SingleTextReplacement>()

      // Replace all usage sites.
      for (name in references) {
        replaceNode(name, realTypeString)?.let { replacements.add(it) }
      }
      replacements.addAll(
        translationUnit.replaceNameInAttributeArguments(typedef.name, realTypeString),
      )

      // Delete the typedef declaration if it's safe (a sole declarator that doesn't define a type
      // body).
      if (declaration.declarators.size == 1 &&
        declaration.declSpecifier !is IASTCompositeTypeSpecifier
      ) {
        deleteNode(declaration)?.let { replacements.add(it) }
      }

      multiReplacementOrNull(replacements.build())?.let { transformations.add(it) }
    }

    return transformations.build()
  }

  private fun collectTypedefs(
    translationUnit: IASTTranslationUnit,
  ): Map<ITypedef, IASTSimpleDeclaration> {
    val typedefs = mutableMapOf<ITypedef, IASTSimpleDeclaration>()
    translationUnit.forEachSimpleDeclaration { declaration ->
      for (declarator in declaration.declarators) {
        val binding = declarator.name.resolveBinding()
        if (binding is ITypedef) {
          typedefs[binding] = declaration
        }
      }
    }
    return typedefs
  }
}
