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
 * Controls the alter reducers, which transform the program on the AST of its language (e.g.
 * inlining a function, or replacing a typedef with its underlying type) rather than deleting from
 * its parse tree.
 */
class AlterFlagGroup : AbstractCommandLineFlagGroup(groupName = "Alter Reducer Control") {
  @Parameter(
    names = ["--enable-alter"],
    description =
      "Enable the alter reducers (program transformations on the AST of the language, to " +
        "produce smaller reduction output at the cost of more property tests). It has no " +
        "effect on a language that has no alter reducers.",
    arity = 1,
    order = 0,
  )
  var enableAlter = true

  @Parameter(
    names = ["--enable-identifier-replacer"],
    description =
      "Near the end of the pipeline, replace uses of a variable, function or field with another " +
        "one of the same kind, so that more declarations can be deleted. Available for C and " +
        "C++; other languages ignore it. It reduces some programs further but can double the " +
        "time on a program that is already small. Requires --enable-alter true.",
    arity = 1,
    order = 1,
  )
  var enableIdentifierReplacer = false

  @Parameter(
    names = ["--enable-finishing-stage"],
    description =
      "At the end of the pipeline, apply program transformations that save a last few tokens " +
        "but would hinder the reducers before it, such as moving a global variable into the " +
        "function that uses it. Available for C and C++; other languages ignore it. Requires " +
        "--enable-alter true.",
    arity = 1,
    order = 2,
  )
  var enableFinishingStage = false

  override fun validate() {
    require(!enableIdentifierReplacer || enableAlter) {
      "--enable-identifier-replacer true rejects --enable-alter false: the identifier replacer " +
        "is one of the alter reducers."
    }
    require(!enableFinishingStage || enableAlter) {
      "--enable-finishing-stage true rejects --enable-alter false: the finishing stage runs an " +
        "alter reducer."
    }
  }
}
