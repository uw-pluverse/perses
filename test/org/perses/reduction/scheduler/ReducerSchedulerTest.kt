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
package org.perses.reduction.scheduler

import com.google.common.collect.ImmutableList
import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import org.perses.program.ProgramSize
import org.perses.program.TokenizedProgram
import org.perses.reduction.AbstractSparTreeReducer
import org.perses.reduction.ReducerAnnotation
import org.perses.reduction.ReducerContext
import org.perses.reduction.ReducerResult
import org.perses.reduction.StatsOfFilesBeingReduced
import org.perses.reduction.scheduler.ExecutionPlanYamlDefinition.AbstractExecutionPlanStepDef
import org.perses.reduction.scheduler.ExecutionPlanYamlDefinition.AtomicReducerStepDef
import org.perses.reduction.scheduler.ExecutionPlanYamlDefinition.FixpointLoopStepDef
import org.perses.reduction.scheduler.ExecutionPlanYamlDefinition.IfProgressedThenStepDef
import org.perses.reduction.scheduler.ExecutionPlanYamlDefinition.IfWithinTokenLimitThenStepDef
import org.perses.reduction.scheduler.ExecutionPlanYamlDefinition.SequenceDef
import org.perses.reduction.scheduler.ReducerExecutionPlan.AbstractCondition.ContinueOnChange
import org.perses.reduction.scheduler.ReducerExecutionPlan.AbstractCondition.ContinueOnSmallSize
import org.perses.reduction.scheduler.ReducerExecutionPlan.Companion.atomic
import org.perses.reduction.scheduler.ReducerExecutionPlan.Companion.concatenate
import org.perses.reduction.scheduler.ReducerExecutionPlan.Companion.fixpoint
import org.perses.reduction.scheduler.ReducerExecutionPlan.Companion.globalFixpoint
import org.perses.reduction.scheduler.ReducerExecutionPlan.Companion.ifProgressed
import org.perses.reduction.scheduler.ReducerExecutionPlan.Companion.ifWithinTokenLimit
import org.perses.reduction.scheduler.ReducerScheduler.FixpointDecision
import org.perses.util.hashing.EnumShaAlgorithm

@RunWith(JUnit4::class)
class ReducerSchedulerTest {
  @Test
  fun test() {
    val plan =
      FixpointLoopStepDef(
        body =
          SequenceDef(
            reducers =
              listOf(
                AtomicReducerStepDef(reducer = "reducer1"),
                AtomicReducerStepDef(reducer = "reducer2"),
                IfProgressedThenStepDef(
                  condition =
                    FixpointLoopStepDef(
                      body = AtomicReducerStepDef(reducer = "main"),
                      condition = "16",
                    ),
                  then =
                    FixpointLoopStepDef(
                      body = AtomicReducerStepDef(reducer = "reducer-then"),
                      condition = "20",
                    ),
                ),
                IfWithinTokenLimitThenStepDef(
                  tokenLimit = 1000,
                  then = AtomicReducerStepDef(reducer = "slow"),
                ),
              ),
          ),
        condition = "smaller",
      )
    val copy = AbstractExecutionPlanStepDef.fromYamlString(plan.toYamlString())
    Truth.assertThat(plan.toYamlString()).isEqualTo(copy.toYamlString())
  }

  @Test
  fun testAnUnchangedProgramStopsTheFixpoint() {
    val decision =
      decisionFor(
        before = stats(tokenCount = 114, characterCount = 505, fileContent = "same"),
        after = stats(tokenCount = 114, characterCount = 505, fileContent = "same"),
      )
    assertThat(decision).isEqualTo(FixpointDecision.STOP_NO_CHANGE_IN_RESULT)
    assertThat(decision.continueFixpoint).isFalse()
  }

  @Test
  fun testFewerTokensRefreshesTheNonDeletionBudget() {
    val decision =
      decisionFor(
        before = stats(tokenCount = 114, characterCount = 505, fileContent = "v0"),
        after = stats(tokenCount = 113, characterCount = 505, fileContent = "v1"),
      )
    assertThat(decision).isEqualTo(FixpointDecision.CONTINUE_FEWER_TOKENS)
    assertThat(decision.refreshesNonDeletionBudget).isTrue()
  }

