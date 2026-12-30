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
 * One coarse, resilient end-to-end check for [RemoveImplementedInterfaceTransformation]. Exact output
 * and the skip cases (marker interfaces, classes with no `implements`) are pinned by the golden tests
 * under `golden/remove_implemented_interface*`.
 */
class RemoveImplementedInterfaceTransformationTest {
  private val transformation = RemoveImplementedInterfaceTransformation()

  @Test
  fun testInterfaceAndItsImplementingMethodAreRemovedTogether() {
    val source =
      """
      import java.util.Iterator;
      class C implements Iterable {
        public Iterator iterator() { return null; }
        void other() {}
      }
      """.trimIndent()

    // The variant drops `implements Iterable` and the iterator() method, but keeps the unrelated one.
    val variants = transformation.transform(source)
    assertThat(
      variants.any {
        !it.contains("implements") && !it.contains("iterator") && it.contains("void other()")
      },
    ).isTrue()
  }

  @Test
  fun testMarkerInterfaceYieldsNoVariant() {
    val source =
      """
      interface Marker {}
      class C implements Marker {
        void m() {}
      }
      """.trimIndent()

    // No method implements anything from Marker, so there is nothing to coordinate.
    assertThat(transformation.transform(source)).isEmpty()
  }
}
