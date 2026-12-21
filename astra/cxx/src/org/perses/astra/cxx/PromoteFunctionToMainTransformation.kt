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
import org.eclipse.cdt.core.dom.ast.IASTDeclarator
import org.eclipse.cdt.core.dom.ast.IASTFunctionDefinition
import org.eclipse.cdt.core.dom.ast.IASTNode
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IFunction
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * Deletes `main` and renames another defined function `f` to `main`, so the program keeps one entry
 * point while losing a whole function. For example, in
 *
 * ```
 * V b() { return (V){b}; }
 * main() {}
 * ```
 *
 * the variant is `V main() { return (V){main}; }`. A compiler crash rarely depends on what `main`
 * does, only on the program still linking.
 *
 * One variant per function definition other than `main`, emitted only when `main` is defined. Every
 * declaration of `main` is removed; every declaration and reference of `f` is renamed. Remaining
 * references to the old `main` are left as they are and now name `f`. The result is often not
 * standard C (`main` may get a non-`int` return type or parameters it does not allow); property
 * testing decides. CReduce has no counterpart.
 */
class PromoteFunctionToMainTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val definedFunctions =
      translationUnit.declarations.filterIsInstance<IASTFunctionDefinition>().mapNotNull {
        innermostDeclarator(it.declarator).name.resolveBinding() as? IFunction
      }
    val main = definedFunctions.firstOrNull { it.name == MAIN } ?: return ImmutableList.of()
    val mainRemovals = mainRemovals(translationUnit, main) ?: return ImmutableList.of()

    val transformations = ImmutableList.builder<Transformation>()
    for (function in definedFunctions) {
      if (function == main || function.name.isEmpty()) {
        continue
      }
      val renames = ArrayList<SingleTextReplacement>()
      for (name in translationUnit.getDeclarationsInAST(function)) {
        replaceNode(name, MAIN)?.let { renames.add(it) }
      }
      for (name in translationUnit.getReferences(function)) {
        replaceNode(name, MAIN)?.let { renames.add(it) }
      }
      val outsideMain = renames.filter { rename -> mainRemovals.none { it.overlaps(rename) } }
      multiReplacementOrNull(toDisjointReplacements(mainRemovals + outsideMain))?.let {
        transformations.add(it)
      }
    }
    return transformations.build()
  }

  /** Deletions of every declaration of [main], or null if one of them cannot be located. */
  private fun mainRemovals(
    translationUnit: IASTTranslationUnit,
    main: IFunction,
  ): List<SingleTextReplacement>? {
    val removals = ArrayList<SingleTextReplacement>()
    for (name in translationUnit.getDeclarationsInAST(main)) {
      val removal =
        when (val owner = declarationOwner(name)) {
          is IASTFunctionDefinition -> deleteNode(owner)
          is IASTSimpleDeclaration -> {
            val index = owner.declarators.indexOfFirst { innermostDeclarator(it).name == name }
            if (index < 0) null else removeDeclaratorAt(owner, index)
          }
          else -> null
        } ?: return null
      removals.add(removal)
    }
    return removals
  }

  private fun declarationOwner(node: IASTNode): IASTNode? {
    var current: IASTNode? = node.parent
    while (
      current != null && current !is IASTFunctionDefinition && current !is IASTSimpleDeclaration
    ) {
      current = current.parent
    }
    return current
  }

  /** The declarator that holds the name, e.g. `f` in `int (*f(void))(int)`. */
  private fun innermostDeclarator(declarator: IASTDeclarator): IASTDeclarator {
    var current = declarator
    while (current.nestedDeclarator != null) {
      current = current.nestedDeclarator
    }
    return current
  }

  private fun SingleTextReplacement.overlaps(other: SingleTextReplacement): Boolean =
    offset < other.offset + other.length && other.offset < offset + length

  companion object {
    private const val MAIN = "main"
  }
}
