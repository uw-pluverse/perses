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

import com.google.common.collect.ImmutableList
import org.perses.astra.FileBasedProgramTransformation
import org.perses.grammar.AbstractParserFacade
import org.perses.grammar.onetoken.OneTokenParserFacade
import org.perses.reduction.AbstractNonDeletionBasedReducer
import org.perses.reduction.FixpointReductionState
import org.perses.reduction.ReducerAnnotation
import org.perses.reduction.ReducerContext

/**
 * The language-agnostic engine that wraps deterministic, AST-driven source transformations
 * (translated from CReduce's clang_delta passes) into the reduction framework. Instead of asking an
 * LLM for candidate programs, it parses the current program with [OneTokenParserFacade] and feeds
 * the source code to the ordered list of [FileBasedProgramTransformation]s returned by
 * [transformations]; each transformation yields a list of transformed program variants.
 *
 * Each variant is turned into a candidate edit; the framework then verifies which variants still
 * pass the property test and applies the best one to the tree.
 *
 * The transformations are run in CReduce's MAIN-phase order: each transformation is applied to its
 * own local fixpoint, and the whole ordered sweep is repeated to a global fixpoint so transformations
 * that re-enable one another are all driven to completion within a single reducer invocation.
 *
 * This class depends only on the agnostic [FileBasedProgramTransformation] contract, so a concrete
 * subclass per language supplies its own ordered [transformations] list without this engine ever
 * pulling in a language-specific parser.
 */
abstract class AbstractAstraReducer(
  reducerAnnotation: ReducerAnnotation,
  reducerContext: ReducerContext,
) : AbstractNonDeletionBasedReducer(reducerAnnotation, reducerContext) {
  /** The ordered list of transformations to apply (typically by CReduce MAIN-phase priority). */
  protected abstract val transformations: ImmutableList<out FileBasedProgramTransformation>

  private val canonicalParserFacade = reducerContext.configuration.canonicalParserFacade
  private val listenerManager = reducerContext.listenerManager

  override fun getPreferredParserFacade(): AbstractParserFacade = OneTokenParserFacade()

  override fun internalReduce(fixpointReductionState: FixpointReductionState) {
    val tree = fixpointReductionState.inputRepresentation.tree

    val nodeReductionStartEvent =
      fixpointReductionState.fixpointIterationStartEvent.createNodeReductionStartEvent(
        System.currentTimeMillis(),
        perFileSizeMetrics = fixpointReductionState.inputRepresentation.computePerFileSizeMetrics(),
        program = tree.programSnapshot,
        node = tree.realRoot,
        outputCreator = createOutputCreator(),
      )
    listenerManager.onNodeReductionStart(nodeReductionStartEvent)

    // Mirror CReduce's MAIN phase: run the ordered transformations, each to its own local fixpoint,
    // and repeat the whole sweep until a full sweep makes no further progress (the global fixpoint).
    // This lets a single reducer invocation drive transformations that re-enable one another (e.g.
    // eliminating a typedef may expose a new scalarizable access, and vice versa) to completion,
    // so it does not rely on an external fixpoint loop.
    //
    // The source code is computed once up front; after each applied edit we refresh it from that
    // edit's own output manager instead of re-rendering the whole tree.
    var sourceCode =
      fileUnderReductionContent(
        reducerContext.createOutputManager(tree.programSnapshot.payload),
      ).text
    while (true) {
      var changedInSweep = false
      for (transformation in transformations) {
        val result =
          applyTransformationToLocalFixpoint(
            transformation,
            sourceCode,
            fixpointReductionState,
          )
        sourceCode = result.sourceCode
        changedInSweep = changedInSweep || result.changed
      }
      if (!changedInSweep) break
    }

    listenerManager.onNodeReductionEnd(
      nodeReductionStartEvent.createEndEvent(
        currentTimeMillis = System.currentTimeMillis(),
        remainingQueueSize = 0,
        perFileSizeMetrics = fixpointReductionState.inputRepresentation.computePerFileSizeMetrics(),
      ),
    )
  }

  /** The outcome of running one transformation to a local fixpoint. */
  private class LocalFixpointResult(
    val sourceCode: String,
    val changed: Boolean,
  )

  /**
   * Repeatedly applies [transformation] to [startSourceCode], each time accepting the best
   * property-preserving variant, until the transformation can make no further progress (its local
   * fixpoint). Returns the resulting source code and whether any edit was applied.
   */
  private fun applyTransformationToLocalFixpoint(
    transformation: FileBasedProgramTransformation,
    startSourceCode: String,
    fixpointReductionState: FixpointReductionState,
  ): LocalFixpointResult {
    val tree = fixpointReductionState.inputRepresentation.tree
    var sourceCode = startSourceCode
    var changed = false
    while (true) {
      val variants =
        try {
          transformation.transform(sourceCode)
        } catch (e: Exception) {
          listenerManager.onCriticalException(e)
          break
        }
      listenerManager.onAdHocMessageEvent(
        fixpointReductionState.createAdHocMessageEvent {
          "${transformation::class.simpleName} produced ${variants.size} candidate variant(s)."
        },
      )
      if (variants.isEmpty()) break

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

      // Test all valid edits and apply the best one (i.e. the smallest variant that still passes
      // the property test) to the tree. If none passes (or all were already visited), we are done.
      val bestCandidateEdit =
        ignoreCachedEditsThenFindBestWrtProperty(
          edits,
          fixpointReductionState,
        ) ?: break
      tree.applyEdit(
        bestCandidateEdit.edit,
        canonicalTokenCount = computeCanonicalTokenCount(bestCandidateEdit.outputManager),
      )
      // Refresh the source from the applied edit's own output manager rather than re-rendering the
      // whole tree.
      sourceCode = fileUnderReductionContent(bestCandidateEdit.outputManager).text
      changed = true
    }
    return LocalFixpointResult(sourceCode, changed)
  }
}
