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

import com.google.common.collect.ImmutableList
import org.eclipse.jdt.core.dom.ASTNode
import org.eclipse.jdt.core.dom.Assignment
import org.eclipse.jdt.core.dom.ClassInstanceCreation
import org.eclipse.jdt.core.dom.Expression
import org.eclipse.jdt.core.dom.MethodInvocation
import org.eclipse.jdt.core.dom.ParameterizedType
import org.eclipse.jdt.core.dom.PostfixExpression
import org.eclipse.jdt.core.dom.PrefixExpression
import org.eclipse.jdt.core.dom.SuperMethodInvocation
import org.perses.alter.MultiTextReplacement
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * A [Transformation] whose concrete text ranges are resolved against the source *at apply time*. Some
 * JDT edits must delete a token that has no dedicated AST node -- a `<`/`>` angle bracket, or an
 * `implements`/`extends` keyword -- whose offset is only knowable by looking at the source. Such an
 * edit captures the surrounding node offsets at collection time and finishes the computation in
 * [applyOn], where the source is available, keeping the transformation stateless (no source is stashed
 * on the instance).
 *
 * The supplied [replacementsFor] returns the full set of (disjoint) replacements that make up one
 * variant; they are applied together exactly like a [MultiTextReplacement].
 */
internal class SourceComputedEdit(
  private val replacementsFor: (String) -> List<SingleTextReplacement>,
) : Transformation {
  override fun applyOn(sourceCode: String): String =
    JdtEdits.multiReplacementOrNull(replacementsFor(sourceCode))?.applyOn(sourceCode) ?: sourceCode
}

/** Shared geometry helpers for JDT text edits: node deletion, list elements, and token scanning. */
internal object JdtEdits {
  /** Deletes [node] verbatim, or `null` if it has no valid source position. */
  fun deleteNode(node: ASTNode): SingleTextReplacement? {
    if (node.startPosition < 0) {
      return null
    }
    return SingleTextReplacement(offset = node.startPosition, length = node.length)
  }

  /**
   * Combines [replacements] into one applied edit: `null` for none (no-op variant), the single
   * replacement for one, otherwise a [MultiTextReplacement] applying them together. Callers use the
   * `null` to drop a variant that would change nothing.
   */
  fun multiReplacementOrNull(replacements: List<SingleTextReplacement>): Transformation? =
    when (replacements.size) {
      0 -> null
      1 -> replacements.single()
      else -> MultiTextReplacement(ImmutableList.copyOf(replacements))
    }

  /**
   * Drops overlapping [replacements], keeping the earliest-starting one of each overlapping run. AST
   * ranges are either disjoint or nested (e.g. an argument expression that itself contains a nested
   * call), so keeping the outer/earlier range and discarding the ones it already subsumes yields a
   * disjoint set safe for [MultiTextReplacement].
   */
  fun toDisjoint(replacements: List<SingleTextReplacement>): List<SingleTextReplacement> {
    val sorted = replacements.sortedWith(compareBy({ it.offset }, { -it.length }))
    val kept = ArrayList<SingleTextReplacement>(sorted.size)
    var coveredEnd = Int.MIN_VALUE
    for (replacement in sorted) {
      if (replacement.offset >= coveredEnd) {
        kept.add(replacement)
        coveredEnd = replacement.offset + replacement.length
      }
    }
    return kept
  }

  /**
   * The source range that removes element [index] of a comma-separated [elements] list along with one
   * adjacent separating comma, so the surviving list stays well-formed. With a trailing sibling the
   * comma *after* the element is eaten; otherwise the comma *before* it is. Removing the sole element
   * deletes just that element (the caller is responsible for any enclosing brackets/keyword). Returns
   * `null` if any involved node lacks a valid source position.
   */
  fun commaSeparatedElementDeletion(
    elements: List<*>,
    index: Int,
  ): SingleTextReplacement? {
    val current = elements[index] as ASTNode
    if (current.startPosition < 0) {
      return null
    }
    return when {
      elements.size == 1 -> deleteNode(current)
      index < elements.size - 1 -> {
        val next = elements[index + 1] as ASTNode
        if (next.startPosition < 0) return null
        SingleTextReplacement(
          offset = current.startPosition,
          length =
            next.startPosition - current.startPosition,
        )
      }
      else -> {
        val previous = elements[index - 1] as ASTNode
        if (previous.startPosition < 0) return null
        val previousEnd = previous.startPosition + previous.length
        SingleTextReplacement(
          offset = previousEnd,
          length =
            current.startPosition + current.length - previousEnd,
        )
      }
    }
  }