  @Test
  fun testFewerCharactersAtTheSameTokenCountDoesNotRefreshTheNonDeletionBudget() {
    val decision =
      decisionFor(
        before = stats(tokenCount = 114, characterCount = 505, fileContent = "v0"),
        after = stats(tokenCount = 114, characterCount = 496, fileContent = "v1"),
      )
    // Smaller, so a ContinueOnSmallSize loop keeps going -- but the token count did not move, so
    // the budget a ContinueOnChange loop terminates on must not be handed back.
    assertThat(decision).isEqualTo(FixpointDecision.CONTINUE_FEWER_CHARACTERS_ONLY)
    assertThat(decision.continueFixpoint).isTrue()
    assertThat(decision.isSmaller).isTrue()
    assertThat(decision.refreshesNonDeletionBudget).isFalse()
  }

  @Test
  fun testAChangeThatShrinksNothingConsumesTheBudget() {
    val decision =
      decisionFor(
        before = stats(tokenCount = 114, characterCount = 496, fileContent = "v0"),
        after = stats(tokenCount = 114, characterCount = 505, fileContent = "v1"),
      )
    assertThat(decision).isEqualTo(FixpointDecision.CONTINUE_CHANGE_IN_RESULT_BUT_NOT_SMALLER)
    assertThat(decision.refreshesNonDeletionBudget).isFalse()
  }

  /**
   * The scheduler orders snapshots by [ProgramSize.compareTo], which ranks the non-blank character
   * count ahead of the total. A rewrite that lengthens the code but drops more whitespace is
   * therefore not smaller -- while the old projection, which compared the total character count
   * alone, called it smaller and disagreed with the ordering used to pick the reduction result.
   */
  @Test
  fun testGainingNonBlankCharactersIsNotSmallerEvenWhenTheTotalShrinks() {
    val decision =
      decisionFor(
        before =
          stats(
            tokenCount = 114,
            characterCount = 505,
            fileContent = "v0",
            nonBlankCharacterCount = 400,
          ),
        after =
          stats(
            tokenCount = 114,
            characterCount = 500,
            fileContent = "v1",
            nonBlankCharacterCount = 410,
          ),
      )
    assertThat(decision).isEqualTo(FixpointDecision.CONTINUE_CHANGE_IN_RESULT_BUT_NOT_SMALLER)
    assertThat(decision.isSmaller).isFalse()
    assertThat(decision.refreshesNonDeletionBudget).isFalse()
  }

  @Test
  fun testOnlyATokenDecreaseRefreshesTheNonDeletionBudget() {
    assertThat(FixpointDecision.entries.filter { it.refreshesNonDeletionBudget })
      .containsExactly(FixpointDecision.CONTINUE_FEWER_TOKENS)
  }

  /**
   * The shape of https://github.com/chengniansun/perses-private/issues/1049: Vulcan's identifier and
   * subtree replacement hold the token count fixed and move the character count both ways, so a
   * ContinueOnChange loop over them sees an endless run of iterations that shrink characters only.
   * None of them may refresh the budget, or the loop never reaches its limit.
   */
  @Test
  fun testTokenNeutralCharacterOscillationExhaustsTheNonDeletionBudget() {
    val limit = 10
    val trace =
      (0..100).map {
        stats(
          tokenCount = 114,
          characterCount = if (it % 2 == 0) 505 else 496,
          fileContent = "v$it",
        )
      }
    var countOfNonDeletions = 0
    for ((before, after) in trace.zipWithNext()) {
      val decision = decisionFor(before = before, after = after)
      assertThat(decision.continueFixpoint).isTrue()
      assertThat(decision.refreshesNonDeletionBudget).isFalse()
      if (++countOfNonDeletions >= limit) {
        break
      }
    }
    assertThat(countOfNonDeletions).isEqualTo(limit)
  }

  @Test
  fun testTheLoopStopsWhenTheProgramStopsChanging() {
    val iterations =
      runFixpointLoop(
        continueCondition = ContinueOnChange(maxCountOfAllowedChanges = LIMIT),
        trace =
          listOf(
            stats(tokenCount = 114, characterCount = 505, fileContent = "v0"),
            stats(tokenCount = 114, characterCount = 505, fileContent = "v0"),
          ),
      )
    assertThat(iterations).isEqualTo(1)
  }

  /**
   * The loop half of https://github.com/chengniansun/perses-private/issues/1049. Every iteration
   * holds the token count and moves the character count, half of them downwards, so before the fix
   * every other iteration handed the budget back and the loop never reached its limit. The scripted
   * trace is finite, so a loop that fails to terminate fails the test instead of hanging it.
   */
  @Test
  fun testATokenNeutralCharacterOscillationExhaustsTheBudgetAndStopsTheLoop() {
    val iterations =
      runFixpointLoop(
        continueCondition = ContinueOnChange(maxCountOfAllowedChanges = LIMIT),
        trace =
          (0..(LIMIT * 3)).map {
            stats(
              tokenCount = 114,
              characterCount = if (it % 2 == 0) 505 else 496,
              fileContent = "v$it",
            )
          },
      )
    assertThat(iterations).isEqualTo(LIMIT)
  }

