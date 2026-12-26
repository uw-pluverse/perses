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
package org.perses.reduction.reducer.pattern

import com.google.common.collect.ImmutableList
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import org.perses.TestUtility
import org.perses.grammar.c.LanguageC

@RunWith(JUnit4::class)
class FailedDeletionsCacheTest {
  private val tree =
    TestUtility.createSparTreeFromString(
      sourceCode = "int a; int b;",
      LanguageC,
    )
  private val tokens = tree.leafNodeSequence().toList()
  private val failedDeletionsCache = FailedDeletionsCache()

  @Test
  fun testOnlyTheSameTokensAreAFailedDeletion() {
    failedDeletionsCache.add(tokens.subList(0, 2))

    assertThat(tokens.subList(0, 2) in failedDeletionsCache).isTrue()
    assertThat(tokens.subList(0, 1) in failedDeletionsCache).isFalse()
    assertThat(tokens.subList(0, 3) in failedDeletionsCache).isFalse()
    assertThat(tokens.subList(3, 5) in failedDeletionsCache).isFalse()
  }

  @Test
  fun testANodeIsTheSameDeletionAsItsTokens() {
    failedDeletionsCache.add(ImmutableList.of(tree.realRoot))

    assertThat(tokens in failedDeletionsCache).isTrue()
  }
}
