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
import org.perses.listminimizer.Candidate
import org.perses.listminimizer.ElementWrapper
import org.perses.listminimizer.ImmediatePropertyTestHandle
import org.perses.reduction.CandidateOutcome
import org.perses.reduction.NodeContainerForListMinimizer

@RunWith(JUnit4::class)
class FailedDeletionSkippingPropertyTesterTest {
  private val elements =
    TestUtility
      .createSparTreeFromString(sourceCode = "int a; int b;", LanguageC)
      .leafNodeSequence()
      .mapIndexed { index, node ->
        ElementWrapper(index, NodeContainerForListMinimizer.of(node), elementPayload = Unit)
      }.toList()
      .let { ImmutableList.copyOf(it) }
  private val candidate =
    Candidate.DeletionsFromOriginal(original = elements, deleted_ = elements.subList(0, 2))

  private var testCount = 0
  private val tester =
    FailedDeletionSkippingPropertyTester<Unit>(
      delegate = {
        ++testCount
        ImmediatePropertyTestHandle(CandidateOutcome.Uninteresting.NotTested("failed"))
      },
      failedDeletionsCache = FailedDeletionsCache(),
    )

  @Test
  fun testAFailedDeletionIsNotTestedAgain() {
    tester.testProperty(candidate).get()
    val outcome = tester.testProperty(candidate).get()

    assertThat(outcome).isInstanceOf(CandidateOutcome.Uninteresting::class.java)
    assertThat(testCount).isEqualTo(1)
  }

  @Test
  fun testACancelledDeletionIsTestedAgain() {
    tester.testProperty(candidate).requestToCancel()
    tester.testProperty(candidate).get()

    assertThat(testCount).isEqualTo(2)
  }
}
