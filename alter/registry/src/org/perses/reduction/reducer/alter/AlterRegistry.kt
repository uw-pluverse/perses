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
package org.perses.reduction.reducer.alter

import com.google.common.collect.ImmutableList
import com.google.common.collect.ImmutableMap
import org.perses.alter.java.MoveTypeAcrossPackagesTransformation
import org.perses.alter.java.MoveTypeToReferencingFileTransformation
import org.perses.alter.java.RemoveBaseClassAcrossFilesTransformation
import org.perses.alter.java.RemoveMethodParameterAcrossFilesTransformation
import org.perses.alter.java.RemoveOverrideAcrossFilesTransformation
import org.perses.alter.java.RemoveTypeParameterAcrossFilesTransformation
import org.perses.grammar.c.LanguageC
import org.perses.grammar.cpp.LanguageCpp
import org.perses.grammar.java.LanguageJava
import org.perses.program.LanguageKind
import org.perses.reduction.crossfile.CrossFileProgramTransformation

/**
 * The alter reducers of each language, and the cross-file transformations that run on a set of its
 * files. Supporting a new language means adding its entries here.
 */
object AlterRegistry {
  private val reducers: ImmutableMap<LanguageKind, AbstractAlterReducerAnnotation> =
    ImmutableMap.of(
      LanguageC,
      AlterCxxReducerAnnotation,
      LanguageCpp,
      AlterCxxReducerAnnotation,
      LanguageJava,
      AlterJavaReducerAnnotation,
    )

  private val identifierReplacers: ImmutableMap<LanguageKind, AbstractAlterReducerAnnotation> =
    ImmutableMap.of(
      LanguageC,
      CxxIdentifierReplacementReducerAnnotation,
      LanguageCpp,
      CxxIdentifierReplacementReducerAnnotation,
    )

  private val finishingReducers: ImmutableMap<LanguageKind, AbstractAlterReducerAnnotation> =
    ImmutableMap.of(
      LanguageC,
      AlterCxxFinishingReducerAnnotation,
      LanguageCpp,
      AlterCxxFinishingReducerAnnotation,
    )

  private val crossFileTransformations:
    ImmutableMap<LanguageKind, ImmutableList<CrossFileProgramTransformation>> =
    ImmutableMap.of(
      LanguageJava,
      ImmutableList.of(
        RemoveOverrideAcrossFilesTransformation(),
        RemoveMethodParameterAcrossFilesTransformation(),
        RemoveTypeParameterAcrossFilesTransformation(),
        RemoveBaseClassAcrossFilesTransformation(),
        MoveTypeToReferencingFileTransformation(),
        MoveTypeAcrossPackagesTransformation(),
      ),
    )

  val allReducers: ImmutableList<AbstractAlterReducerAnnotation> =
    ImmutableList.copyOf(
      (reducers.values + identifierReplacers.values + finishingReducers.values).distinct(),
    )

  fun reducerFor(language: LanguageKind): AbstractAlterReducerAnnotation? = reducers[language]

  /** Runs apart from [reducerFor], as every single replacement needs a cleanup to pay off. */
  fun identifierReplacerFor(language: LanguageKind): AbstractAlterReducerAnnotation? =
    identifierReplacers[language]

  /** Runs last, as its transformations take away options from the other reducers. */
  fun finishingReducerFor(language: LanguageKind): AbstractAlterReducerAnnotation? =
    finishingReducers[language]

  fun crossFileTransformationsFor(
    languages: Collection<LanguageKind>,
  ): ImmutableList<CrossFileProgramTransformation> =
    ImmutableList.copyOf(languages.distinct().flatMap { crossFileTransformations[it].orEmpty() })
}