  /**
   * True if [expression] can stand alone as an expression statement (`expr;`) -- a method/constructor
   * call, an assignment, or an increment/decrement. Literals, names and arithmetic cannot, so dropping
   * the declaration/`return` around them would leave an invalid statement.
   */
  fun isStatementExpression(expression: Expression): Boolean =
    when (expression) {
      is MethodInvocation, is SuperMethodInvocation, is ClassInstanceCreation, is Assignment,
      is PostfixExpression, is PrefixExpression,
      -> true
      else -> false
    }

  /**
   * Deletion for type parameter [index] of a declaration's `<...>` list (the same geometry whether the
   * declaration is a class/interface or a generic use). With more than one parameter this is the
   * element plus one comma; with exactly one it is the entire `<...>` clause, located by scanning
   * [source] for the surrounding brackets since they have no AST node. Returns `null` if the element
   * lacks a valid source position or the brackets cannot be found.
   */
  fun angleClauseElementDeletion(
    source: String,
    typeParameters: List<*>,
    index: Int,
  ): SingleTextReplacement? {
    if (typeParameters.size > 1) {
      return commaSeparatedElementDeletion(typeParameters, index)
    }
    val only = typeParameters[index] as ASTNode
    if (only.startPosition < 0) {
      return null
    }
    val open = lastIndexOf(source, only.startPosition, '<')
    val close = indexOf(source, only.startPosition + only.length, '>')
    if (open < 0 || close < 0) {
      return null
    }
    return SingleTextReplacement(offset = open, length = close + 1 - open)
  }

  /**
   * Deletion for type argument [index] of a [ParameterizedType] use. With more than one argument this
   * is the element plus one comma; with exactly one it is the entire `<...>` clause, which spans from
   * the end of the raw type name to the end of the parameterized-type node. Returns `null` if a
   * required source position is missing.
   */
  fun angleArgumentDeletion(
    use: ParameterizedType,
    arguments: List<*>,
    index: Int,
  ): SingleTextReplacement? {
    if (arguments.size > 1) {
      return commaSeparatedElementDeletion(arguments, index)
    }
    val rawTypeEnd = use.type.startPosition + use.type.length
    val useEnd = use.startPosition + use.length
    if (use.type.startPosition < 0 || rawTypeEnd >= useEnd) {
      return null
    }
    return SingleTextReplacement(offset = rawTypeEnd, length = useEnd - rawTypeEnd)
  }

  /** True if [use] has an enclosing [ParameterizedType] that instantiates the same generic [key]. */
  fun isParameterizedTypeNestedUnder(
    use: ParameterizedType,
    key: String,
  ): Boolean {
    var parent = use.parent
    while (parent != null) {
      if (parent is ParameterizedType && parent.resolveBinding()?.typeDeclaration?.key == key) {
        return true
      }
      parent = parent.parent
    }
    return false
  }

  /** First index `>= from` in [source] holding [ch], or -1. */
  fun indexOf(
    source: String,
    from: Int,
    ch: Char,
  ): Int {
    var i = from
    while (i < source.length) {
      if (source[i] == ch) return i
      i++
    }
    return -1
  }

  /** Last index `< before` in [source] holding [ch], or -1. */
  fun lastIndexOf(
    source: String,
    before: Int,
    ch: Char,
  ): Int {
    var i = (before - 1).coerceAtMost(source.length - 1)
    while (i >= 0) {
      if (source[i] == ch) return i
      i--
    }
    return -1
  }
}
