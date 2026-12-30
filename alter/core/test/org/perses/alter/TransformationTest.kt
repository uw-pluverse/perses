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
package org.perses.alter

import com.google.common.collect.ImmutableList
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

class TransformationTest {
  @Test
  fun testSingleTextReplacement() {
    assertThat(
      SingleTextReplacement(offset = 4, length = 1, replacement = "value").applyOn("int a = 10;"),
    ).isEqualTo("int value = 10;")
  }

  @Test
  fun testMultiTextReplacement() {
    assertThat(
      MultiTextReplacement(
        replacements =
          ImmutableList.of(
            SingleTextReplacement(offset = 4, length = 1, replacement = "varA"),
            SingleTextReplacement(offset = 16, length = 1, replacement = "varB"),
          ),
      ).applyOn("int a = 10; int b = 20;"),
    ).isEqualTo("int varA = 10; int varB = 20;")
  }

  @Test
  fun testMultiTextReplacementReverseOrder() {
    assertThat(
      MultiTextReplacement(
        replacements =
          ImmutableList.of(
            SingleTextReplacement(offset = 16, length = 1, replacement = "varB"),
            SingleTextReplacement(offset = 4, length = 1, replacement = "varA"),
          ),
      ).applyOn("int a = 10; int b = 20;"),
    ).isEqualTo("int varA = 10; int varB = 20;")
  }

  @Test
  fun testMultiTextReplacementOverlap() {
    assertThrows(IllegalArgumentException::class.java) {
      MultiTextReplacement(
        replacements =
          ImmutableList.of(
            SingleTextReplacement(offset = 0, length = 5, replacement = "first"),
            SingleTextReplacement(offset = 3, length = 5, replacement = "second"),
          ),
      )
    }
  }

  @Test
  fun testMultiTextReplacementEmpty() {
    assertThrows(IllegalArgumentException::class.java) {
      MultiTextReplacement(replacements = ImmutableList.of())
    }
  }
}
