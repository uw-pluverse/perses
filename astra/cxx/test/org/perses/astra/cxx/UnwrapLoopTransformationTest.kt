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
 * Comprehensive behavior is covered by the golden tests under `golden/`. The first inline
 * case is kept as a convenient entry point for stepping through the transformation in a debugger; the
 * second covers the C++-only loop, which the goldens cannot because they parse their input as C.
 */
class UnwrapLoopTransformationTest {
  private val transformation = UnwrapLoopTransformation()

  @Test
  fun testBreakBecomesGotoAfterUnwrappedBody() {
    val source = "int main() { while (1) { break; } }"

    val variants = transformation.transform(source)
    assertThat(variants).contains("int main() { { goto end; } end:; }")
  }

  @Test
  fun testRangeBasedForIsUnwrapped() {
    val source = "int main() { int a[2]; for (int x : a) { continue; } }"

    val variants = UnwrapLoopTransformation(CdtDialect.CPP).transform(source)
    assertThat(variants).containsExactly("int main() { int a[2]; { goto end; } end:; }")
  }
}
