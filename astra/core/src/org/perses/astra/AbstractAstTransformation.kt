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
package org.perses.astra

import com.google.common.collect.ImmutableList

/**
 * The template base for AST-driven [FileBasedProgramTransformation]s. It fixes the shape shared by
 * every language: parse the source into an AST, collect a set of independent [Transformation]s over
 * that AST, then apply each one to produce a variant. The language-specific parts — the parser
 * ([parse]) and the analysis ([collectTransformations]) — are left to subclasses.
 *
 * [T] is the language's AST root type (e.g. CDT's `IASTTranslationUnit`, JDT's `CompilationUnit`),
 * so this core class never references a concrete parser; each language module supplies its own base
 * (`AbstractCdtTransformation`, `AbstractJdtTransformation`) by binding [T] and implementing [parse].
 */
abstract class AbstractAstTransformation<T> : FileBasedProgramTransformation {
  /** Parses the [sourceCode] into an AST and applies each collected transformation to it. */
  final override fun transform(sourceCode: String): ImmutableList<String> {
    val tree = parse(sourceCode)
    return collectTransformations(tree)
      .map { it.applyOn(sourceCode) }
      .let { ImmutableList.copyOf(it) }
  }

  /** Parses [code] into the language's AST root. */
  protected abstract fun parse(code: String): T

  /**
   * Analyzes [tree] and returns an immutable list of independent transformations, each of which
   * yields one variant.
   */
  protected abstract fun collectTransformations(tree: T): ImmutableList<Transformation>
}
