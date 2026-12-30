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
package org.perses.reduction.reducer.alter

import org.perses.alter.FileBasedProgramTransformation
import org.perses.reduction.FixpointReductionState
import org.perses.reduction.ReducerAnnotation
import org.perses.reduction.ReducerContext

/**
 * Applies at most one variant of [transformation] per run. It is for a transformation that pays off
 * only after a cleanup: the execution plan alternates the two.
 */
class SingleEditAlterReducer(
  reducerAnnotation: ReducerAnnotation,
  reducerContext: ReducerContext,
  private val transformation: FileBasedProgramTransformation,
) : AbstractTransformationBasedReducer(reducerAnnotation, reducerContext) {
  override fun internalReduce(fixpointReductionState: FixpointReductionState) {
    val program = fixpointReductionState.inputRepresentation.tree.programSnapshot
    val sourceCode =
      fileUnderReductionContent(reducerContext.createOutputManager(program.payload)).text
    applyBestVariant(transformation, sourceCode, fixpointReductionState)
  }
}
