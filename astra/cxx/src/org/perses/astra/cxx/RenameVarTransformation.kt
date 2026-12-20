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
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IBinding
import org.eclipse.cdt.core.dom.ast.IField
import org.eclipse.cdt.core.dom.ast.IParameter
import org.eclipse.cdt.core.dom.ast.IVariable
import org.perses.astra.Transformation

/**
 * A translation of CReduce's `RenameVar` (clang_delta) transformation.
 *
 * It renames all global and local variables to the single letters `a`, `b`, ..., `z` to canonicalize
 * the program. Like CReduce, it does nothing when there are more than 26 variables. This is a single
 * whole-program rename, so it produces a single variant.
 */
class RenameVarTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    // Variables (not parameters or fields), in first-discovery order.
    val variables = LinkedHashSet<IVariable>()
    translationUnit.forEachSimpleDeclaration { declaration ->
      for (declarator in declaration.declarators) {
        val binding = declarator.name.resolveBinding()
        if (binding is IVariable && binding !is IParameter && binding !is IField) {
          variables.add(binding)
        }
      }
    }
    if (variables.isEmpty() || variables.size > MAX_NAMES) {
      return ImmutableList.of()
    }

    val bindingToName = LinkedHashMap<IBinding, String>()
    var next = 'a'
    for (variable in variables) {
      bindingToName[variable] = next.toString()
      next++
    }
    return ImmutableList.copyOf(listOfNotNull(translationUnit.renameBindings(bindingToName)))
  }

  private companion object {
    const val MAX_NAMES = 26
  }
}
