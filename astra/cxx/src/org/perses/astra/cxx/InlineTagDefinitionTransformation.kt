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
import org.eclipse.cdt.core.dom.ast.IASTEnumerationSpecifier
import org.eclipse.cdt.core.dom.ast.IASTName
import org.eclipse.cdt.core.dom.ast.IASTNamedTypeSpecifier
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.perses.astra.Transformation

/**
 * Moves the definition of a struct, union or enum to its only use and drops the tag:
 * `struct A { int x; }; int a; struct A b;` becomes `int a; struct { int x; } b;`. The use can be any
 * mention of the type: a local or global variable, a field, a parameter, a cast.
 *
 * A type that is mentioned twice needs its tag, and copying the definition would grow the program,
 * so it is skipped. So is a definition that declares variables of its own.
 *
 * CReduce has no counterpart: [SimplifyStructUnionDeclTransformation] only joins the definition with a
 * global variable, and keeps the tag.
 */
class InlineTagDefinitionTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val definitions = ArrayList<IASTDeclSpecifier>()
    val mentions = ArrayList<IASTDeclSpecifier>()
    translationUnit.forEachDeclSpecifier { specifier ->
      when (specifier) {
        is IASTCompositeTypeSpecifier, is IASTEnumerationSpecifier -> definitions.add(specifier)
        is IASTElaboratedTypeSpecifier, is IASTNamedTypeSpecifier -> mentions.add(specifier)
      }
    }
    val mentionsOfTag = mentions.groupBy { tagName(it)?.resolveBinding() }

    val transformations = ImmutableList.builder<Transformation>()
    for (definition in definitions) {
      val binding = tagName(definition)?.resolveBinding() ?: continue
      val use = mentionsOfTag[binding]?.singleOrNull() ?: continue
      moveDefinitionToUse(definition, use)?.let { transformations.add(it) }
    }
    return transformations.build()
  }

  private fun moveDefinitionToUse(
    definition: IASTDeclSpecifier,
    use: IASTDeclSpecifier,
  ): Transformation? {
    val declaration = definition.parent as? IASTSimpleDeclaration ?: return null
    if (declaration.declarators.isNotEmpty() || definition.contains(use)) {
      return null
    }
    val untaggedDefinition = textWithoutTag(definition) ?: return null
    // `struct A` already has the keyword, unlike the bare `A` of C++. Only the name is replaced, to
    // keep qualifiers such as `static`.
    val replacement =
      if (use is IASTElaboratedTypeSpecifier) {
        KEYWORD.replaceFirst(untaggedDefinition, "")
      } else {
        untaggedDefinition
      }
    return multiReplacementOrNull(
      listOf(
        deleteNode(enclosingStatementOrDeclaration(declaration)) ?: return null,
        replaceNode(tagName(use) ?: return null, replacement) ?: return null,
      ),
    )
  }

  private fun textWithoutTag(definition: IASTDeclSpecifier): String? {
    val start = definition.fileLocation?.nodeOffset ?: return null
    val name = tagName(definition)?.fileLocation ?: return null
    return definition.rawSignature.removeRange(name.nodeOffset - start, name.nodeEnd - start)
  }

  private fun tagName(specifier: IASTDeclSpecifier): IASTName? =
    when (specifier) {
      is IASTCompositeTypeSpecifier -> specifier.name
      is IASTEnumerationSpecifier -> specifier.name
      is IASTElaboratedTypeSpecifier -> specifier.name
      is IASTNamedTypeSpecifier -> specifier.name
      else -> null
    }?.takeIf { it.toCharArray().isNotEmpty() }

  private companion object {
    private val KEYWORD = Regex("^(struct|union|enum|class)\\s*")
  }
}
