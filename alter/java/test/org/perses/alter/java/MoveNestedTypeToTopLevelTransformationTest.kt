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
 * One coarse, resilient end-to-end check for [MoveNestedTypeToTopLevelTransformation]. Exact output is
 * pinned by the golden tests under `golden/move_nested_type_to_top_level*`.
 */
class MoveNestedTypeToTopLevelTransformationTest {
  private val transformation = MoveNestedTypeToTopLevelTransformation()

  @Test
  fun testMemberTypeIsHoistedOutOfItsEnclosingType() {
    val source =
      """
      class Outer {
        class Inner {
          void m() {}
        }
      }
      """.trimIndent()

    // Inner moves to file scope: the enclosing Outer no longer contains it, and a top-level Inner
    // appears after Outer's closing brace.
    val variant = transformation.transform(source).single()
    assertThat(variant.indexOf("class Inner")).isGreaterThan(variant.indexOf("class Outer {\n}"))
  }

  @Test
  fun testNoMemberTypeYieldsNoVariant() {
    val source =
      """
      class A {
        void m() {}
      }
      class B {}
      """.trimIndent()

    assertThat(transformation.transform(source)).isEmpty()
  }
}
