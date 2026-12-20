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
import org.eclipse.cdt.core.dom.ast.IASTDeclarator
import org.eclipse.cdt.core.dom.ast.IASTFunctionDeclarator
import org.eclipse.cdt.core.dom.ast.IASTFunctionDefinition
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IBinding
import org.eclipse.cdt.core.dom.ast.IFunction
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * A translation of CReduce's `ReplaceUndefinedFunction` (clang_delta) transformation.
 *
 * When two or more undefined functions (declared but never defined) share the same type, it keeps the
 * first and replaces each of the others with it: the other's declaration is removed and every call to
 * it is renamed to the first. One variant is produced per (first, other) pair.
 *
 * Produced variants need not be valid, since they are filtered downstream by property testing.
 */
class ReplaceUndefinedFunctionTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val definedFunctions = HashSet<IBinding>()
    translationUnit.forEachDeclaration { declaration ->
      if (declaration is IASTFunctionDefinition) {
        declaration.declarator.name
          .resolveBinding()
          ?.let { definedFunctions.add(it) }
      }
    }

    // Undefined functions in first-discovery order, each with the declarators that declare it.
    val undefinedDeclarators = LinkedHashMap<IFunction, MutableList<IASTFunctionDeclarator>>()
    translationUnit.forEachDeclaration { declaration ->
      if (declaration is IASTSimpleDeclaration) {
        for (declarator in declaration.declarators) {
          if (declarator is IASTFunctionDeclarator) {
            val binding = declarator.name.resolveBinding()
            if (binding is IFunction && binding !in definedFunctions) {
              undefinedDeclarators.getOrPut(binding) { ArrayList() }.add(declarator)
            }
          }
        }
      }
    }

    // Group the undefined functions by type, preserving discovery order.
    val byType = LinkedHashMap<String, MutableList<IFunction>>()
    for (function in undefinedDeclarators.keys) {
      byType.getOrPut(ASTTypeUtil.getType(function.type)) { ArrayList() }.add(function)
    }

    val transformations = ImmutableList.builder<Transformation>()
    for (group in byType.values) {
      if (group.size < 2) {
        continue
      }
      val replacementName = group[0].name
      for (i in 1 until group.size) {
        val replaced = group[i]
        buildReplacement(
          translationUnit,
          replaced,
          undefinedDeclarators.getValue(replaced),
          replacementName,
        )?.let { transformations.add(it) }
      }
    }
    return transformations.build()
  }

  private fun buildReplacement(
    translationUnit: IASTTranslationUnit,
    replaced: IFunction,
    declarators: List<IASTFunctionDeclarator>,
    replacementName: String,
  ): Transformation? {
    val replacements = ArrayList<SingleTextReplacement>()
    // Remove every declaration of the replaced function.
    for (declarator in declarators) {
      buildDeclaratorRemoval(declarator)?.let { replacements.add(it) }
    }
    // Rename every call site to the kept function.
    for (reference in translationUnit.getReferences(replaced)) {
      replaceNode(reference, replacementName)?.let { replacements.add(it) }
    }
    return multiReplacementOrNull(toDisjointReplacements(replacements))
  }

  private fun buildDeclaratorRemoval(declarator: IASTDeclarator): SingleTextReplacement? {
    val declaration = declarator.parent as? IASTSimpleDeclaration ?: return null
    return removeDeclaratorAt(declaration, declaration.declarators.indexOf(declarator))
  }
}
