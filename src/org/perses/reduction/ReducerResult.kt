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
package org.perses.reduction

import org.perses.program.ProgramSize
import org.perses.program.TokenizedProgram

sealed interface ReducerResult {
  data class Reduced(
    /**
     * The program with the fewest tokens seen while the reducer ran, including the one it started from,
     * and the last of those if there are several. The program it ended with can be larger, and is the
     * one the next reducer continues with.
     */
    val smallestProgram: ProgramSize<TokenizedProgram>,
    val exception: Exception?,
  ) : ReducerResult

  object Skipped : ReducerResult
}
