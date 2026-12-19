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
package org.perses.reduction.reducer.trec

import com.beust.jcommander.JCommander
import com.google.common.truth.Truth.assertWithMessage
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import org.perses.reduction.ReducerFunctionalTestUtility
import org.perses.util.FileSystemUtil
import java.nio.file.Files
import java.nio.file.attribute.PosixFilePermissions

/**
 * Regression test for issue #1052: the canonicalizer retries every assigned canonical name at every
 * occurrence of an identifier, so its cost grows with the number of occurrences rather than with the
 * number of distinct identifiers. On a large SMT-LIB input this stalled a reduction for days, mostly
 * on renaming builtins such as `bvmul`, which the SMT lexer reports as identifiers but which can
 * never be renamed.
 */
@RunWith(JUnit4::class)
class TokenCanonicalizerQueryCountTest {
  private val tempDir = FileSystemUtil.createTempDirForObject(this)

  @After
  fun teardown() {
    tempDir.toFile().deleteRecursively()
  }

  @Test
  fun queryCountDoesNotGrowWithIdentifierOccurrences() {
    val fewUses = countQueries(declaredNames = 10, uses = 20)
    val manyUses = countQueries(declaredNames = 10, uses = 80)
    assertWithMessage(
      "queries with 20 uses: $fewUses; with 80 uses of the same identifiers: $manyUses",
    ).that(manyUses.toDouble())
      .isLessThan(fewUses * 1.5)
  }

  /**
   * Runs the canonicalizer alone on a program declaring [declaredNames] bit-vector constants and
   * using them in [uses] assertions of the form `(= (bvmul x y) z)`, and returns the number of times
   * the oracle ran. The oracle keeps every `bvmul` and every declared name distinct, so the
   * builtin can never be renamed and the constants can only be renamed to fresh names.
   */
  private fun countQueries(
    declaredNames: Int,
    uses: Int,
  ): Int {
    val folder = Files.createDirectories(tempDir.resolve("names_${declaredNames}_uses_$uses"))
    Files.writeString(folder.resolve(SOURCE_FILE), createProgram(declaredNames, uses))
    val counter = folder.resolve("queries.txt")
    Files.createFile(counter)
    val script = folder.resolve(TEST_SCRIPT)
    Files.writeString(
      script,
      """
      |#!/usr/bin/env bash
      |echo >> "$counter"
      |[[ "$(grep -o bvmul $SOURCE_FILE | wc -l)" -eq $uses ]] || exit 1
      |[[ "$(grep -o 'declare-fun [^ ]*' $SOURCE_FILE | sort -u | wc -l)" -eq $declaredNames ]]
      |
      """.trimMargin(),
    )
    Files.setPosixFilePermissions(script, PosixFilePermissions.fromString("rwxr-xr-x"))
    ReducerFunctionalTestUtility(
      reductionFolder = folder.toString(),
      testScript = TEST_SCRIPT,
      sourceFile = SOURCE_FILE,
      reducerAnnotation = TokenCanonicalizer.META,
      cmdCustomizer = {
        // One thread, so no candidate is started and then cancelled: every oracle run counted is a
        // query the canonicalizer needed, and the count is deterministic.
        JCommander
          .newBuilder()
          .addObject(it.reductionControlFlags)
          .build()
          .parse("--threads", "1", "--fixpoint", "false")
        it.latraFlags.enableLatra = false
      },
    ).use { it.runReducerAndAssert {} }
    return Files.readAllLines(counter).size
  }

  companion object {
    private const val SOURCE_FILE = "t.smt2"
    private const val TEST_SCRIPT = "r.sh"

    private fun createProgram(
      declaredNames: Int,
      uses: Int,
    ): String =
      buildString {
        appendLine("(set-logic QF_BV)")
        for (i in 0 until declaredNames) {
          appendLine("(declare-fun x$i () (_ BitVec 8))")
        }
        for (i in 0 until uses) {
          val (a, b, c) = listOf(i, i * 7 + 1, i * 13 + 2).map { it % declaredNames }
          appendLine("(assert (= (bvmul x$a x$b) x$c))")
        }
        appendLine("(check-sat)")
      }
  }
}
