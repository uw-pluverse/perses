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

/**
 * The language profile for `perses_cxx`: it registers [AstraCxxReducerAnnotation] (so it shows in
 * `--list-algs` and is selectable via `--alg astra_cxx_reducer`) and weaves it into the default
 * pipeline for C/C++ inputs. All of the logic lives in [AbstractAstraLanguageProfile]; this is just
 * the C/C++ binding.
 */
object AstraCxxLanguageProfile : AbstractAstraLanguageProfile(AstraCxxReducerAnnotation)
