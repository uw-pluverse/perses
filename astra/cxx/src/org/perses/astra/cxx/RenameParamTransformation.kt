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
import org.eclipse.cdt.core.dom.ast.IASTFunctionDefinition
import org.eclipse.cdt.core.dom.ast.IASTStandardFunctionDeclarator
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IBinding
import org.eclipse.cdt.core.dom.ast.IParameter
import org.perses.astra.Transformation

/**
 * A translation of CReduce's `RenameParam` (clang_delta) transformation.
 *
 * It renames function parameters to `p1`, `p2`, ... within each function (numbering restarts per
 * function) to canonicalize the program. This is a single whole-program rename, so it produces a
 * single variant.
 */
class RenameParamTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val bindingToName = LinkedHashMap<IBinding, String>()
    translationUnit.forEachDeclaration { declaration ->
      val declarator = (declaration as? IASTFunctionDefinition)?.declarator
      if (declarator is IASTStandardFunctionDeclarator) {
        var index = 1
        for (parameter in declarator.parameters) {
          val binding = parameter.declarator.name.resolveBinding()
          if (binding is IParameter) {
            bindingToName.putIfAbsent(binding, "p$index")
          }
          index++
        }
      }
    }
    if (bindingToName.isEmpty()) {
      return ImmutableList.of()
    }
    return ImmutableList.copyOf(listOfNotNull(translationUnit.renameBindings(bindingToName)))
  }
}
