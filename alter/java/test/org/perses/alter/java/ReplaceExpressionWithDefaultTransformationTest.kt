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
 * One coarse, resilient end-to-end check for [ReplaceExpressionWithDefaultTransformation]. Exact
 * output (each targeted expression and its type's default) is pinned by the golden tests under
 * `golden/replace_expression_with_default*`.
 */
class ReplaceExpressionWithDefaultTransformationTest {
  private val transformation = ReplaceExpressionWithDefaultTransformation()

  @Test
  fun testReferenceBecomesNullAndNumericBecomesZero() {
    val source =
      """
      class D {
        int n;
        Object o;
        int getN() { return n; }
        Object getO() { return o; }
      }
      """.trimIndent()

    val variants = transformation.transform(source)
    assertThat(variants.any { it.contains("return 0;") }).isTrue()
    assertThat(variants.any { it.contains("return null;") }).isTrue()
  }

  @Test
  fun testNoReplaceableExpressionYieldsNoVariant() {
    val source =
      """
      class D {
        int n = 0;
      }
      """.trimIndent()

    assertThat(transformation.transform(source)).isEmpty()
  }
}
