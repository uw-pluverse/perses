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

import com.google.common.hash.HashCode
import com.google.common.hash.Hashing
import org.perses.spartree.AbstractSparTreeNode
import org.perses.util.CollectionUtil

/**
 * The deletions that failed during one pass of a reducer. The edit cache of the tree forgets its
 * failures whenever the program changes, because the same deletion then makes a different program.
 * A reducer that visits the same tokens at many tree levels would therefore retest almost all of
 * them after each success. Consulting this class instead trades the few that would now succeed for
 * those tests.
 *
 * Deletions are compared by the tokens they remove, so a node and its only child are the same
 * deletion. Only a fingerprint is stored, for the reason given in
 * [org.perses.spartree.NodeActionSetCache].
 */
internal class FailedDeletionsCache {
  private val fingerprints = CollectionUtil.createConcurrentSet<HashCode>()

  operator fun contains(nodes: List<AbstractSparTreeNode>): Boolean =
    computeFingerprint(nodes) in fingerprints

  fun add(nodes: List<AbstractSparTreeNode>) {
    fingerprints.add(computeFingerprint(nodes))
  }

  private fun computeFingerprint(nodes: List<AbstractSparTreeNode>): HashCode {
    val hasher = Hashing.murmur3_128().newHasher()
    nodes.forEach { node -> node.leafNodeSequence().forEach { hasher.putInt(it.nodeId) } }
    return hasher.hash()
  }
}
