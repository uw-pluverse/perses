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
package org.perses.reduction.reducer.astra

import com.google.common.collect.ImmutableList
import org.perses.astra.cxx.ReplaceIdentifierTransformation
import org.perses.reduction.AbstractSparTreeReducer
import org.perses.reduction.ReducerContext

object CxxIdentifierReplacementReducerAnnotation : AbstractAstraReducerAnnotation(
  shortName = "astra_cxx_identifier_replacer",
  description =
    "Replace the uses of a C/C++ variable, function or field with another one of the same kind.",
) {
  override fun create(reducerContext: ReducerContext): ImmutableList<AbstractSparTreeReducer> =
    ImmutableList.of(
      SingleEditAstraReducer(
        this,
        reducerContext,
        ReplaceIdentifierTransformation(cdtDialectOf(reducerContext)),
      ),
    )
}
