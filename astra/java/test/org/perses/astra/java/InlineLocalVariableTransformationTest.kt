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
package org.perses.astra.java

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * One coarse, resilient end-to-end check for [InlineLocalVariableTransformation]. The exact variant
 * list (raw and cast forms for every inlinable local) is pinned by the golden tests under
 * `golden/inline_local_variable*`.
 */
class InlineLocalVariableTransformationTest {
  private val transformation = InlineLocalVariableTransformation()

  @Test
  fun testInlinesLocalWithRawAndCastVariants() {
    val source =
      """
      class D {
        Object use() {
          Class c = null;
          return c.getEnumConstants()[0];
        }
      }
      """.trimIndent()

    val variants = transformation.transform(source)
    // Raw inline: the declaration is gone and the read becomes the bare initializer.
    assertThat(
      variants.any { !it.contains("Class c = null") && it.contains("null.getEnumConstants()") },
    ).isTrue()
    // Cast inline: the read becomes `((Class) null)`.
    assertThat(variants.any { it.contains("((Class) null).getEnumConstants()") }).isTrue()
  }

  @Test
  fun testReassignedLocalYieldsNoVariant() {
    val source =
      """
      class D {
        void use() {
          int x = 1;
          x = 2;
          System.out.println(x);
        }
      }
      """.trimIndent()

    // A reassigned local cannot be soundly inlined.
    assertThat(transformation.transform(source)).isEmpty()
  }
}