  @Test
  fun testEveryTokenDecreaseRefreshesTheBudgetSoTheLoopOutlivesTheLimit() {
    val tokenCounts = (0..(LIMIT * 2)).map { 200 - it }
    val iterations =
      runFixpointLoop(
        continueCondition = ContinueOnChange(maxCountOfAllowedChanges = LIMIT),
        trace =
          tokenCounts.map {
            stats(tokenCount = it, characterCount = 505, fileContent = "v$it")
          } +
            stats(
              tokenCount = tokenCounts.last(),
              characterCount = 505,
              fileContent = "v${tokenCounts.last()}",
            ),
      )
    // Every iteration hands the budget back, so the limit never bites; the loop runs until the
    // trace stops shrinking and then stops on the unchanged program.
    assertThat(iterations).isEqualTo(tokenCounts.size)
  }

  @Test
  fun testAContinueOnSmallSizeLoopStopsAsSoonAsTheProgramIsNotSmaller() {
    val iterations =
      runFixpointLoop(
        continueCondition = ContinueOnSmallSize.INSTANCE,
        trace =
          listOf(
            stats(tokenCount = 114, characterCount = 505, fileContent = "v0"),
            stats(tokenCount = 114, characterCount = 505, fileContent = "v1"),
          ),
      )
    assertThat(iterations).isEqualTo(1)
  }

  @Test
  fun testAContinueOnSmallSizeLoopKeepsRunningWhileOnlyCharactersShrink() {
    val iterations =
      runFixpointLoop(
        continueCondition = ContinueOnSmallSize.INSTANCE,
        trace =
          listOf(
            stats(tokenCount = 114, characterCount = 505, fileContent = "v0"),
            stats(tokenCount = 114, characterCount = 496, fileContent = "v1"),
            stats(tokenCount = 114, characterCount = 490, fileContent = "v2"),
            stats(tokenCount = 114, characterCount = 490, fileContent = "v2"),
          ),
      )
    assertThat(iterations).isEqualTo(3)
  }

  @Test
  fun testTheGlobalFixpointRunsTheSlowStepsOnceBetweenTwoLoops() {
    val plan =
      globalFixpoint(
        repeatedSteps = concatenate(atomic(FAKE_REDUCER), atomic(OTHER_REDUCER)),
        slowSteps = atomic(SLOW_REDUCER),
      )
    assertThat(plan.toDefinition().prettyPrint()).isEqualTo(
      """
      fixpoint (smaller) {
          fake
          other
      }
      if (slow) {
          fixpoint (smaller) {
              fake
              other
          }
      }
      """.trimIndent(),
    )
  }

  @Test
  fun testTheGlobalFixpointWithoutSlowStepsIsASingleLoop() {
    val plan = globalFixpoint(repeatedSteps = atomic(FAKE_REDUCER), slowSteps = null)
    assertThat(plan.toDefinition().prettyPrint()).isEqualTo(
      """
      fixpoint (smaller) {
          fake
      }
      """.trimIndent(),
    )
  }

  @Test
  fun testTheGlobalFixpointLoopsAgainAfterTheFinishingSteps() {
    val plan =
      globalFixpoint(
        repeatedSteps = atomic(FAKE_REDUCER),
        slowSteps = atomic(SLOW_REDUCER),
        finishingSteps = atomic(OTHER_REDUCER),
      )
    assertThat(plan.toDefinition().prettyPrint()).isEqualTo(
      """
      fixpoint (smaller) {
          fake
      }
      if (slow) {
          fixpoint (smaller) {
              fake
          }
      }
      if (other) {
          fixpoint (smaller) {
              fake
          }
      }
      """.trimIndent(),
    )
  }

  @Test
  fun testAPlanListsEveryReducerItCanRunInOrder() {
    val plan =
      ReducerExecutionPlan(
        steps =
          concatenate(
            atomic(FAKE_REDUCER),
            fixpoint(continueCondition = ContinueOnChange(maxCountOfAllowedChanges = 2)) {
              atomic(OTHER_REDUCER)
            },
            ifProgressed(atomic(FAKE_REDUCER)) { atomic(OTHER_REDUCER) },
          ),
      )
    val visited = mutableListOf<String>()
    plan.steps.visitReducers { visited.add(it.shortName) }
    assertThat(visited).containsExactly("fake", "other", "fake", "other").inOrder()
  }

