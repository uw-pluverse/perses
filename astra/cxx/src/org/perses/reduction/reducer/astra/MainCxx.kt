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

import org.perses.Main
import org.perses.reduction.LanguageProfile

/**
 * The entry point for `perses_cxx`: the standard perses [Main], which `--enable-astra true` configures
 * with [AstraCxxLanguageProfile], so the //astra C/C++ reducer is registered
 * (`--alg astra_cxx_reducer` / `--list-algs`) and woven into the default reduction pipeline for C/C++
 * inputs. No [Main] subclass is needed — the only difference from the plain `perses` binary is the
 * injected profile (composition over inheritance), so without the flag the two behave the same.
 */
object MainCxx {
  @JvmStatic
  fun main(args: Array<String>) {
    Main.launch(args, programName = MainCxx::class.qualifiedName!!) { cmd, globalContext ->
      Main(
        cmd,
        globalContext,
        if (cmd.astraFlags.enableAstra) AstraCxxLanguageProfile else LanguageProfile.DEFAULT,
      )
    }
  }
}
