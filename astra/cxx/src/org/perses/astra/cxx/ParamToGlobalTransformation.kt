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
import org.perses.astra.Transformation

/**
 * A translation of CReduce's `ParamToGlobal` (clang_delta) transformation.
 *
 * It lifts a parameter out of a function to a global variable, dropping the corresponding argument at
 * every call site. For example `int f(int x) { ... }` plus `f(1)` becomes `int x; int f() { ... }`
 * plus `f()`. One variant is produced per parameter.
 *
 * Unlike CReduce the lifted global keeps the parameter's name (CReduce renames it to avoid
 * conflicts); a collision merely yields an invalid variant, which is fine since variants are filtered
 * downstream by property testing.
 */
class ParamToGlobalTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> =
    ImmutableList.copyOf(
      collectParameterToVariableVariants(translationUnit) { definition, parameter ->
        val name = parameter.declarator.name.toString()
        if (name.isEmpty()) {
          return@collectParameterToVariableVariants null
        }
        // Declare the lifted parameter as a global just before the function definition.
        insertBeforeNode(definition, "${parameter.rawSignature};\n")
      },
    )
}
