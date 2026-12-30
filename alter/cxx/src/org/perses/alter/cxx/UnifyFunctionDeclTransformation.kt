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
import org.eclipse.cdt.core.dom.ast.IASTDeclSpecifier
import org.eclipse.cdt.core.dom.ast.IASTFunctionDeclarator
import org.eclipse.cdt.core.dom.ast.IASTFunctionDefinition
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IBinding
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * A translation of CReduce's `UnifyFunctionDecl` (clang_delta) transformation.
 *
 * When a function has a non-static definition but a separate `static` declaration, it makes the
 * definition static and removes the redundant declaration(s): `static int f(); int f() { ... }`
 * becomes `static int f() { ... }`. One variant is produced per such function.
 */
class UnifyFunctionDeclTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  private class FunctionInfo {
    var definition: IASTFunctionDefinition? = null
    val declarations = ArrayList<IASTSimpleDeclaration>()
  }

  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    // Group a function's definition and separate declarations by binding (discovery order).
    val functions = LinkedHashMap<IBinding, FunctionInfo>()
    translationUnit.forEachDeclaration { declaration ->
      when (declaration) {
        is IASTFunctionDefinition -> {
          val binding = declaration.declarator.name.resolveBinding() ?: return@forEachDeclaration
          functions.getOrPut(binding) { FunctionInfo() }.definition = declaration
        }
        is IASTSimpleDeclaration -> {
          for (declarator in declaration.declarators) {
            if (declarator is IASTFunctionDeclarator) {
              val binding = declarator.name.resolveBinding() ?: continue
              functions.getOrPut(binding) { FunctionInfo() }.declarations.add(declaration)
            }
          }
        }
      }
    }

    val transformations = ImmutableList.builder<Transformation>()
    for (info in functions.values) {
      buildReplacement(info)?.let { transformations.add(it) }
    }
    return transformations.build()
  }

  private fun buildReplacement(info: FunctionInfo): Transformation? {
    val definition = info.definition ?: return null
    // The definition must not already be static.
    if (definition.declSpecifier.storageClass == IASTDeclSpecifier.sc_static) {
      return null
    }
    // At least one separate declaration must be static.
    val staticDeclarations =
      info.declarations.filter { it.declSpecifier.storageClass == IASTDeclSpecifier.sc_static }
    if (staticDeclarations.isEmpty()) {
      return null
    }

    val replacements = ArrayList<SingleTextReplacement>()
    insertBeforeNode(definition, "static ")?.let { replacements.add(it) }
    // Remove every separate declaration of this function (only one is usually static; removing all
    // separate declarations leaves the single static definition).
    for (declaration in info.declarations) {
      deleteNode(declaration)?.let { replacements.add(it) }
    }
    return multiReplacementOrNull(toDisjointReplacements(replacements))
  }
}
