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

import org.eclipse.jdt.core.dom.IMethodBinding

/**
 * Shared override-family grouping for the JDT passes. An *override family* is a base method together
 * with every method that overrides it (directly or transitively) -- the connected components of the
 * "overrides" relation. Detection is semantic, via resolved [IMethodBinding.overrides], so it never
 * depends on an `@Override` annotation.
 *
 * [group] is agnostic to what each method entry carries (a bare [org.eclipse.jdt.core.dom.MethodDeclaration]
 * for the per-file [RemoveMethodParameterTransformation], or a file-tagged site for the cross-file
 * [RemoveOverrideAcrossFilesTransformation]); the caller supplies a [bindingOf] accessor for the
 * resolved binding. Methods that neither override nor are overridden within the input form
 * single-element families.
 */
internal object OverrideFamilies {
  /**
   * Partitions [methods] into override families. Two methods can be related only if they share a name
   * and parameter count, so the pairwise [IMethodBinding.overrides] checks are confined to those
   * buckets. Family iteration order follows first appearance in [methods].
   */
  fun <T> group(
    methods: List<T>,
    bindingOf: (T) -> IMethodBinding,
  ): Collection<List<T>> {
    val unionFind = UnionFind(methods.size)
    val buckets = HashMap<Pair<String, Int>, MutableList<Int>>()
    methods.forEachIndexed { index, method ->
      val binding = bindingOf(method)
      buckets.getOrPut(binding.name to binding.parameterTypes.size) { ArrayList() }.add(index)
    }
    for (indices in buckets.values) {
      for (i in indices.indices) {
        for (j in i + 1 until indices.size) {
          val a = bindingOf(methods[indices[i]])
          val b = bindingOf(methods[indices[j]])
          if (a.overrides(b) || b.overrides(a)) {
            unionFind.union(indices[i], indices[j])
          }
        }
      }
    }
    val families = LinkedHashMap<Int, MutableList<T>>()
    methods.forEachIndexed { index, method ->
      families.getOrPut(unionFind.find(index)) { ArrayList() }.add(method)
    }
    return families.values
  }

  /** A minimal disjoint-set over `[0, size)` with path compression and union by rank. */
  private class UnionFind(
    size: Int,
  ) {
    private val parent = IntArray(size) { it }
    private val rank = IntArray(size)

    fun find(x: Int): Int {
      var root = x
      while (parent[root] != root) {
        root = parent[root]
      }
      var current = x
      while (parent[current] != root) {
        val next = parent[current]
        parent[current] = root
        current = next
      }
      return root
    }

    fun union(
      a: Int,
      b: Int,
    ) {
      val rootA = find(a)
      val rootB = find(b)
      if (rootA == rootB) {
        return
      }
      when {
        rank[rootA] < rank[rootB] -> parent[rootA] = rootB
        rank[rootA] > rank[rootB] -> parent[rootB] = rootA
        else -> {
          parent[rootB] = rootA
          rank[rootA]++
        }
      }
    }
  }
}
