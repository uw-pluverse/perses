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
package org.perses.alter.java

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * One coarse, resilient end-to-end check for [RemoveTypeParameterTransformation]. Exact, exhaustive
 * coverage (single vs multiple parameters, bracket vs comma removal, nested and raw uses) lives in the
 * golden tests under `golden/remove_type_parameter*`; this assertion stays deliberately coarse.
 */
class RemoveTypeParameterTransformationTest {
  private val transformation = RemoveTypeParameterTransformation()

  @Test
  fun testSoleTypeParameterAndItsArgumentAreDroppedTogether() {
    val source =
      """
      class Box<T> {}
      class Use { Box<int[]> b; }
      """.trimIndent()

    // Dropping T removes both the declaration's `<T>` and the use's `<int[]>`.
    val variants = transformation.transform(source)
    assertThat(variants.any { it.contains("class Box {") && it.contains("Box b;") }).isTrue()
  }

  @Test
  fun testNoTypeParameterYieldsNoVariant() {
    val source =
      """
      class Plain { int x; }
      """.trimIndent()

    assertThat(transformation.transform(source)).isEmpty()
  }
}
