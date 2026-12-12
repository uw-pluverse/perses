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
import org.perses.astra.java.MoveTypeAcrossPackagesTransformation
import org.perses.astra.java.MoveTypeToReferencingFileTransformation
import org.perses.astra.java.RemoveBaseClassAcrossFilesTransformation
import org.perses.astra.java.RemoveMethodParameterAcrossFilesTransformation
import org.perses.astra.java.RemoveOverrideAcrossFilesTransformation
import org.perses.astra.java.RemoveTypeParameterAcrossFilesTransformation
import org.perses.reduction.crossfile.CrossFileProgramTransformation

/**
 * The language profile for `perses_java`, the analogue of [AstraCxxLanguageProfile]: it registers
 * [AstraJavaReducerAnnotation] (so it shows in `--list-algs` and is selectable via
 * `--alg astra_java_reducer`) and weaves it into the default pipeline for Java inputs. The
 * single-file reducer logic lives in [AbstractAstraLanguageProfile]; this binding additionally
 * contributes the Java-specific cross-file passes that run after per-file reduction.
 */
object AstraJavaLanguageProfile : AbstractAstraLanguageProfile(AstraJavaReducerAnnotation) {
  override fun crossFileTransformations(): ImmutableList<out CrossFileProgramTransformation> =
    ImmutableList.of(
      RemoveOverrideAcrossFilesTransformation(),
      RemoveMethodParameterAcrossFilesTransformation(),
      RemoveTypeParameterAcrossFilesTransformation(),
      RemoveBaseClassAcrossFilesTransformation(),
      MoveTypeToReferencingFileTransformation(),
      MoveTypeAcrossPackagesTransformation(),
    )
}
