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
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IBinding
import org.eclipse.cdt.core.dom.ast.IFunction
import org.perses.astra.Transformation

/**
 * A translation of CReduce's `RenameFun` (clang_delta) transformation.
 *
 * It renames functions to `fn1`, `fn2`, ... to canonicalize the program. `main` is left alone so the
 * program still links. This is a single whole-program rename, so it produces a single variant.
 */
class RenameFunTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    // Functions (excluding main), in first-discovery order across definitions and declarations.
    val functions = LinkedHashSet<IFunction>()
    translationUnit.forEachDeclaration { declaration ->
      when (declaration) {
        is IASTFunctionDefinition ->
          addFunction(
            declaration.declarator.name.resolveBinding(),
            functions,
          )
        is IASTSimpleDeclaration ->
          for (declarator in declaration.declarators) {
            if (declarator is IASTFunctionDeclarator) {
              addFunction(declarator.name.resolveBinding(), functions)
            }
          }
      }
    }
    if (functions.isEmpty()) {
      return ImmutableList.of()
    }

    val bindingToName = LinkedHashMap<IBinding, String>()
    var index = 1
    for (function in functions) {
      bindingToName[function] = "fn$index"
      index++
    }
    return ImmutableList.copyOf(listOfNotNull(translationUnit.renameBindings(bindingToName)))
  }

  private fun addFunction(
    binding: IBinding?,
    into: MutableSet<IFunction>,
  ) {
    if (binding is IFunction && binding.name != "main") {
      into.add(binding)
    }
  }
}
