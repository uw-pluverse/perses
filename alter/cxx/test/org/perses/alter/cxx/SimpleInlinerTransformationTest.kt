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
class SimpleInlinerTransformationTest {
  private val transformation = SimpleInlinerTransformation()

  @Test
  fun testCallIsInlinedWithReturnRewritten() {
    val source =
      """
      int sq(int a) { return a * a; }
      int sink;
      void use(void) { sink = sq(sink); }
      """.trimIndent()

    // `sq(sink)` is inlined: a temporary holds the result, the parameter is declared, and `return`
    // becomes an assignment to the temporary.
    val variants = transformation.transform(source)
    assertThat(
      variants.any {
        it.contains("int a = (sink);") &&
          it.contains("__inl_tmp_") &&
          it.contains("= a * a;")
      },
    ).isTrue()
  }

  @Test
  fun testCallWithConstantArgumentIsInlined() {
    val constants =
      listOf(
        "-5",
        "!10",
        "~100",
        "-1.5",
        "(1 + 2) * 3",
        "sizeof(int) * 2",
        "sizeof x + 1",
        "A | 4",
        "A ? 1 : 2",
      )
    for (constant in constants) {
      val source =
        """
        enum { A };
        int x;
        int sq(int a) { return a * a; }
        int main() { return sq($constant); }
        """.trimIndent()
      assertThat(transformation.transform(source).single()).contains("int a = ($constant);")
    }
  }

  @Test
  fun testCallWithComputedArgumentIsNotInlined() {
    for (argument in listOf("-x", "x + 1", "x++", "1 ? x : 2")) {
      val source =
        """
        int x;
        int sq(int a) { return a * a; }
        int main() { return sq($argument); }
        """.trimIndent()
      assertThat(transformation.transform(source)).isEmpty()
    }
  }
}
