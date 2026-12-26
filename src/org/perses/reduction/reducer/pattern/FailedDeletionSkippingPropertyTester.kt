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

import org.perses.listminimizer.Candidate
import org.perses.listminimizer.IPropertyTester
import org.perses.listminimizer.ImmediatePropertyTestHandle
import org.perses.listminimizer.PropertyTestHandle
import org.perses.reduction.CandidateOutcome
import org.perses.reduction.NodeContainerForListMinimizer

/** Tests a deletion with [delegate] unless it is one of [failedDeletionsCache]. */
internal class FailedDeletionSkippingPropertyTester<Payload>(
  private val delegate: IPropertyTester<NodeContainerForListMinimizer, Payload>,
  private val failedDeletionsCache: FailedDeletionsCache,
) : IPropertyTester<NodeContainerForListMinimizer, Payload> {
  override fun testProperty(
    configuration: Candidate<NodeContainerForListMinimizer>,
  ): PropertyTestHandle<NodeContainerForListMinimizer, Payload> {
    val deletedNodes =
      configuration.deletedElements.flatMap { it.nodes }.filterNot { it.isPermanentlyDeleted }
    if (deletedNodes in failedDeletionsCache) {
      return ImmediatePropertyTestHandle(CandidateOutcome.Uninteresting.NotTested("Skipped"))
    }
    val handle = delegate.testProperty(configuration)
    return object : PropertyTestHandle<NodeContainerForListMinimizer, Payload> {
      // The failure is recorded here rather than on submission, because a test started ahead of
      // time can be cancelled, and recording it earlier would rule out a deletion that never ran.
      override fun get(): CandidateOutcome<Payload> =
        handle.get().also {
          if (it is CandidateOutcome.Uninteresting) {
            failedDeletionsCache.add(deletedNodes)
          }
        }

      override fun requestToCancel() = handle.requestToCancel()
    }
  }
}
