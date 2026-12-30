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
 * One coarse, resilient end-to-end check for [MethodToFieldTransformation]. The exact variant list is
 * pinned by the golden tests under `golden/method_to_field*`.
 */
class MethodToFieldTransformationTest {
  private val transformation = MethodToFieldTransformation()

  @Test
  fun testReturnBodyMethodBecomesField() {
    val source =
      """
      class D {
        Object make() {
          return null;
        }
      }
      """.trimIndent()

    val variants = transformation.transform(source)
    assertThat(
      variants.any { it.contains("Object make = null;") && !it.contains("make()") },
    ).isTrue()
  }

  @Test
  fun testVoidAndParameterizedMethodsYieldNoVariant() {
    val source =
      """
      class D {
        void a() {
          return;
        }

        int b(int p) {
          return p;
        }
      }
      """.trimIndent()

    // `a` is void and has no return value; `b` takes a parameter -- neither converts to a field.
    assertThat(transformation.transform(source)).isEmpty()
  }
}
