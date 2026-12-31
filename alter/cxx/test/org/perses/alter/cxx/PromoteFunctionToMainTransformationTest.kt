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
 * Comprehensive behavior is covered by the golden tests under `golden/`. This single inline case is
 * kept as a convenient entry point for stepping through the transformation in a debugger; it makes
 * only a coarse assertion so it stays resilient to future output changes.
 */
class PromoteFunctionToMainTransformationTest {
  private val transformation = PromoteFunctionToMainTransformation()

  @Test
  fun testFunctionReplacesMain() {
    val source =
      """
      typedef long V __attribute__((__vector_size__(8)));
      V b() { return (V){b}; }
      main() {}
      """.trimIndent()

    val variants = transformation.transform(source)
    assertThat(variants.any { it.contains("V main() { return (V){main}; }") }).isTrue()
  }

  @Test
  fun testPromotedFunctionReturnsInt() {
    val variants = transformation.transform("void f() {}\nint main() {}")
    assertThat(variants.any { it.contains("int main() {}") && !it.contains("f") }).isTrue()
  }

  @Test
  fun testReturnWithoutValueReturnsZero() {
    val variants = transformation.transform("void f() { g(); return; } int main() { f(); }")
    assertThat(variants.map { it.trim() }).contains("int main() { g(); return 0; }")
  }

  @Test
  fun testStatementsOfMainAreKept() {
    val variants = transformation.transform("void f() { g(); } int main() { h(); f(); return 0; }")
    assertThat(variants.map { it.trim() }).contains("int main() { h();  g();  return 0; }")
  }
}
