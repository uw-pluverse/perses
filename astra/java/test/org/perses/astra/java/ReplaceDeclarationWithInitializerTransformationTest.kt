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
 * One coarse, resilient end-to-end check for [ReplaceDeclarationWithInitializerTransformation]. Exact
 * output (the field and local forms, and the literal-initializer skip) is pinned by the golden tests
 * under `golden/replace_declaration_with_initializer*`.
 */
class ReplaceDeclarationWithInitializerTransformationTest {
  private val transformation = ReplaceDeclarationWithInitializerTransformation()

  @Test
  fun testFieldBecomesInstanceInitializerAndLocalBecomesStatement() {
    val source =
      """
      class D {
        Object f = make();
        static Object make() { return null; }
        void use() { Object x = make(); }
      }
      """.trimIndent()

    val variants = transformation.transform(source)
    // Field: `Object f = make();` -> `{ make(); }`
    assertThat(variants.any { it.contains("{ make(); }") }).isTrue()
    // Local: `Object x = make();` -> `make();` (the field declaration is left untouched in this variant).
    assertThat(
      variants.any { !it.contains("Object x = make()") && it.contains("Object f = make()") },
    ).isTrue()
  }

  @Test
  fun testLiteralInitializerYieldsNoVariant() {
    val source =
      """
      class D {
        int f = 0;
        void use() { int x = 1; }
      }
      """.trimIndent()

    // A literal is not a valid expression statement, so there is nothing to keep.
    assertThat(transformation.transform(source)).isEmpty()
  }
}
