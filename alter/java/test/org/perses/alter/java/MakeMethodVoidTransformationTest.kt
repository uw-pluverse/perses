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
 * One coarse, resilient end-to-end check for [MakeMethodVoidTransformation]. Exact output (the
 * statement vs literal return forms, and the void/constructor skips) is pinned by the golden tests
 * under `golden/make_method_void*`.
 */
class MakeMethodVoidTransformationTest {
  private val transformation = MakeMethodVoidTransformation()

  @Test
  fun testValueReturningMethodBecomesVoid() {
    val source =
      """
      class D {
        D make() { return new D(); }
      }
      """.trimIndent()

    // Return type -> void and `return new D();` -> `new D();`.
    val variants = transformation.transform(source)
    assertThat(
      variants.any {
        it.contains(
          "void make()",
        ) &&
          it.contains("new D();") &&
          !it.contains("return")
      },
    ).isTrue()
  }

  @Test
  fun testVoidMethodAndConstructorYieldNoVariant() {
    val source =
      """
      class D {
        D() {}
        void m() { return; }
      }
      """.trimIndent()

    assertThat(transformation.transform(source)).isEmpty()
  }
}
