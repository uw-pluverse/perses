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
package org.perses.fuzzer.compiler.rattle

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import org.perses.fuzzer.compilers.AbstractCompilerCrashDetector.CommonCrashExitCodes
import org.perses.fuzzer.compilers.ICompilerCrashDetector.AbstractResult.CrashResult
import org.perses.fuzzer.compilers.ICompilerCrashDetector.AbstractResult.NonCrashResult
import org.perses.fuzzer.compilers.rattle.RattleCrashDetector

// The outputs follow the formats in Rattle's library/std/src/panic/hook.rt and the compiler's
// error messages; they are not recorded from a real crash.
@RunWith(JUnit4::class)
class RattleCrashDetectorTest {
  private val detector = RattleCrashDetector()

  private fun signatureOf(stderr: String) = detector.detectCrashSignatureFromStderr(stderr.lines())

  @Test
  fun testPanicWithLocationKeepsTheMessage() {
    val stderr =
      """
      panicked at compiler/typeck/src/infer.rt:120:9:
      index out of bounds: the length is 3 but the index is 7
      """.trimIndent()
    assertThat(signatureOf(stderr))
      .containsExactly(
        "panicked at compiler/typeck/src/infer.rt:120:9:",
        "index out of bounds: the length is 3 but the index is 7",
      ).inOrder()
    assertThat(detector.detectCrash(stderr, CommonCrashExitCodes.SIGILL.exitCode))
      .isInstanceOf(CrashResult::class.java)
  }

  @Test
  fun testPanicWithoutLocation() {
    assertThat(signatureOf("panicked: there is no seven"))
      .containsExactly("panicked: there is no seven")
  }

  @Test
  fun testCompilerBugIsACrashDespiteAnOrdinaryExitCode() {
    val stderr =
      """
      error: compiler bug: a check failed in type checking; please report it
       --> main.rt:3:5
        |
      3 |     a.b()
        |     ^^^^^
      """.trimIndent()
    assertThat(signatureOf(stderr))
      .containsExactly("error: compiler bug: a check failed in type checking; please report it")
    assertThat(detector.detectCrash(stderr, 1)).isInstanceOf(CrashResult::class.java)
  }

  @Test
  fun testInternalError() {
    assertThat(signatureOf("error: internal error: the typed form of this item is ill formed"))
      .containsExactly("error: internal error: the typed form of this item is ill formed")
  }

  @Test
  fun testSyntaxErrorIsNotACrash() {
    val stderr =
      """
      error: expected `:`
       --> main.rt:6:18
        |
      6 | struct Point { x u8 }
        |                  ^^
      """.trimIndent()
    assertThat(signatureOf(stderr)).isEmpty()
    assertThat(detector.detectCrash(stderr, 1)).isInstanceOf(NonCrashResult::class.java)
  }

  @Test
  fun testWordsInEchoedSourceAreNotASignature() {
    val stderr =
      """
      error: mismatched types
       --> main.rt:2:13
        |
      2 |     let x: u8 = "internal error: panicked: compiler bug";
        |                 ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
      """.trimIndent()
    assertThat(signatureOf(stderr)).isEmpty()
  }
}
