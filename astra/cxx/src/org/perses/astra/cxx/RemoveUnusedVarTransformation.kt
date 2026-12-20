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
import org.eclipse.cdt.core.dom.ast.IASTDeclarator
import org.eclipse.cdt.core.dom.ast.IASTEnumerationSpecifier
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IField
import org.eclipse.cdt.core.dom.ast.IParameter
import org.eclipse.cdt.core.dom.ast.IVariable
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * A translation of CReduce's `RemoveUnusedVar` (clang_delta) transformation.
 *
 * It removes local/global variable declarations that are never used. Each unused declarator yields
 * one variant that deletes it: a sole declarator removes the whole declaration statement (e.g.
 * `int a;`), while one declarator of a group removes just that declarator and an adjacent comma
 * (e.g. `int a, b;` -> `int b;`). A declaration whose specifier *defines* a type (a struct/union or
 * enum body) keeps the body and removes only the declared name.
 *
 * Collection is liberal: anything that cannot be confidently resolved is simply skipped, never
 * mis-removed, and since produced variants are filtered by property testing, validity is not
 * required.
 */
class RemoveUnusedVarTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachSimpleDeclaration { declaration ->
      val declarators = declaration.declarators
      for (index in declarators.indices) {
        if (isUnusedVariable(declarators[index], translationUnit)) {
          buildRemoval(declaration, index)?.let { transformations.add(it) }
        }
      }
    }
    return transformations.build()
  }

  private fun isUnusedVariable(
    declarator: IASTDeclarator,
    translationUnit: IASTTranslationUnit,
  ): Boolean {
    // Only plain variables are eligible; parameters and struct/union fields are out of scope
    // (CReduce's RemoveUnusedVar only handles VarDecl). An unresolved binding is skipped rather than
    // risk removing something that is actually used.
    val binding = declarator.name.resolveBinding()
    if (binding !is IVariable || binding is IParameter || binding is IField) {
      return false
    }
    // "Unused" means there is no reference (use) to the variable anywhere in the translation unit.
    return translationUnit.hasNoReferences(binding)
  }

  private fun buildRemoval(
    declaration: IASTSimpleDeclaration,
    index: Int,
  ): SingleTextReplacement? {
    // Whether the specifier defines a type body (struct/union/enum) that must be preserved.
    val definesType =
      declaration.declSpecifier is IASTCompositeTypeSpecifier ||
        declaration.declSpecifier is IASTEnumerationSpecifier

    // A sole declarator with no type body removes the whole declaration statement; otherwise remove
    // only this declarator (plus an adjacent comma when it is one of a group), keeping any type body.
    return if (declaration.declarators.size == 1 && !definesType) {
      deleteNode(enclosingStatementOrDeclaration(declaration))
    } else {
      deleteListElementWithComma(declaration.declarators, index)
    }
  }
}
