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
 * One coarse, resilient end-to-end check for [RemoveMethodParameterTransformation] -- a convenient
 * place to step through the parse -> visit -> collect -> apply pipeline in a debugger. The exhaustive,
 * exact-output coverage (every parameter position, every call-site kind, comma handling) lives in the
 * golden tests under `golden/remove_method_parameter*`, so this assertion is deliberately coarse and
 * must not break on formatting changes.
 */
class RemoveMethodParameterTransformationTest {
  private val transformation = RemoveMethodParameterTransformation()

  @Test
  fun testParameterAndMatchingArgumentAreDroppedTogether() {
    val source =
      """
      class Example {
        void f(int a, int b) {}
        void g() { f(1, 2); }
      }
      """.trimIndent()

    // One variant per parameter of f. Dropping `a` must drop both the declared `int a` and the
    // matching argument `1` at the call site, leaving a coherent one-argument call.
    val variants = transformation.transform(source)
    assertThat(variants.any { it.contains("void f(int b)") && it.contains("f(2)") }).isTrue()
  }

  @Test
  fun testParameterIsDroppedFromAWholeOverrideFamilyTogether() {
    val source =
      """
      abstract class Base {
        abstract void m(int a, int b);
      }
      class Derived extends Base {
        void m(int a, int b) {}
      }
      """.trimIndent()

    // Dropping a parameter must edit the base declaration AND its override in the same variant,
    // otherwise the override relationship would break.
    val variants = transformation.transform(source)
    assertThat(
      variants.any { it.contains("abstract void m(int b)") && it.contains("void m(int b) {}") },
    ).isTrue()
  }

  @Test
  fun testNoParametersYieldsNoVariant() {
    val source =
      """
      class Example {
        void f() {}
      }
      """.trimIndent()

    assertThat(transformation.transform(source)).isEmpty()
  }
}
