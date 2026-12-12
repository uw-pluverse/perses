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
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import org.perses.grammar.c.LanguageC
import org.perses.grammar.cpp.LanguageCpp
import org.perses.grammar.go.LanguageGo
import org.perses.program.LanguageKind
import org.perses.reduction.EnumPipelineStage
import org.perses.reduction.LabeledPipelineStep
import org.perses.reduction.ReducerAnnotation
import org.perses.reduction.ReducerFactory
import org.perses.reduction.scheduler.ReducerExecutionPlan.AbstractExecutionPlanStep
import org.perses.reduction.scheduler.ReducerExecutionPlan.AtomicReducerStep

@RunWith(JUnit4::class)
class AstraCxxLanguageProfileTest {
  private val mainStep: AbstractExecutionPlanStep = AtomicReducerStep(AstraCxxReducerAnnotation)
  private val coarseStep: AbstractExecutionPlanStep = AtomicReducerStep(AstraCxxReducerAnnotation)
  private val fineStep: AbstractExecutionPlanStep = AtomicReducerStep(AstraCxxReducerAnnotation)

  // The framework's default pipeline (built-ins only). COARSE_GRIT sits after MAIN so the assertion can
  // pin astra to "right after MAIN" (before COARSE_GRIT); MEDIUM_GRIT_LATRA is inactive (null step) to
  // verify that null stages are dropped.
  private val defaultPipeline: ImmutableList<LabeledPipelineStep> =
    ImmutableList.of(
      LabeledPipelineStep(EnumPipelineStage.MAIN, mainStep),
      LabeledPipelineStep(EnumPipelineStage.COARSE_GRIT, coarseStep),
      LabeledPipelineStep(EnumPipelineStage.MEDIUM_GRIT_LATRA, null),
      LabeledPipelineStep(EnumPipelineStage.FINE_GRIT_VULCAN, fineStep),
    )

  // Stand-in step factory: returns a fresh step for a non-empty reducer list, mirroring the framework.
  private val wovenStep: AbstractExecutionPlanStep = AtomicReducerStep(AstraCxxReducerAnnotation)
  private val createReductionStep: (
    ImmutableList<ReducerAnnotation>,
  ) -> AbstractExecutionPlanStep? =
    { reducers -> if (reducers.isEmpty()) null else wovenStep }

  // Mirrors the driver, which filters the nulls the profile passes through before scheduling.
  private fun customizeFor(language: LanguageKind): List<AbstractExecutionPlanStep> =
    AstraCxxLanguageProfile
      .customizeReductionPipeline(
        language,
        defaultPipeline,
        createReductionStep,
      ).filterNotNull()

  @Test
  fun testProfileExposesAstraReducer() {
    assertThat(
      AstraCxxLanguageProfile.extraReducerAnnotations(),
    ).containsExactly(AstraCxxReducerAnnotation)
  }

  @Test
  fun testRegisteringProfileMakesAstraSelectableByShortName() {
    val reducerFactory =
      ReducerFactory.createWithExtra(AstraCxxLanguageProfile.extraReducerAnnotations())
    assertThat(reducerFactory.getReductionAlgorithm("astra_cxx_reducer"))
      .isSameInstanceAs(AstraCxxReducerAnnotation)
  }

  @Test
  fun testPipelineWeavesAstraRightAfterMainForCAndCpp() {
    // astra (wovenStep) is spliced in just after MAIN (before COARSE_GRIT); the null stage is dropped.
    assertThat(customizeFor(LanguageC))
      .containsExactly(mainStep, wovenStep, coarseStep, fineStep)
      .inOrder()
    assertThat(customizeFor(LanguageCpp))
      .containsExactly(mainStep, wovenStep, coarseStep, fineStep)
      .inOrder()
  }

  @Test
  fun testPipelineDoesNotWeaveAstraForNonCxxLanguage() {
    assertThat(customizeFor(LanguageGo)).containsExactly(mainStep, coarseStep, fineStep).inOrder()
  }
}
