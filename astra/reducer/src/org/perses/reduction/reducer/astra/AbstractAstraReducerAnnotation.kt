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

import org.perses.reduction.AbstractNonDeletionBasedReducer.NonDeletionBasedReducerAnnotation
import org.perses.reduction.ReducerAnnotation

/**
 * The shared base for a language's astra reducer annotation (e.g. AstraCxxReducerAnnotation,
 * AstraJavaReducerAnnotation). It fixes the parts common to every language and leaves `shortName`,
 * `description`, and reducer construction (`create`, inherited abstract from
 * [NonDeletionBasedReducerAnnotation]) to subclasses.
 *
 * Concrete subclasses are *top-level* objects on purpose so their fully-qualified name is free of the
 * `$` a nested object would add (which is awkward to pass through a Bazel genrule `cmd`; see the
 * reducer's integration golden test). [AstraRegistry] maps each language to its annotation, through
 * which `ReducerFactory` registers it and the default pipeline runs it, so they are normally selected
 * by short name or run by default rather than via the FQCN.
 */
abstract class AbstractAstraReducerAnnotation(
  shortName: String,
  description: String,
) : NonDeletionBasedReducerAnnotation(
    shortName = shortName,
    description = description,
    // astra has *enabling* passes that may grow the program (e.g. aggregate-to-scalar introduces a
    // fresh scalar declaration), exactly like CReduce, where such passes are accepted on
    // interestingness alone and rely on later cleanup passes to shrink. Declaring INCREASE routes the
    // reducer through the framework's change-bounded scheduling (ContinueOnChange) plus a cleanup
    // fixpoint, rather than the size-progress-only path used by purely shrinking reducers.
    reductionResultSizeTrend = ReducerAnnotation.ReductionResultSizeTrend.BEST_RESULT_SIZE_INCREASE,
  )
