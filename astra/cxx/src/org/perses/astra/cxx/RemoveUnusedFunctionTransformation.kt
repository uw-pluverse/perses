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
import org.eclipse.cdt.core.dom.ast.IASTFunctionDeclarator
import org.eclipse.cdt.core.dom.ast.IASTFunctionDefinition
import org.eclipse.cdt.core.dom.ast.IASTName
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IFunction
import org.perses.astra.Transformation

/**
 * A translation of CReduce's `RemoveUnusedFunction` (clang_delta) transformation.
 *
 * It removes functions that are never referenced (called or address-taken), one variant per
 * removed node. A function *definition* is deleted whole; a function *declaration* is deleted like
 * an unused variable (a sole declarator removes the whole declaration, one of a group removes just
 * the declarator and an adjacent comma). `main` is never removed.
 *
 * This composes with [ReplaceFunctionDefWithDeclTransformation]: a definition can first be reduced
 * to a declaration, which -- once the function is uncalled -- this transformation then removes.
 */
class RemoveUnusedFunctionTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachDeclaration { declaration ->
      when (declaration) {
        is IASTFunctionDefinition -> {
          if (isUnusedFunction(declaration.declarator.name, translationUnit)) {
            deleteNode(declaration)?.let { transformations.add(it) }
          }
        }
        is IASTSimpleDeclaration -> {
          val declarators = declaration.declarators
          for (index in declarators.indices) {
            val declarator = declarators[index]
            if (declarator is IASTFunctionDeclarator &&
              isUnusedFunction(declarator.name, translationUnit)
            ) {
              removeDeclaratorAt(declaration, index)?.let { transformations.add(it) }
            }
          }
        }
      }
    }
    return transformations.build()
  }

  private fun isUnusedFunction(
    name: IASTName,
    translationUnit: IASTTranslationUnit,
  ): Boolean {
    val binding = name.resolveBinding()
    if (binding !is IFunction || binding.name == "main") {
      return false
    }
    return translationUnit.hasNoReferences(binding)
  }
}
