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
package org.perses.astra.cxx

import com.google.common.collect.ImmutableList
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTTypeIdExpression
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * Replaces `sizeof(T)` with the size of `T` when `T` is a built-in arithmetic type or a pointer, for
 * example `sizeof(long)` with `8`. One variant per `sizeof`.
 *
 * Sizes are those of x86-64 Linux (LP64), the target the benchmarks run on; on any other target a
 * variant may change the program and is then rejected by property testing. A `sizeof` inside a GCC
 * attribute, as in `__attribute__((__vector_size__(sizeof(long))))`, is folded too, since CDT does
 * not parse attribute arguments into expressions. CReduce has no counterpart.
 */
class FoldBuiltinSizeofTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val replacements = ArrayList<SingleTextReplacement>()
    translationUnit.forEachExpression { expression ->
      if (expression is IASTTypeIdExpression &&
        expression.operator == IASTTypeIdExpression.op_sizeof
      ) {
        val size = sizeOfType(typeWords(expression.typeId.rawSignature))
        if (size != null) {
          replaceNode(expression, size.toString())?.let { replacements.add(it) }
        }
      }
    }
    for (tokens in translationUnit.gccAttributeSpecifierTokens()) {
      collectAttributeSizeofs(tokens, replacements)
    }
    return ImmutableList.copyOf<Transformation>(replacements.sortedBy { it.offset })
  }

  private fun collectAttributeSizeofs(
    tokens: List<AttributeToken>,
    replacements: MutableList<SingleTextReplacement>,
  ) {
    for (index in tokens.indices) {
      val sizeof = tokens[index]
      if (!sizeof.isArgument ||
        sizeof.text != "sizeof" ||
        tokens.getOrNull(index + 1)?.text != "("
      ) {
        continue
      }
      val open = tokens[index + 1]
      val close =
        tokens.subList(index + 2, tokens.size).firstOrNull {
          it.text == ")" &&
            it.depth == open.depth
        }
          ?: continue
      val inner = tokens.subList(index + 2, tokens.indexOf(close)).map { it.text }
      val size = sizeOfType(inner) ?: continue
      replacements.add(
        SingleTextReplacement(sizeof.offset, close.endOffset - sizeof.offset, size.toString()),
      )
    }
  }

  private fun typeWords(typeText: String): List<String> =
    TYPE_TOKEN.findAll(typeText).map { it.value }.toList()

  /** The LP64 size of the type spelled by [words], or null when it is not a built-in type. */
  private fun sizeOfType(words: List<String>): Int? {
    if (words.isEmpty()) {
      return null
    }
    if ("*" in words) {
      return POINTER_SIZE
    }
    val specifiers = words.filterNot { it in SIZE_NEUTRAL_WORDS }.sorted()
    if (specifiers.isEmpty() && words.none { it == "signed" || it == "unsigned" }) {
      return null
    }
    return BUILTIN_SIZES[specifiers.joinToString(" ")]
  }

  companion object {
    private const val POINTER_SIZE = 8

    private val TYPE_TOKEN = Regex("""[A-Za-z_][A-Za-z0-9_]*|\S""")

    private val QUALIFIERS = setOf("const", "volatile", "restrict")

    /** Words that never change the size: qualifiers, and the signedness of an integer type. */
    private val SIZE_NEUTRAL_WORDS = QUALIFIERS + setOf("signed", "unsigned")

    /** Keyed by the remaining type specifiers, sorted; an empty key is a bare `signed`/`unsigned`. */
    private val BUILTIN_SIZES =
      mapOf(
        "" to 4,
        "_Bool" to 1,
        "char" to 1,
        "short" to 2,
        "int short" to 2,
        "int" to 4,
        "long" to 8,
        "int long" to 8,
        "long long" to 8,
        "int long long" to 8,
        "float" to 4,
        "double" to 8,
        "double long" to 16,
      )
  }
}