  @Test
  fun testATokenLimitIsPrintedInThePlan() {
    val plan = ifWithinTokenLimit(1000) { ifProgressed(SLOW_REDUCER) { atomic(FAKE_REDUCER) } }
    assertThat(plan.toDefinition().prettyPrint()).isEqualTo(
      """
      if (tokens <= 1000) {
          if (slow) {
              fake
          }
      }
      """.trimIndent(),
    )
  }

  @Test
  fun testAProgramAtTheTokenLimitIsReduced() {
    assertThat(runTokenLimitedStep(tokenLimit = 100, tokenCountBeforeStep = 100))
      .isEqualTo(
        TokenLimitedRun(reducers = listOf("fake", "slow"), exceedingTokenCounts = listOf()),
      )
  }

  @Test
  fun testAProgramOverTheTokenLimitIsSkippedAndReported() {
    assertThat(runTokenLimitedStep(tokenLimit = 100, tokenCountBeforeStep = 101))
      .isEqualTo(TokenLimitedRun(reducers = listOf("fake"), exceedingTokenCounts = listOf(101)))
  }

  @Test
  fun testGrowthThatPaysOffWithinAnIterationIsKept() {
    val calls =
      runGrowingLoop(
        Call(GROWING_REDUCER, end = 120),
        Call(FAKE_REDUCER, end = 90),
        Call(FAKE_REDUCER, end = 90),
        Call(GROWING_REDUCER, end = 90),
      )

    assertThat(calls).containsExactly("growing", "fake", "fake", "growing").inOrder()
  }

  @Test
  fun testGrowthThatDoesNotPayOffIsTakenBackAfterTheCleanup() {
    val calls =
      runGrowingLoop(
        Call(GROWING_REDUCER, end = 120),
        Call(FAKE_REDUCER, end = 110),
        Call(FAKE_REDUCER, end = 110),
      )

    assertThat(calls).containsExactly("growing", "fake", "fake", "back to 100").inOrder()
  }

  @Test
  fun testTheSmallestProgramCanBeFromTheMiddleOfAReducer() {
    val calls =
      runGrowingLoop(
        Call(GROWING_REDUCER, end = 95, smallest = 82),
        Call(FAKE_REDUCER, end = 95),
        Call(GROWING_REDUCER, end = 82),
      )

    assertThat(calls).containsExactly("growing", "fake", "back to 82", "growing").inOrder()
  }

  /** A reducer call that leaves [end] tokens, after having seen a program of [smallest] tokens. */
  private class Call(
    val reducer: ReducerAnnotation,
    val end: Int,
    val smallest: Int = end,
  )

  /**
   * Runs `fixpoint { if (growing) { fixpoint { fake } } }`, the shape of the Alter stage, on a
   * 100-token program, with [script] as what the reducers do.
   */
  private fun runGrowingLoop(vararg script: Call): List<String> {
    val remaining = ArrayDeque(script.toList())
    val calls = mutableListOf<String>()
    var tokenCount = 100
    var goBackTo = 0
    ReducerScheduler(
      reducerExecutionPlan =
        ReducerExecutionPlan(
          steps =
            fixpoint(ReducerExecutionPlan.AbstractCondition.ContinueOnChange(LIMIT)) {
              ifProgressed(GROWING_REDUCER) { fixpoint { atomic(FAKE_REDUCER) } }
            },
        ),
      createReducers = { ImmutableList.of(it) },
      reducerAnnotationOf = { it },
      computeStatistics = {
        stats(tokenCount = tokenCount, characterCount = 505, fileContent = "v$tokenCount")
      },
      onTokenLimitExceeded = { _, _ -> error("The plan has no token limit.") },
      createReducerToGoBackTo = {
        goBackTo = it.canonicalTokenCount
        GOING_BACK_REDUCER
      },
      reducerRunner = { reducer ->
        val start = tokenCount
        val smallest =
          if (reducer === GOING_BACK_REDUCER) {
            calls.add("back to $goBackTo")
            tokenCount = goBackTo
            goBackTo
          } else {
            val call = remaining.removeFirst()
            assertThat(call.reducer).isSameInstanceAs(reducer)
            calls.add(reducer.shortName)
            tokenCount = call.end
            minOf(start, call.smallest)
          }
        ReducerResult.Reduced(
          TokenizedProgram(ImmutableList.of()).let {
            it.computeSize(payload = it, canonicalTokenCount = smallest)
          },
          exception = null,
        )
      },
    ).runAndGetSmallestProgram()
    assertThat(remaining).isEmpty()
    return calls
  }

  private data class TokenLimitedRun(
    val reducers: List<String>,
    val exceedingTokenCounts: List<Int>,
  )

