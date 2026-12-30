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
package org.perses.alter.cxx

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * Comprehensive behavior (definition + uses bundled, multiple unions, no-opportunity) is covered by
 * the golden tests under `golden/`. This inline case is a convenient debugger entry point with a
 * coarse assertion.
 */
class UnionToStructTransformationTest {
  private val transformation = UnionToStructTransformation()

  @Test
  fun testUnionBecomesStruct() {
    val source =
      """
      union U { int a; int *b; };
      union U g;
      int main() { return 0; }
      """.trimIndent()

    // Some variant rewrites the union to a struct with no `union` keyword left.
    val variants = transformation.transform(source)
    assertThat(variants.any { it.contains("struct U") && !it.contains("union") }).isTrue()
  }
}
