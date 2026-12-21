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
package org.perses.reduction.reducer.token

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.perses.reduction.reducer.token.DelimiterPairReducer.Companion.matchDelimiterPairs

class DelimiterPairReducerTest {
  @Test
  fun testNestedPairsAreOrderedOuterFirst() {
    assertThat(matchDelimiterPairs("{ ( ( x ) ) }".split(" ")))
      .containsExactly(0 to 6, 1 to 5, 2 to 4)
      .inOrder()
  }

  @Test
  fun testKindsAreMatchedIndependently() {
    // `( [ ) ]` interleaves two kinds; each still pairs with its own closer.
    assertThat(matchDelimiterPairs("( [ ) ]".split(" ")))
      .containsExactly(0 to 2, 1 to 3)
      .inOrder()
  }

  @Test
  fun testUnbalancedDelimitersAreSkipped() {
    assertThat(matchDelimiterPairs(") { ( x ) ]".split(" "))).containsExactly(2 to 4)
  }

  @Test
  fun testOnlyWholeTokensMatch() {
    assertThat(matchDelimiterPairs(listOf("\"(\"", "x", "\")\"", "<", ">"))).isEmpty()
  }
}
