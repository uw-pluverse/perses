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

import org.perses.astra.FileBasedProgramTransformation
import org.perses.grammar.AbstractParserFacade
import org.perses.grammar.onetoken.OneTokenParserFacade
import org.perses.reduction.AbstractNonDeletionBasedReducer
import org.perses.reduction.EditTestPayload
import org.perses.reduction.FixpointReductionState
import org.perses.reduction.ReducerAnnotation
import org.perses.reduction.ReducerContext

/** The base of reducers that apply [FileBasedProgramTransformation]s. */
abstract class AbstractTransformationBasedReducer(
  reducerAnnotation: ReducerAnnotation,
  reducerContext: ReducerContext,
) : AbstractNonDeletionBasedReducer(reducerAnnotation, reducerContext) {
  private val canonicalParserFacade = reducerContext.configuration.canonicalParserFacade
  private val listenerManager = reducerContext.listenerManager

  override fun getPreferredParserFacade(): AbstractParserFacade = OneTokenParserFacade()

  /**
   * Applies the smallest variant of [transformation] that passes the property test to the tree.
   * Returns null if there is none, or if all variants were tried before.
   */
  protected fun applyBestVariant(
    transformation: FileBasedProgramTransformation,
    sourceCode: String,
    fixpointReductionState: FixpointReductionState,
  ): EditTestPayload? {
    val tree = fixpointReductionState.inputRepresentation.tree
    val variants =
      try {
        transformation.transform(sourceCode)
      } catch (e: Exception) {
        listenerManager.onCriticalException(e)
        return null
      }
    listenerManager.onAdHocMessageEvent(
      fixpointReductionState.createAdHocMessageEvent {
        "${transformation::class.simpleName} produced ${variants.size} candidate variant(s)."
      },
    )
    if (variants.isEmpty()) return null

    val edits =
      variants
        .filter { canonicalParserFacade.isSourceCodeParsable(it) }
        .map { program ->
          val treeNode = createSparTreeNodeFromString(program)
          tree.createRootReplacementEdit(
            newRoot = treeNode,
            contextDescription =
              "Agentic coded transformation: ${transformation::class.simpleName}",
            // Bare transformation name for per-transformation statistics; the reducer name is added
            // by the statistics listener to form the "<reducer>.<transformation>" key.
            transformationName =
              (transformation::class.simpleName ?: "AstraTransformation")
                .removeSuffix("Transformation"),
          )
        }

    val bestCandidateEdit =
      ignoreCachedEditsThenFindBestWrtProperty(edits, fixpointReductionState) ?: return null
    tree.applyEdit(
      bestCandidateEdit.edit,
      canonicalTokenCount = computeCanonicalTokenCount(bestCandidateEdit.outputManager),
    )
    return bestCandidateEdit
  }
}
