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
package org.perses.alter

import com.google.common.collect.ImmutableList

/**
 * The language-agnostic contract for an agent-generated program transformation: it maps a source
 * program to a list of transformed variants. Each language module (e.g. //alter/cxx) provides a
 * concrete base that parses with the appropriate front end and implements this interface, while the
 * reduction engine ([org.perses.reduction.reducer.alter.AbstractAlterReducer])
 * depends only on this contract — so it never pulls in a language-specific parser.
 */
interface FileBasedProgramTransformation {
  fun transform(sourceCode: String): ImmutableList<String>
}
