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
package org.perses.reduction

/**
 * The stages of the default reduction pipeline, in their natural (coarse-to-fine) order. The driver
 * builds one step per stage, so this enum is the single source of truth for the pipeline's order.
 */
enum class EnumPipelineStage(
  /** Too slow to repeat in every round of `--global-fixpoint`, so it runs once, between two loops. */
  val excludedFromGlobalFixpoint: Boolean = false,
) {
  /** Coarse-grit latra, run before the main tree reducer. */
  COARSE_GRIT_LATRA,

  /** The main tree reducer (and cleanup), the core of the reduction. */
  MAIN,

  /** The alter reducer of the input's language, unless --enable-alter is false. */
  ALTER,

  /** Coarse-grit token/line/tree slicers and t-rec canonicalization. */
  COARSE_GRIT,

  /** Medium-grit LPR (LLM-based) transformative reducers. */
  MEDIUM_GRIT_LPR,

  /** Medium-grit fine latra transformative reducer. */
  MEDIUM_GRIT_LATRA,

  /**
   * The AST-based identifier replacement of the input's language, with --enable-identifier-replacer.
   * Before the token pattern reducer, as in the Vulcan paper identifier replacement did better on
   * some programs without the token enumeration before it.
   */
  FINE_GRIT_IDENTIFIER_REPLACEMENT(excludedFromGlobalFixpoint = true),

  /** The token pattern reducer on its own, when vulcan, which includes it, is off. */
  FINE_GRIT_TOKEN_PATTERN(excludedFromGlobalFixpoint = true),

  /** Fine-grit vulcan reducers. */
  FINE_GRIT_VULCAN(excludedFromGlobalFixpoint = true),

  /**
   * Fine-grit reducers based on structure form conversion.
   *
   * TODO: consolidate these with the reducers of [FINE_GRIT_VULCAN]. Both stages hold fine-grit
   *   auxiliary reducers that run after the main reducer, and one stage would list them once.
   *   What stands in the way is that each stage is repeated to a fixpoint under a flag of its
   *   own, --vulcan-fixpoint and --sfc-fixpoint, so a single stage needs one answer for both.
   */
  FINE_GRIT_SFC(excludedFromGlobalFixpoint = true),

  /**
   * AST rewrites that save a last few tokens but take away options from the stages above. For
   * example, a global variable moved into a function can no longer be merged with another global.
   * Skipped if --enable-alter is false. With `--global-fixpoint`, one more loop follows if it changed
   * the program.
   */
  FINISHING(excludedFromGlobalFixpoint = true),
}
