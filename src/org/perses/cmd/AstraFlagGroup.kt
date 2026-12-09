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
package org.perses.cmd

import com.beust.jcommander.Parameter
import org.perses.util.cmd.AbstractCommandLineFlagGroup

/**
 * Controls the astra reducers, which transform the program on the AST of its language (e.g.
 * inlining a function, or replacing a typedef with its underlying type) rather than deleting from
 * its parse tree.
 */
class AstraFlagGroup : AbstractCommandLineFlagGroup(groupName = "Astra Reducer Control") {
  @Parameter(
    names = ["--enable-astra"],
    description =
      "Enable the astra reducers (program transformations on the AST of the language, to " +
        "produce smaller reduction output at the cost of more property tests). It has no " +
        "effect on a language that has no astra reducers.",
    arity = 1,
    order = 0,
  )
  var enableAstra = false

  override fun validate() = Unit
}
