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
import org.eclipse.cdt.core.dom.ast.IASTDeclaration
import org.eclipse.cdt.core.dom.ast.IASTFunctionDefinition
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IFunction
import org.perses.alter.MultiTextReplacement
import org.perses.alter.Transformation

/**
 * A translation of CReduce's `MoveGlobalVar` (clang_delta) transformation.
 *
 * It moves a global variable/struct/union declaration that appears after the first function up to
 * just before that function: one variant per such declaration. This canonicalizes declaration order
 * (and can let a later pass see a global before its first use).
 *
 * CReduce's special handling for lifting a non-top `printf` declaration to the very top is not ported;
 * only ordinary global declarations are moved. Produced variants need not be valid, since they are
 * filtered downstream by property testing.
 */
class MoveGlobalVarTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    var firstFunction: IASTDeclaration? = null
    for (declaration in translationUnit.declarations) {
      if (isFunctionDeclaration(declaration)) {
        if (firstFunction == null) {
          firstFunction = declaration
        }
      } else if (declaration is IASTSimpleDeclaration && firstFunction != null) {
        buildMove(declaration, firstFunction)?.let { transformations.add(it) }
      }
    }
    return transformations.build()
  }

  private fun isFunctionDeclaration(declaration: IASTDeclaration): Boolean =
    declaration is IASTFunctionDefinition ||
      // A function declaration's name binds to a function; a function-pointer *variable* (e.g.
      // `int (*fp)(void)`) has an IASTFunctionDeclarator too but binds to a variable, so check the
      // binding rather than the declarator shape.
      (
        declaration is IASTSimpleDeclaration &&
          declaration.declarators
            .firstOrNull()
            ?.name
            ?.resolveBinding() is IFunction
      )

  private fun buildMove(
    declaration: IASTSimpleDeclaration,
    firstFunction: IASTDeclaration,
  ): Transformation? {
    val insertion = insertBeforeNode(firstFunction, "${declaration.rawSignature}\n") ?: return null
    val removal = deleteNode(declaration) ?: return null
    return MultiTextReplacement(ImmutableList.of(insertion, removal))
  }
}
