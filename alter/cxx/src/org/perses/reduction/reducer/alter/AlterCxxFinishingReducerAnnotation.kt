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

import com.google.common.collect.ImmutableList
import org.perses.alter.FileBasedProgramTransformation
import org.perses.alter.cxx.GlobalToLocalTransformation
import org.perses.reduction.AbstractSparTreeReducer
import org.perses.reduction.ReducerContext

object AlterCxxFinishingReducerAnnotation : AbstractAlterReducerAnnotation(
  shortName = "alter_cxx_finishing_reducer",
  description =
    "Apply the C/C++ AST transformations that save tokens only at the end of a reduction.",
) {
  override fun create(reducerContext: ReducerContext): ImmutableList<AbstractSparTreeReducer> =
    ImmutableList.of(AlterCxxFinishingReducer(reducerContext))
}

/**
 * Runs the transformations that hinder others when applied earlier. [GlobalToLocalTransformation]
 * joins an assignment into a declaration, but merging two variables can still need that assignment,
 * and only globals may be declared twice while they are merged. See
 * https://github.com/chengniansun/perses-private/issues/1065
 */
private class AlterCxxFinishingReducer(
  reducerContext: ReducerContext,
) : AbstractAlterReducer(AlterCxxFinishingReducerAnnotation, reducerContext) {
  override val transformations: ImmutableList<out FileBasedProgramTransformation> =
    ImmutableList.of(GlobalToLocalTransformation(cdtDialectOf(reducerContext)))
}
