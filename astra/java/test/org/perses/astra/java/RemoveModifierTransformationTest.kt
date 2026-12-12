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
 * A minimal end-to-end check that the JDT parse -> visit -> collect -> apply pipeline works. The
 * exhaustive variant enumeration is covered by the golden tests under `golden/`; this inline case is
 * a convenient entry point for stepping through the transformation in a debugger and makes only a
 * coarse assertion so it stays resilient to future output changes.
 */
class RemoveModifierTransformationTest {
  private val transformation = RemoveModifierTransformation()

  @Test
  fun testEachModifierYieldsAVariantThatDropsIt() {
    val source =
      """
      public final class Example {
        private static int field = 0;
      }
      """.trimIndent()

    // Modifiers present: public, final, private, static -> one variant each.
    val variants = transformation.transform(source)
    assertThat(variants).hasSize(4)
    assertThat(variants.any { !it.contains("public") }).isTrue()
    assertThat(variants.any { !it.contains("final") }).isTrue()
    assertThat(variants.any { !it.contains("private") }).isTrue()
    assertThat(variants.any { !it.contains("static") }).isTrue()
  }

  @Test
  fun testNoModifierYieldsNoVariant() {
    val source =
      """
      class Example {
        int field;
      }
      """.trimIndent()

    assertThat(transformation.transform(source)).isEmpty()
  }
}
