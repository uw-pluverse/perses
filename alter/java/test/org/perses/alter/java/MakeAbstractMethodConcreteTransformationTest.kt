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
 * One coarse, resilient end-to-end check for [MakeAbstractMethodConcreteTransformation]. Exact output
 * and the skip cases (constructors, interface methods, already-concrete methods) are pinned by the
 * golden tests under `golden/make_abstract_method_concrete*`.
 */
class MakeAbstractMethodConcreteTransformationTest {
  private val transformation = MakeAbstractMethodConcreteTransformation()

  @Test
  fun testAbstractMethodGainsEmptyBodyAndLosesKeyword() {
    val source =
      """
      abstract class A {
        abstract int f(int x);
      }
      """.trimIndent()

    // The `abstract` keyword is gone and the `;` became an empty body.
    val variants = transformation.transform(source)
    assertThat(
      variants.any { it.contains("int f(int x) {}") && !it.contains("abstract int f") },
    ).isTrue()
  }

  @Test
  fun testConcreteAndInterfaceMethodsYieldNoVariant() {
    val source =
      """
      class C { void f() {} }
      interface I { void g(); }
      """.trimIndent()

    assertThat(transformation.transform(source)).isEmpty()
  }
}
