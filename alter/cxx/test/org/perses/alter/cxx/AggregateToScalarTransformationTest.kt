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
 * Comprehensive structural behavior (array/struct/nested/pointer accesses, grouping, the
 * parameter-ignored case) is covered by the golden tests under `golden/`.
 *
 * The inline tests below are deliberately kept because they assert a *value-choice intent* that a
 * golden snapshot documents poorly: the synthesized scalar gets a deterministic, type-appropriate
 * default initializer. Each makes only a coarse assertion (the expected initializer literal is
 * present) so it stays resilient to naming/formatting changes. Structural cases (array/struct/nested/
 * pointer access, grouping) are intentionally *not* duplicated here -- they live in the goldens. One
 * of these tests also doubles as a debugger entry point.
 */
class AggregateToScalarTransformationTest {
  private val transformation = AggregateToScalarTransformation()

  @Test
  fun testIntegerMemberGetsIntegerDefault() {
    val source =
      """
      struct S { int x; };
      struct S s = {1};
      int main() {
          return s.x;
      }
      """.trimIndent()

    // Integer scalar gets a plain integer default (the sequence value).
    val variants = transformation.transform(source)
    assertThat(variants.any { it.contains("= 1;") }).isTrue()
  }

  @Test
  fun testFloatingMemberGetsFloatingDefault() {
    val source =
      """
      struct S { double d; };
      struct S s = {3.5};
      double f() {
          return s.d;
      }
      """.trimIndent()

    // Floating-point scalar gets a floating literal default, not a bare integer.
    val variants = transformation.transform(source)
    assertThat(variants.any { it.contains("= 1.0") }).isTrue()
  }

  @Test
  fun testPointerMemberGetsNullDefault() {
    val source =
      """
      struct S { int *q; };
      struct S s = {0};
      int *g() {
          return s.q;
      }
      """.trimIndent()

    // Pointer scalar gets the null constant `0` (a non-zero integer is not a valid pointer).
    val variants = transformation.transform(source)
    assertThat(variants.any { it.contains("= 0;") }).isTrue()
  }

  @Test
  fun testEnumMemberGetsEnumeratorDefault() {
    val source =
      """
      enum E { RED, GREEN, BLUE };
      struct S { enum E e; };
      struct S s = {RED};
      enum E f() {
          return s.e;
      }
      """.trimIndent()

    // Enum scalar is initialized with one of its enumerators, not a bare integer.
    val variants = transformation.transform(source)
    assertThat(variants.any { it.contains("= RED") }).isTrue()
  }
}
