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
import org.perses.grammar.c.LanguageC
import org.perses.grammar.cpp.LanguageCpp
import org.perses.program.LanguageKind
import org.perses.reduction.AbstractSparTreeReducer
import org.perses.reduction.ReducerContext

/**
 * The reducer annotation for [AstraCxxReducer]. The common structure (the size trend and pipeline
 * registration contract) lives in [AbstractAstraReducerAnnotation]; this only supplies the C/C++
 * specifics — the short name, description, language predicate, and reducer construction.
 */
object AstraCxxReducerAnnotation : AbstractAstraReducerAnnotation(
  shortName = "astra_cxx_reducer",
  description = "Apply C/C++ AST transformations as a reduction step.",
) {
  /** astra operates on the CDT (C/C++) AST, so it applies only to C and C++ inputs. */
  override fun isLanguageSupported(language: LanguageKind): Boolean =
    language == LanguageC || language == LanguageCpp

  override fun create(reducerContext: ReducerContext): ImmutableList<AbstractSparTreeReducer> =
    ImmutableList.of(AstraCxxReducer(reducerContext))
}
