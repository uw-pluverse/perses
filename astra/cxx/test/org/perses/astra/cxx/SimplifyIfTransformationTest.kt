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

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * Comprehensive behavior (else handling, nesting, no-opportunity) is covered by the golden tests
 * under `golden/`. The first inline case is a convenient debugger entry point with a coarse
 * assertion; the second covers the C++-only loop, which the goldens parse as C and so cannot.
 */
class SimplifyIfTransformationTest {
  private val transformation = SimplifyIfTransformation()

  @Test
  fun testIfIsSimplified() {
    val source =
      """
      int main() {
          int a = 1, b = 2;
          if (a) b = 3;
          return b;
      }
      """.trimIndent()

    // The condition `a` is hoisted out and the `if (a)` head removed.
    val variants = transformation.transform(source)
    assertThat(variants.any { it.contains("a; b = 3") }).isTrue()
  }

  @Test
  fun testConditionStaysInsideRangeBasedFor() {
    val source = "int main() { int a[2]; for (int x : a) if (x) x = 3; }"

    val variants = SimplifyIfTransformation(CdtDialect.CPP).transform(source)
    assertThat(variants).contains("int main() { int a[2]; for (int x : a) { x; x = 3; } }")
  }
}
