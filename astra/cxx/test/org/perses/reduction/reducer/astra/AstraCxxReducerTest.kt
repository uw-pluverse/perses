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
package org.perses.reduction.reducer.astra

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import org.perses.program.EnumFormatControl
import org.perses.reduction.ReducerFunctionalTestUtility

@RunWith(JUnit4::class)
class AstraCxxReducerTest {
  private fun createUtility() =
    ReducerFunctionalTestUtility(
      reductionFolder = "astra/test/org/perses/astra/reduction/reducer/astra",
      testScript = "agentic_coded_transformation.sh",
      sourceFile = "agentic_coded_transformation.c",
      reducerAnnotation = AstraCxxReducerAnnotation,
      cmdCustomizer = { cmd ->
        // AstraCxxReducer is not registered in the core ReducerFactory (it lives
        // in //astra, which //src must not depend on). It is instead loaded reflectively by its
        // annotation's fully qualified class name.
        cmd.algorithmControlFlags.mainReductionAlgorithm =
          AstraCxxReducerAnnotation::class.java.name
        cmd.reductionControlFlags.codeFormat = EnumFormatControl.COMPACT_ORIG_FORMAT
        // Disable the external fixpoint loop: the reducer's own transformation loop is expected to
        // eliminate every typedef (including chained ones) within a single invocation.
        cmd.reductionControlFlags.fixpointForMainReducer = false
      },
    )

  private fun createAggregateUtility() =
    ReducerFunctionalTestUtility(
      reductionFolder = "astra/test/org/perses/astra/reduction/reducer/astra",
      testScript = "agentic_coded_transformation_aggregate.sh",
      sourceFile = "agentic_coded_transformation_aggregate.c",
      reducerAnnotation = AstraCxxReducerAnnotation,
      cmdCustomizer = { cmd ->
        cmd.algorithmControlFlags.mainReductionAlgorithm =
          AstraCxxReducerAnnotation::class.java.name
        cmd.reductionControlFlags.codeFormat = EnumFormatControl.COMPACT_ORIG_FORMAT
        cmd.reductionControlFlags.fixpointForMainReducer = false
      },
    )

  @Test
  fun testTypedefIsEliminated() {
    createUtility().use {
      it.runReducerAndAssert { actualResult ->
        assertThat(actualResult).doesNotContain("typedef")
        // `main` survives; its return type may be rewritten to `void` by return-void once the now
        // copy-propagated body no longer needs the return value, so assert on `main` rather than
        // `int main`.
        assertThat(actualResult).contains("main")
      }
    }
  }

  @Test
  fun testAggregateAccessIsScalarized() {
    createAggregateUtility().use {
      it.runReducerAndAssert { actualResult ->
        // aggregate-to-scalar is an enabling (size-increasing) transformation: the access `s.x` is
        // first replaced by a fresh scalar `s_0 = 1` (its default value happens to match, so the
        // property -- main returns 1 -- is preserved). copy-propagation then propagates that literal
        // into the `return`, after which the scalar is dropped, so the final program returns `1`
        // directly with the aggregate access gone entirely.
        assertThat(actualResult).doesNotContain("s.x")
        assertThat(actualResult).contains("return 1")
      }
    }
  }
}
