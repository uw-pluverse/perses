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
 * One coarse, resilient end-to-end check for [DropReceiverQualifierTransformation]. Exact output is
 * pinned by the golden tests under `golden/drop_receiver_qualifier*`.
 */
class DropReceiverQualifierTransformationTest {
  private val transformation = DropReceiverQualifierTransformation()

  @Test
  fun testQualifiedCallLosesItsReceiver() {
    val source =
      """
      class D {
        D other;
        void m() { other.m(); }
      }
      """.trimIndent()

    // other.m() -> m()
    val variants = transformation.transform(source)
    assertThat(variants.any { it.contains("{ m(); }") && !it.contains("other.m()") }).isTrue()
  }

  @Test
  fun testUnqualifiedCallYieldsNoVariant() {
    val source =
      """
      class D {
        void m() { m(); }
      }
      """.trimIndent()

    assertThat(transformation.transform(source)).isEmpty()
  }
}
