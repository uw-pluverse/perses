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
 * Comprehensive behavior is covered by the golden tests under `golden/`. This single inline case is
 * kept as a convenient entry point for stepping through the transformation in a debugger; it makes
 * only a coarse assertion so it stays resilient to future output changes.
 */
class InlineTagDefinitionTransformationTest {
  private val transformation = InlineTagDefinitionTransformation()

  @Test
  fun testDefinitionMovesToTheLocalVariable() {
    val source = "struct A { int x; }; int main() { struct A a; return a.x; }"

    val variants = transformation.transform(source)
    assertThat(variants).hasSize(1)
    assertThat(variants.single().filterNot { it.isWhitespace() })
      .isEqualTo("intmain(){struct{intx;}a;returna.x;}")
  }

  @Test
  fun testKeywordIsAddedWhereCppOmitsIt() {
    val source = "struct A { int x; }; int main() { A a; return a.x; }"

    val variants = InlineTagDefinitionTransformation(CdtDialect.CPP).transform(source)
    assertThat(variants).hasSize(1)
    assertThat(variants.single().filterNot { it.isWhitespace() })
      .isEqualTo("intmain(){struct{intx;}a;returna.x;}")
  }
}
