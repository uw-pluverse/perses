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

import com.google.common.collect.ImmutableList
import org.perses.reduction.AbstractSparTreeReducer
import org.perses.reduction.FixpointReductionState
import org.perses.reduction.ReducerAnnotation
import org.perses.reduction.ReducerContext
import org.perses.spartree.ContextDescription

/**
 * Deletes matching delimiter pairs -- `(` `)`, `{` `}`, `[` `]` -- while keeping what lies between
 * them, e.g. `for (;;) { s; }` becomes `for (;;) s;` and `((x))` becomes `(x)`.
 *
 * No other reducer reaches these edits. The syntax-guided reducers fail whenever the grammar cannot
 * express the result as a deletion or a replacement by a descendant (PNF C factors loop heads into a
 * Kleene list, so unbracing a loop body would merge two lists), and the token slicers only delete
 * contiguous windows, while a pair is two tokens apart. CReduce covers this with the curly-only,
 * parens-only and square-only modes of `pass_balanced`; here all three kinds form one list, since
 * pairs are disjoint and any subset of them is a valid edit, so one query can drop pairs of
 * different kinds together.
 *
 * Delimiters are matched on token text, which makes the reducer language-generic; a delimiter
 * inside a string or comment is part of a larger token and never matches. Candidates are not
 * filtered for syntactic validity; property testing decides.
 */
class DelimiterPairReducer(
  reducerContext: ReducerContext,
) : AbstractSparTreeReducer(META, reducerContext) {
  override fun internalReduce(fixpointReductionState: FixpointReductionState) {
    val tree = fixpointReductionState.inputRepresentation.tree
    val tokens = tree.remainingLexerRuleNodes
    val pairs =
      matchDelimiterPairs(tokens.map { it.token.lexemeText }).map { (open, close) ->
        ImmutableList.of(tokens[open], tokens[close])
      }
    runListMinimizerOverListsOfNodes(
      needToTestEmpty = true,
      tree = tree,
      input = ImmutableList.copyOf(pairs),
      fixpointReductionState = fixpointReductionState,
      actionsDescriptionPostfix = ContextDescription.of("DeletingDelimiterPairs"),
      specifiedMinimizerType = null,
    )
  }

  object META : ReducerAnnotation(
    shortName = NAME,
    description = "delete matching (), {} and [] pairs, keeping their contents",
    deterministic = true,
    reductionResultSizeTrend = ReductionResultSizeTrend.BEST_RESULT_SIZE_DECREASE,
  ) {
    override fun create(reducerContext: ReducerContext): ImmutableList<AbstractSparTreeReducer> =
      ImmutableList.of(DelimiterPairReducer(reducerContext))
  }

  companion object {
    const val NAME = "delimiter_pair"

    private val CLOSE_TO_OPEN = mapOf(")" to "(", "}" to "{", "]" to "[")

    /**
     * The index pairs `(open, close)` of matching delimiters in [tokenTexts], ordered by the opening
     * index so outer pairs come first. Each kind is matched on its own stack, so an unbalanced kind
     * does not stop the others from pairing; an unmatched closer is ignored.
     */
    fun matchDelimiterPairs(tokenTexts: List<String>): ImmutableList<Pair<Int, Int>> {
      val openStacks = CLOSE_TO_OPEN.values.associateWith { ArrayDeque<Int>() }
      val pairs = ArrayList<Pair<Int, Int>>()
      tokenTexts.forEachIndexed { index, text ->
        openStacks[text]?.addLast(index)
        CLOSE_TO_OPEN[text]?.let { open ->
          openStacks.getValue(open).removeLastOrNull()?.let { pairs.add(it to index) }
        }
      }
      pairs.sortBy { it.first }
      return ImmutableList.copyOf(pairs)
    }
  }
}
