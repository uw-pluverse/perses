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
package org.perses.alter

import com.google.common.collect.ImmutableList
import com.google.common.collect.ImmutableMap
import org.perses.program.AbstractReductionFile
import org.perses.reduction.crossfile.CrossFileProgramTransformation

/**
 * The template base for AST-driven cross-file transformations -- the whole-set analogue of
 * [AbstractAstTransformation]. It is a [CrossFileProgramTransformation], so concrete subclasses plug
 * directly into the multi-file reducer: parse the whole file set into ASTs, collect a set of
 * independent cross-file [CrossFileEdit]s from it, then apply each to produce a variant.
 *
 * [T] is the language's AST root type (e.g. JDT's `CompilationUnit`); each language module binds it
 * and implements [parseAll]. The set is parsed **together** rather than file-by-file so the language
 * front end can resolve references across files (e.g. JDT's `ASTParser.createASTs` links an override
 * to the base declaration it overrides in another file). [collectEdits] then sees *every* file's
 * tree at once (keyed by its [AbstractReductionFile]), so it can analyze across files and emit one
 * edit spanning several files.
 */
abstract class AbstractCrossFileAstTransformation<T> : CrossFileProgramTransformation {
  final override fun transform(
    fileContents: ImmutableMap<AbstractReductionFile<*, *>, String>,
  ): ImmutableList<ImmutableMap<AbstractReductionFile<*, *>, String>> =
    collectEdits(parseAll(fileContents))
      .map { it.applyOn(fileContents) }
      .let { ImmutableList.copyOf(it) }

  /**
   * Parses the whole file set together into one AST per file, keyed by the same
   * [AbstractReductionFile]s as the input. Parsing the set as a unit lets cross-file references
   * resolve (the point of a multi-file transformation).
   */
  protected abstract fun parseAll(
    fileContents: ImmutableMap<AbstractReductionFile<*, *>, String>,
  ): Map<AbstractReductionFile<*, *>, T>

  /**
   * Analyzes every file's tree together (keyed by the same [AbstractReductionFile]s as the input)
   * and returns independent cross-file edits, each of which yields one whole-set variant.
   */
  protected abstract fun collectEdits(
    treesByFile: Map<AbstractReductionFile<*, *>, T>,
  ): ImmutableList<CrossFileEdit>
}

/**
 * A single cross-file change: a [Transformation] per affected file, applied together to produce one
 * whole-set variant. Files with no edit are carried through unchanged.
 */
class CrossFileEdit(
  private val editsByFile: ImmutableMap<AbstractReductionFile<*, *>, Transformation>,
) {
  init {
    require(editsByFile.isNotEmpty()) { "A multi-file edit must change at least one file." }
  }

  fun applyOn(
    fileContents: ImmutableMap<AbstractReductionFile<*, *>, String>,
  ): ImmutableMap<AbstractReductionFile<*, *>, String> {
    val builder = ImmutableMap.builder<AbstractReductionFile<*, *>, String>()
    fileContents.forEach { (file, source) ->
      builder.put(file, editsByFile[file]?.applyOn(source) ?: source)
    }
    return builder.build()
  }
}
