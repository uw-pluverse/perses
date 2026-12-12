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
import org.perses.program.LanguageKind
import org.perses.reduction.EnumPipelineStage
import org.perses.reduction.LabeledPipelineStep
import org.perses.reduction.LanguageProfile
import org.perses.reduction.ReducerAnnotation
import org.perses.reduction.scheduler.ReducerExecutionPlan.AbstractExecutionPlanStep

/**
 * The shared base for a language's astra [LanguageProfile] (e.g. AstraCxxLanguageProfile,
 * AstraJavaLanguageProfile). Given the language's [annotation], it registers that annotation (so it
 * shows in `--list-algs` and is selectable via `--alg`) and weaves it into the default pipeline right
 * after the MAIN stage, but only for languages the annotation supports. Concrete profiles are
 * one-liners that pass their annotation.
 *
 * These bases live in the language-agnostic //astra/reducer module; the core framework only sees the
 * [LanguageProfile] interface, keeping the language parsers out of the plain `perses` binary.
 */
abstract class AbstractAstraLanguageProfile(
  private val annotation: AbstractAstraReducerAnnotation,
) : LanguageProfile {
  final override fun extraReducerAnnotations(): ImmutableList<ReducerAnnotation> =
    ImmutableList.of(annotation)

  final override fun customizeReductionPipeline(
    language: LanguageKind,
    defaultPipeline: ImmutableList<LabeledPipelineStep>,
    createReductionStep: (reducers: ImmutableList<ReducerAnnotation>) -> AbstractExecutionPlanStep?,
  ): List<AbstractExecutionPlanStep?> {
    // astra operates on the language's AST, so weave it only for supported inputs; for any other
    // language leave the pipeline untouched. Nulls (inactive stages, or a deduped astra step) are
    // passed through for the caller to filter.
    if (!annotation.isLanguageSupported(language)) {
      return defaultPipeline.map { it.step }
    }
    // Weave astra as a transformative pass, right after the main reducer. (If astra is already
    // selected as the main algorithm via `--alg`, the framework skips weaving it a second time.)
    val astraStep = createReductionStep(ImmutableList.of(annotation))
    val result = ArrayList<AbstractExecutionPlanStep?>()
    for (labeled in defaultPipeline) {
      result.add(labeled.step)
      if (labeled.stage == EnumPipelineStage.MAIN) {
        result.add(astraStep)
      }
    }
    return result
  }
}
