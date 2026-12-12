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
import org.perses.grammar.java.LanguageJava
import org.perses.program.LanguageKind
import org.perses.reduction.AbstractSparTreeReducer
import org.perses.reduction.ReducerContext

/**
 * The reducer annotation for [AstraJavaReducer], the Java analogue of [AstraCxxReducerAnnotation].
 * The common structure (the size trend and pipeline registration contract) lives in
 * [AbstractAstraReducerAnnotation]; this only supplies the Java specifics — the short name,
 * description, language predicate, and reducer construction.
 */
object AstraJavaReducerAnnotation : AbstractAstraReducerAnnotation(
  shortName = "astra_java_reducer",
  description = "Apply Java AST transformations as a reduction step.",
) {
  /** astra-java operates on the JDT (Java) AST, so it applies only to Java inputs. */
  override fun isLanguageSupported(language: LanguageKind): Boolean = language == LanguageJava

  override fun create(reducerContext: ReducerContext): ImmutableList<AbstractSparTreeReducer> =
    ImmutableList.of(AstraJavaReducer(reducerContext))
}
