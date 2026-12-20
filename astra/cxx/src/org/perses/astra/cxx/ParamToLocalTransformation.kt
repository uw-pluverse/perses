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
import org.eclipse.cdt.core.dom.ast.IASTCompoundStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * A translation of CReduce's `ParamToLocal` (clang_delta) transformation.
 *
 * It removes a parameter from a function and re-declares it as a local variable initialized to `0`,
 * also dropping the corresponding argument at every call site. For example `int f(int x) { ... }` plus
 * `f(1)` becomes `int f() { int x = 0; ... }` plus `f()`. One variant is produced per parameter.
 *
 * Produced variants need not be valid, since they are filtered downstream by property testing.
 */
class ParamToLocalTransformation(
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
        // Insert `<param> = 0;` just after the body's opening brace.
        val body =
          definition.body as? IASTCompoundStatement
            ?: return@collectParameterToVariableVariants null
        val location = body.fileLocation ?: return@collectParameterToVariableVariants null
        SingleTextReplacement(location.nodeOffset + 1, 0, " ${parameter.rawSignature} = 0;")
      },
    )
}
