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
package org.perses.astra

import com.google.common.collect.ImmutableList

/**
 * Represents a single, independent change to the original source code.
 */
interface Transformation {
  fun applyOn(sourceCode: String): String
}

/**
 * A single text replacement at a specific [offset] with a given [length].
 */
class SingleTextReplacement(
  val offset: Int,
  val length: Int,
  val replacement: String = "",
) : Transformation {
  override fun applyOn(sourceCode: String): String =
    StringBuilder(sourceCode).replace(offset, offset + length, replacement).toString()
}

/**
 * A transformation consisting of multiple [SingleTextReplacement]s applied simultaneously.
 * Replacements are applied in a single pass to ensure O(N + M) efficiency.
 */
class MultiTextReplacement(
  val replacements: ImmutableList<SingleTextReplacement>,
) : Transformation {
  private val sortedReplacements: ImmutableList<SingleTextReplacement>

  init {
    require(replacements.isNotEmpty()) { "Replacements cannot be empty" }

    // Verify that all replacements are disjoint
    val sorted = replacements.sortedBy { it.offset }
    for (i in 0 until sorted.size - 1) {
      val current = sorted[i]
      val next = sorted[i + 1]
      require(current.offset + current.length <= next.offset) {
        "Overlapping replacements detected: " +
          "Range [${current.offset}, ${current.offset + current.length}) overlaps with " +
          "Range [${next.offset}, ${next.offset + next.length})"
      }
    }
    this.sortedReplacements = ImmutableList.copyOf(sorted)
  }

  override fun applyOn(sourceCode: String): String {
    val builder = StringBuilder()
    var currentOffset = 0

    // Build the new string in a single pass by copying original segments and appending replacements
    for (replacement in sortedReplacements) {
      // Append the text between the last replacement and the current one
      builder.append(sourceCode, currentOffset, replacement.offset)
      // Append the replacement text
      builder.append(replacement.replacement)
      // Skip the original text that was replaced
      currentOffset = replacement.offset + replacement.length
    }

    // Append any remaining text after the last replacement
    if (currentOffset < sourceCode.length) {
      builder.append(sourceCode, currentOffset, sourceCode.length)
    }

    return builder.toString()
  }
}