  /** The first reducer shrinks a 200-token program, so only the size it leaves behind may count. */
  private fun runTokenLimitedStep(
    tokenLimit: Int,
    tokenCountBeforeStep: Int,
  ): TokenLimitedRun {
    var tokenCount = 200
    val reducers = mutableListOf<String>()
    val exceedingTokenCounts = mutableListOf<Int>()
    ReducerScheduler(
      reducerExecutionPlan =
        ReducerExecutionPlan(
          steps =
            concatenate(
              atomic(FAKE_REDUCER),
              ifWithinTokenLimit(tokenLimit) { atomic(SLOW_REDUCER) },
            ),
        ),
      createReducers = { ImmutableList.of(it) },
      reducerAnnotationOf = { it },
      computeStatistics = {
        stats(tokenCount = tokenCount, characterCount = 505, fileContent = "v$tokenCount")
      },
      onTokenLimitExceeded = { _, count -> exceedingTokenCounts.add(count) },
      createReducerToGoBackTo = { error("No reducer reports a smaller program.") },
      reducerRunner = {
        reducers.add(it.shortName)
        tokenCount = tokenCountBeforeStep
        ReducerResult.Skipped
      },
    ).runAndGetSmallestProgram()
    return TokenLimitedRun(reducers, exceedingTokenCounts)
  }

  /**
   * Runs one fixpoint loop whose body is a single reducer, feeding it [trace] one snapshot per
   * reducer call, and returns how many times the body ran.
   */
  private fun runFixpointLoop(
    continueCondition: ReducerExecutionPlan.AbstractCondition,
    trace: List<StatsOfFilesBeingReduced>,
  ): Int {
    var callCount = 0
    var statsIndex = 0
    ReducerScheduler(
      reducerExecutionPlan =
        ReducerExecutionPlan(
          steps = fixpoint(continueCondition = continueCondition) { atomic(FAKE_REDUCER) },
        ),
      createReducers = { ImmutableList.of("the-only-reducer") },
      reducerAnnotationOf = { FAKE_REDUCER },
      computeStatistics = {
        check(statsIndex < trace.size) {
          "The fixpoint loop ran past the end of the scripted trace, i.e. it did not terminate."
        }
        trace[statsIndex++]
      },
      onTokenLimitExceeded = { _, _ -> error("The plan has no token limit.") },
      createReducerToGoBackTo = { error("No reducer reports a smaller program.") },
      reducerRunner = {
        ++callCount
        ReducerResult.Skipped
      },
    ).runAndGetSmallestProgram()
    return callCount
  }

  private fun decisionFor(
    before: StatsOfFilesBeingReduced,
    after: StatsOfFilesBeingReduced,
  ) = ReducerScheduler.computeFixpointDecision(before = before, after = after)

  private fun stats(
    tokenCount: Int,
    characterCount: Int,
    fileContent: String,
    nonBlankCharacterCount: Int = characterCount,
  ) = StatsOfFilesBeingReduced(
    size =
      ProgramSize(
        payload = Unit,
        canonicalTokenCount = tokenCount,
        surrogateTokenCount = tokenCount,
        totalCharacterCount = characterCount,
        nonBlankCharacterCount = nonBlankCharacterCount,
      ),
    fileContents =
      ImmutableList.of(
        StatsOfFilesBeingReduced.FileNameAndContentDigestPair(
          fileName = "t.c",
          contentDigest = EnumShaAlgorithm.SHA256.createFromString(string = fileContent),
        ),
      ),
  )

  companion object {
    private const val LIMIT = 10

    /** Never asked to create anything: the scheduler under test is given the reducers directly. */
    private val FAKE_REDUCER = fakeReducer("fake")
    private val OTHER_REDUCER = fakeReducer("other")
    private val SLOW_REDUCER = fakeReducer("slow")
    private val GOING_BACK_REDUCER = fakeReducer("going back")
    private val GROWING_REDUCER =
      fakeReducer("growing", ReducerAnnotation.ReductionResultSizeTrend.BEST_RESULT_SIZE_INCREASE)

    private fun fakeReducer(
      name: String,
      sizeTrend: ReducerAnnotation.ReductionResultSizeTrend =
        ReducerAnnotation.ReductionResultSizeTrend.BEST_RESULT_SIZE_DECREASE,
    ): ReducerAnnotation =
      object : ReducerAnnotation(
        shortName = name,
        description = name,
        deterministic = true,
        reductionResultSizeTrend = sizeTrend,
      ) {
        override fun create(
          reducerContext: ReducerContext,
        ): ImmutableList<AbstractSparTreeReducer> = error("Unused: see createReducers.")
      }
  }
}
