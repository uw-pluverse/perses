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
package org.perses.astra.cxx

/**
 * The CDT front end a transformation parses with. C must not go through the C++ parser: constructs
 * that are valid only in C, such as an implicit-int function `f() {}` (which the tree reducer
 * produces routinely by deleting return types), become problem nodes there and are invisible to
 * every transformation.
 */
enum class CdtDialect {
  C,
  CPP,
}
