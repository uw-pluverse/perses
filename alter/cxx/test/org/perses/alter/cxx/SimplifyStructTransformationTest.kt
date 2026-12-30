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
 * Comprehensive behavior is covered by the golden tests under `golden/`. This inline case is a
 * convenient debugger entry point with a coarse assertion.
 */
class SimplifyStructTransformationTest {
  private val transformation = SimplifyStructTransformation()

  @Test
  fun testSingleFieldStructReplacedByInner() {
    val source =
      """
      struct S1 { int f1; };
      struct S2 { struct S1 f; };
      struct S2 v;
      int main() { return v.f.f1; }
      """.trimIndent()

    // S2 is replaced by S1 and the single-field access is elided.
    val variants = transformation.transform(source)
    assertThat(variants.any { it.contains("struct S1 v;") && it.contains("v.f1") }).isTrue()
  }

  @Test
  fun testSingleScalarFieldStructReplacedByScalar() {
    val variants = transformation.transform("struct S { int f; } v;\nint main() { return v.f; }")
    assertThat(variants.any { it.contains("int v;") && it.contains("return v;") }).isTrue()
  }
}
