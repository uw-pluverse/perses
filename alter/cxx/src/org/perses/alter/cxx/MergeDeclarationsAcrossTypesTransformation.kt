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
import org.eclipse.cdt.core.dom.ast.IASTCompoundStatement
import org.eclipse.cdt.core.dom.ast.IASTDeclarationStatement
import org.eclipse.cdt.core.dom.ast.IASTEnumerationSpecifier
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IVariable
import org.perses.alter.Transformation

/**
 * Merges two declarations of different types from the same scope by giving both the type of one of
 * them: `int a; char b;` becomes `int a, b;` or `char a, b;`. It covers global variables, the
 * variables of a block and the fields of a struct or union.
 *
 * The merged declaration takes the place of the earlier one. A storage class or qualifier goes with
 * the type it is written with: `static int a; char b;` becomes `static int a, b;` or `char a, b;`.
 *
 * To avoid trying every pair of declarations, only the first declaration written with a given type
 * offers that type to the others. A definition of a struct, union or enum is never merged.
 *
 * CReduce has no counterpart: [CombineGlobalVarDeclTransformation] and
 * [CombineLocalVarDeclTransformation] need the types to be the same already, and skip fields.
 */
class MergeDeclarationsAcrossTypesTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    transformations.addAll(
      mergeWithinScope(translationUnit.declarations.filterIsInstance<IASTSimpleDeclaration>()),
    )
    translationUnit.forEachDeclSpecifier { specifier ->
      if (specifier is IASTCompositeTypeSpecifier) {
        transformations.addAll(
          mergeWithinScope(specifier.members.filterIsInstance<IASTSimpleDeclaration>()),
        )
      }
    }
    translationUnit.forEachStatement { statement ->
      if (statement is IASTCompoundStatement) {
        transformations.addAll(
          mergeWithinScope(
            statement.statements
              .filterIsInstance<IASTDeclarationStatement>()
              .mapNotNull { it.declaration as? IASTSimpleDeclaration },
          ),
        )
      }
    }
    return transformations.build()
  }

  private fun mergeWithinScope(
    declarationsInScope: List<IASTSimpleDeclaration>,
  ): List<Transformation> {
    val declarations = declarationsInScope.filter { isMergeable(it) }
    val firstOfEachType = declarations.distinctBy { typeText(it) }.toSet()
    val result = ArrayList<Transformation>()
    for ((index, later) in declarations.withIndex()) {
      for (earlier in declarations.subList(0, index)) {
        if (earlier in firstOfEachType) {
          merge(earlier, later, typeText(earlier))?.let { result.add(it) }
        }
        if (later in firstOfEachType) {
          merge(earlier, later, typeText(later))?.let { result.add(it) }
        }
      }
    }
    return result
  }

  private fun isMergeable(declaration: IASTSimpleDeclaration): Boolean {
    val specifier = declaration.declSpecifier
    return specifier !is IASTCompositeTypeSpecifier &&
      specifier !is IASTEnumerationSpecifier &&
      declaration.declarators.isNotEmpty() &&
      declaration.declarators.all { it.name.resolveBinding() is IVariable }
  }

  private fun typeText(declaration: IASTSimpleDeclaration): String =
    declaration.declSpecifier.rawSignature

  private fun merge(
    earlier: IASTSimpleDeclaration,
    later: IASTSimpleDeclaration,
    type: String,
  ): Transformation? {
    val laterDeclarators = later.declarators.joinToString(", ") { it.rawSignature }
    return multiReplacementOrNull(
      listOf(
        replaceNode(earlier.declSpecifier, type) ?: return null,
        insertAfterNode(earlier.declarators.last(), ", $laterDeclarators") ?: return null,
        deleteNode(enclosingStatementOrDeclaration(later)) ?: return null,
      ),
    )
  }
}
