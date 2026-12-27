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
package org.perses.cmd

import com.beust.jcommander.Parameter
import org.perses.listminimizer.EnumListMinimizerType
import org.perses.util.cmd.AbstractCommandLineFlagGroup
import java.nio.file.Files
import java.nio.file.Path

/**
 * Records list-minimization problems from a real reduction, and measures list minimizers against
 * one recorded problem. See `internal_doc/list_minimizer/microbenchmarking.md`.
 *
 * A group of its own rather than more knobs on [ProfilingFlagGroup]: this is a self-contained
 * research feature with its own validation rules, and that group is already ten unrelated dump-file
 * paths.
 */
class ListMinimizerMicrobenchmarkingFlagGroup :
  AbstractCommandLineFlagGroup(groupName = "List Minimizer Microbenchmarking") {
  @Parameter(
    names = ["--list-minimizer-microbenchmarking-mode"],
    description =
      "RECORD captures each list minimization problem the main reduction algorithm encounters, " +
        "and refuses to run while any other stage is on (--enable-latra false " +
        "--enable-astra false --enable-trec false --enable-token-pattern-reducer false " +
        "--enable-delimiter-pair-reducer false --dyck-node-reducer OFF --line-slicer OFF " +
        "turn off the ones on by default). " +
        "EVALUATE runs one minimizer " +
        "against one recorded problem and reports its cost and result. Unset (the default) runs " +
        "a normal reduction.",
    order = 0,
  )
  var mode: EnumListMinimizerMicrobenchmarkingMode? = null

  @Parameter(
    names = ["--list-minimizer-microbenchmark-output"],
    description = "RECORD: the directory to write recorded microbenchmarks to, one folder each.",
    order = 10,
  )
  var microbenchmarkOutputDirectory: Path? = null

  @Parameter(
    names = ["--min-list-size-to-record"],
    description =
      "RECORD: skip problems whose list is shorter than this. Lists of one or two elements " +
        "leave a minimizer no room to differ, so they say nothing about which one to prefer.",
    order = 20,
  )
  var minListSizeToRecord = DEFAULT_MIN_LIST_SIZE_TO_RECORD

  @Parameter(
    names = ["--max-microbenchmarks-to-record"],
    description = "RECORD: stop recording after this many microbenchmarks. Unset means no bound.",
    order = 30,
  )
  var maxMicrobenchmarksToRecord: Int? = null

  @Parameter(
    names = ["--evaluation-microbenchmark"],
    description = "EVALUATE: the microbenchmark.yaml of the recorded problem to evaluate.",
    order = 40,
  )
  var microbenchmarkFile: Path? = null

  @Parameter(
    names = ["--list-minimizers-to-evaluate"],
    description =
      "EVALUATE: the list minimizers to evaluate, comma-separated or by repeating the flag. " +
        "All of them are measured against the same recorded problem in one process, in the order " +
        "given, each from a pristine tree and an empty query cache, and each writing to " +
        "<--evaluation-output>/<MINIMIZER>/.",
    order = 50,
  )
  var listMinimizersToEvaluate: List<EnumListMinimizerType> = listOf()

  @Parameter(
    names = ["--evaluation-output"],
    description =
      "EVALUATE: the root to write the metrics under, one directory per minimizer, each holding " +
        "summary.jsonl and queries.jsonl. runs.jsonl at the root says what became of each.",
    order = 60,
  )
  var evaluationOutputDirectory: Path? = null

  override fun validate() {
    when (mode) {
      null -> checkNoModeSpecificFlagIsSet()
      EnumListMinimizerMicrobenchmarkingMode.RECORD -> validateRecordMode()
      EnumListMinimizerMicrobenchmarkingMode.EVALUATE -> validateEvaluateMode()
    }
  }

  /**
   * Without this, `--list-minimizer-microbenchmark-output` on its own would run an ordinary reduction and
   * leave an empty directory -- the silent no-op that moving the switch onto a mode flag introduces.
   */
  private fun checkNoModeSpecificFlagIsSet() {
    val setFlags =
      buildList {
        microbenchmarkOutputDirectory?.let { add("--list-minimizer-microbenchmark-output") }
        maxMicrobenchmarksToRecord?.let { add("--max-microbenchmarks-to-record") }
        microbenchmarkFile?.let { add("--evaluation-microbenchmark") }
        if (listMinimizersToEvaluate.isNotEmpty()) {
          add("--list-minimizers-to-evaluate")
        }
        evaluationOutputDirectory?.let { add("--evaluation-output") }
        if (minListSizeToRecord != DEFAULT_MIN_LIST_SIZE_TO_RECORD) {
          add("--min-list-size-to-record")
        }
      }
    check(setFlags.isEmpty()) {
      "$setFlags require --list-minimizer-microbenchmarking-mode, which is unset, so they " +
        "would have no effect."
    }
  }

  private fun validateRecordMode() {
    check(microbenchmarkOutputDirectory != null) {
      "RECORD requires --list-minimizer-microbenchmark-output."
    }
    check(minListSizeToRecord >= 1) {
      "--min-list-size-to-record must be at least 1, but is $minListSizeToRecord."
    }
    maxMicrobenchmarksToRecord?.let {
      check(it > 0) { "--max-microbenchmarks-to-record must be positive, but is $it." }
    }
    checkEvaluateFlagsAreUnset()
  }

  private fun validateEvaluateMode() {
    val problem = microbenchmarkFile
    check(problem != null) { "EVALUATE requires --evaluation-microbenchmark." }
    check(Files.isRegularFile(problem)) {
      "The problem file $problem is not a file."
    }
    check(listMinimizersToEvaluate.isNotEmpty()) {
      "EVALUATE requires --list-minimizers-to-evaluate."
    }
    // Each minimizer writes into a directory named after itself, so a repeat would measure the
    // same thing twice and keep only the second set of numbers.
    val duplicates =
      listMinimizersToEvaluate
        .groupingBy { it }
        .eachCount()
        .filterValues { it > 1 }
        .keys
    check(duplicates.isEmpty()) {
      "--list-minimizers-to-evaluate names ${duplicates.joinToString()} more than once, but a " +
        "minimizer is measured once per problem and the repeat would overwrite its own output."
    }
    check(evaluationOutputDirectory != null) {
      "EVALUATE requires --evaluation-output."
    }
    check(microbenchmarkOutputDirectory == null && maxMicrobenchmarksToRecord == null) {
      "RECORD flags cannot be combined with --list-minimizer-microbenchmarking-mode EVALUATE."
    }
  }

  private fun checkEvaluateFlagsAreUnset() {
    check(
      microbenchmarkFile == null &&
        listMinimizersToEvaluate.isEmpty() &&
        evaluationOutputDirectory == null,
    ) {
      "EVALUATE flags cannot be combined with --list-minimizer-microbenchmarking-mode RECORD."
    }
  }

  companion object {
    /**
     * Small lists barely distinguish one algorithm from another -- a one-element list offers a
     * single decision -- and they dominate a real corpus: recording clang-22382 at a threshold of
     * 4 yielded 50 of its 71 problems with exactly 4 elements, so most of that corpus could not
     * answer the question it was recorded for.
     */
    const val DEFAULT_MIN_LIST_SIZE_TO_RECORD = 6
  }
}
