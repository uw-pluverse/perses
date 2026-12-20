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
import org.eclipse.cdt.core.dom.ast.IASTDeclSpecifier
import org.eclipse.cdt.core.dom.ast.IASTDeclarator
import org.eclipse.cdt.core.dom.ast.IASTFunctionDefinition
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IField
import org.eclipse.cdt.core.dom.ast.IParameter
import org.eclipse.cdt.core.dom.ast.IVariable
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * A translation of CReduce's `LocalToGlobal` (clang_delta) transformation.
 *
 * It moves a non-static local variable to the global scope, renaming it to `<function>_<var>` to
 * avoid name clashes: a global declaration is inserted before the function, the local declaration is
 * removed, and every reference is renamed. One variant is produced per local variable.
 *
 * Produced variants need not be valid, since they are filtered downstream by property testing.
 */
class LocalToGlobalTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachDeclaration { declaration ->
      if (declaration is IASTFunctionDefinition) {
        collectLocals(declaration, translationUnit, transformations)
      }
    }
    return transformations.build()
  }

  private fun collectLocals(
    definition: IASTFunctionDefinition,
    translationUnit: IASTTranslationUnit,
    transformations: ImmutableList.Builder<Transformation>,
  ) {
    val functionName = definition.declarator.name.toString()
    val body = definition.body ?: return
    body.forEachSimpleDeclaration { declaration ->
      val storageClass = declaration.declSpecifier.storageClass
      if (storageClass == IASTDeclSpecifier.sc_static ||
        storageClass == IASTDeclSpecifier.sc_extern
      ) {
        return@forEachSimpleDeclaration
      }
      val declarators = declaration.declarators
      for (index in declarators.indices) {
        val binding = declarators[index].name.resolveBinding()
        if (binding is IVariable && binding !is IParameter && binding !is IField) {
          buildMove(definition, declaration, declarators[index], index, binding, functionName)
            ?.let { transformations.add(it) }
        }
      }
    }
  }

  private fun buildMove(
    definition: IASTFunctionDefinition,
    declaration: IASTSimpleDeclaration,
    declarator: IASTDeclarator,
    index: Int,
    binding: IVariable,
    functionName: String,
  ): Transformation? {
    val varName = binding.name
    if (varName.isEmpty()) {
      return null
    }
    val newName = "${functionName}_$varName"
    val globalText = buildGlobalDeclaration(declaration, declarator, newName) ?: return null

    val replacements = ArrayList<SingleTextReplacement>()
    insertBeforeNode(definition, globalText)?.let { replacements.add(it) }
    removeDeclaratorAt(declaration, index)?.let { replacements.add(it) }
    val translationUnit = definition.translationUnit
    for (reference in translationUnit.getReferences(binding)) {
      replaceNode(reference, newName)?.let { replacements.add(it) }
    }
    return multiReplacementOrNull(toDisjointReplacements(replacements))
  }

  /**
   * The global declaration text for the moved variable: the declaration specifier plus the original
   * declarator (preserving pointer/array/initializer syntax) with the name swapped to [newName].
   */
  private fun buildGlobalDeclaration(
    declaration: IASTSimpleDeclaration,
    declarator: IASTDeclarator,
    newName: String,
  ): String? {
    val declaratorText = declarator.rawSignature
    val nameLocation = declarator.name.fileLocation ?: return null
    val declaratorLocation = declarator.fileLocation ?: return null
    val nameStart = nameLocation.nodeOffset - declaratorLocation.nodeOffset
    if (nameStart < 0 || nameStart + nameLocation.nodeLength > declaratorText.length) {
      return null
    }
    val renamedDeclarator =
      declaratorText.substring(0, nameStart) + newName +
        declaratorText.substring(nameStart + nameLocation.nodeLength)
    return "${declaration.declSpecifier.rawSignature} $renamedDeclarator;\n"
  }
}
