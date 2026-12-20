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

import org.eclipse.cdt.core.dom.ast.ASTVisitor
import org.eclipse.cdt.core.dom.ast.IASTAttributeSpecifier
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.gnu.IGCCASTAttributeList
import org.perses.astra.SingleTextReplacement

/**
 * Replaces every identifier spelled [name] in the arguments of GCC `__attribute__((...))`
 * specifiers with [replacement].
 *
 * CDT keeps attribute arguments as raw tokens, with no bindings and no source positions, so
 * [IASTTranslationUnit.getReferences] never reports a use there. A pass that rewrites every use of a
 * declaration would otherwise leave `T` behind in `__attribute__((__vector_size__(sizeof(T))))`,
 * and its variant would not compile. The tokens are unresolved, so this matches by spelling; it may
 * also rewrite an unrelated name that happens to be spelled the same, which only adds an invalid
 * variant.
 */
internal fun IASTTranslationUnit.replaceNameInAttributeArguments(
  name: String,
  replacement: String,
): List<SingleTextReplacement> =
  gccAttributeSpecifierTokens()
    .flatten()
    .filter { it.isIdentifier && it.isArgument && it.text == name }
    .map { SingleTextReplacement(it.offset, it.text.length, replacement) }

/**
 * A token in the source of a GCC `__attribute__((...))` specifier. [offset] is a file offset, and
 * [depth] counts the parentheses enclosing the token (a parenthesis itself counts as outside).
 */
internal class AttributeToken(
  val offset: Int,
  val text: String,
  val depth: Int,
  val isIdentifier: Boolean,
) {
  /** The two parentheses after `__attribute__` put the attribute names at depth 2. */
  val isArgument: Boolean
    get() = depth > 2

  val endOffset: Int
    get() = offset + text.length
}

/**
 * The tokens of every GCC attribute specifier, one list per specifier, re-lexed from its source.
 * CDT records attribute arguments as tokens without source positions, so a pass that edits them
 * needs this.
 */
internal fun IASTTranslationUnit.gccAttributeSpecifierTokens(): List<List<AttributeToken>> {
  val specifiers = ArrayList<List<AttributeToken>>()
  accept(
    object : ASTVisitor() {
      init {
        shouldVisitAttributes = true
      }

      override fun visit(specifier: IASTAttributeSpecifier): Int {
        val location = specifier.fileLocation
        if (specifier is IGCCASTAttributeList && location != null) {
          specifiers.add(lexAttributeSpecifier(specifier.rawSignature, location.nodeOffset))
        }
        return PROCESS_SKIP
      }
    },
  )
  return specifiers
}

private fun lexAttributeSpecifier(
  text: String,
  baseOffset: Int,
): List<AttributeToken> {
  val tokens = ArrayList<AttributeToken>()
  var depth = 0
  var index = 0
  while (index < text.length) {
    val char = text[index]
    val end =
      when {
        char.isWhitespace() -> {
          index++
          continue
        }
        char == '"' || char == '\'' -> endOfQuotedLiteral(text, index)
        char.isLetter() || char == '_' -> endOfWord(text, index, isNumber = false)
        // A number such as `1e5` must not yield the identifier `e5`.
        char.isDigit() -> endOfWord(text, index, isNumber = true)
        else -> index + 1
      }
    if (char == ')') {
      depth--
    }
    tokens.add(
      AttributeToken(
        offset = baseOffset + index,
        text = text.substring(index, end),
        depth = depth,
        isIdentifier = char.isLetter() || char == '_',
      ),
    )
    if (char == '(') {
      depth++
    }
    index = end
  }
  return tokens
}

private fun endOfWord(
  text: String,
  start: Int,
  isNumber: Boolean,
): Int {
  var end = start + 1
  while (end < text.length) {
    val char = text[end]
    if (!(char.isLetterOrDigit() || char == '_' || (isNumber && char == '.'))) {
      break
    }
    end++
  }
  return end
}

private fun endOfQuotedLiteral(
  text: String,
  start: Int,
): Int {
  val quote = text[start]
  var index = start + 1
  while (index < text.length && text[index] != quote) {
    index += if (text[index] == '\\') 2 else 1
  }
  return minOf(index + 1, text.length)
}
