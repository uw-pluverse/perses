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
 * Comprehensive behavior of this transformation (the split points of a multi-operand comma, that
 * call arguments and declarator commas are left alone, the no-opportunity case) is covered by the
 * golden tests under `golden/`. This single inline case is kept as a convenient entry point for
 * stepping through the transformation in a debugger; it makes only a coarse assertion so it stays
 * resilient to future output changes.
 */
class SimplifyCommaExprTransformationTest {
  private val transformation = SimplifyCommaExprTransformation()

  @Test
  fun testCommaExpressionIsSplit() {
    val source =
      """
      int main() {
          int x = 0, y = 0;
          (x, y);
          return 0;
      }
      """.trimIndent()

    // `(x, y);` is split so the LHS `x` is hoisted out as its own statement before `(y);`.
    val variants = transformation.transform(source)
    assertThat(variants.any { it.contains("x; (y)") }).isTrue()
  }
}
