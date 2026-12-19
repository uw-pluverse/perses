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
package org.perses.fuzzer.compilers.rattle

import org.perses.fuzzer.compilers.AbstractCompilerCrashDetector

/**
 * Detects crashes of the Rattle compiler (https://github.com/anthropics/rattle).
 *
 * A panic in the compiler prints `panicked: MESSAGE`, or `panicked at LOCATION:` with the message
 * on the next line, and exits with SIGILL (132); running out of stack or memory exits with SIGTRAP
 * (133). The base class already counts both exit codes as crashes, so the signature only has to
 * tell crashes apart. The compiler also reports its own failed checks as ordinary errors, with
 * exit code 1, such as `error: compiler bug: ...; please report it` or
 * `error: internal error: ...`; these are crashes only because of their signature.
 */
class RattleCrashDetector : AbstractCompilerCrashDetector() {
  override fun detectCrashSignatureFromStderr(stderr: List<String>): List<String> {
    val result = ArrayList<String>()
    stderr.forEachIndexed { index, line ->
      when {
        line.startsWith(PANIC_WITH_LOCATION) -> {
          result.add(line.trim())
          val message = stderr.getOrNull(index + 1)
          if (message != null && message.isNotBlank()) {
            result.add(message.trim())
          }
        }

        line.startsWith(PANIC_WITHOUT_LOCATION) -> result.add(line.trim())

        // Only the error's own line: a diagnostic also echoes the program's source, which may
        // contain these words.
        line.startsWith(ERROR_PREFIX) && COMPILER_FAILURES.any { line.contains(it) } ->
          result.add(line.trim())
      }
    }
    return result
  }

  companion object {
    private const val PANIC_WITH_LOCATION = "panicked at "
    private const val PANIC_WITHOUT_LOCATION = "panicked: "
    private const val ERROR_PREFIX = "error: "
    private val COMPILER_FAILURES = listOf("compiler bug", "internal error")
  }
}
