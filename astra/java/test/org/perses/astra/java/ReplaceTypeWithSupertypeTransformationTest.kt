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
 * One coarse, resilient end-to-end check for [ReplaceTypeWithSupertypeTransformation]. Exact output --
 * the full supertype ladder at each site -- is pinned by the golden tests under
 * `golden/replace_type_with_supertype*`.
 */
class ReplaceTypeWithSupertypeTransformationTest {
  private val transformation = ReplaceTypeWithSupertypeTransformation()

  @Test
  fun testTypeIsWidenedToBothAnIntermediateSupertypeAndObject() {
    val source =
      """
      interface A {}
      interface B extends A {}
      class D {
        B make() { return new B() {}; }
      }
      """.trimIndent()

    // The return type B is offered the intermediate supertype A and the root Object; the anonymous
    // base likewise widens to Object.
    val variants = transformation.transform(source)
    assertThat(variants.any { it.contains("A make()") }).isTrue()
    assertThat(variants.any { it.contains("Object make()") }).isTrue()
    assertThat(variants.any { it.contains("new Object() {") }).isTrue()
  }

  @Test
  fun testPrimitiveAndObjectTypesYieldNoVariant() {
    val source =
      """
      class D {
        int x;
        Object y;
      }
      """.trimIndent()

    assertThat(transformation.transform(source)).isEmpty()
  }
}
