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
import org.eclipse.cdt.core.dom.ast.IASTBreakStatement
import org.eclipse.cdt.core.dom.ast.IASTCompoundStatement
import org.eclipse.cdt.core.dom.ast.IASTContinueStatement
import org.eclipse.cdt.core.dom.ast.IASTDoStatement
import org.eclipse.cdt.core.dom.ast.IASTForStatement
import org.eclipse.cdt.core.dom.ast.IASTLabelStatement
import org.eclipse.cdt.core.dom.ast.IASTNullStatement
import org.eclipse.cdt.core.dom.ast.IASTStatement
import org.eclipse.cdt.core.dom.ast.IASTSwitchStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTWhileStatement
import org.eclipse.cdt.core.dom.ast.cpp.ICPPASTRangeBasedForStatement
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * Replaces a loop with its body, turning the `break`s and `continue`s that belong to the loop into
 * `goto`s to a label after it:
 * ```
 * while (c) { if (a) break; f(); }   =>   { if (a) goto end; f(); } end:;
 * ```
 * The tree reducer already tries a loop's bare body, but a leftover `break` then either does not
 * compile or leaves an outer loop or switch instead. A loop without such a jump is therefore skipped.
 *
 * The body then runs only once, so both kinds of jump mean "go to the end of the body". Each loop
 * gives a variant with the body alone and, for a `for` loop with an init, one with the init before
 * the body, which may use what it sets.
 *
 * Replacing only the jumps and keeping the loop is deliberately not a variant. It would be accepted
 * just when the loop cannot go, and it makes the program larger: on the fine-tune benchmarks it
 * helped no subject and left two of them larger.
 *
 * CReduce has no counterpart.
 */
class UnwrapLoopTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val jumpsByLoop = LinkedHashMap<IASTStatement, MutableList<IASTStatement>>()
    val usedLabels = HashSet<String>()
    translationUnit.forEachStatement { statement ->
      when (statement) {
        is IASTBreakStatement, is IASTContinueStatement ->
          findOwningLoop(statement)?.let { loop ->
            jumpsByLoop.getOrPut(loop) { ArrayList() }.add(statement)
          }
        is IASTLabelStatement -> usedLabels.add(statement.name.toString())
      }
    }
    val endLabel = createFreshLabel(usedLabels)

    val transformations = ImmutableList.builder<Transformation>()
    for ((loop, jumps) in jumpsByLoop) {
      transformations.addAll(buildVariants(loop, jumps, endLabel))
    }
    return transformations.build()
  }

  private fun buildVariants(
    loop: IASTStatement,
    jumps: List<IASTStatement>,
    endLabel: String,
  ): List<Transformation> {
    val body = getLoopBody(loop) ?: return emptyList()
    val unwrappedBody = replaceJumps(body, jumps, endLabel) ?: return emptyList()

    val replacements = ArrayList<String>()
    replacements.add("$unwrappedBody $endLabel:;")
    getForInit(loop)?.let { init ->
      replacements.add("{ ${init.rawSignature} $unwrappedBody $endLabel:; }")
    }

    val needsBraces = loop.parent !is IASTCompoundStatement
    return replacements.mapNotNull { replaceNode(loop, if (needsBraces) "{ $it }" else it) }
  }

  private fun replaceJumps(
    body: IASTStatement,
    jumps: List<IASTStatement>,
    endLabel: String,
  ): String? {
    val bodyOffset = body.fileLocation?.nodeOffset ?: return null
    val splices =
      jumps.mapNotNull { jump ->
        val location = jump.fileLocation ?: return@mapNotNull null
        SingleTextReplacement(
          offset = location.nodeOffset - bodyOffset,
          length = location.nodeLength,
          replacement = "goto $endLabel;",
        )
      }
    return applyTextSplices(body.rawSignature, splices)
  }

  private fun findOwningLoop(jump: IASTStatement): IASTStatement? {
    val owner =
      generateSequence(jump.parent) { it.parent }.firstOrNull {
        (it is IASTStatement && getLoopBody(it) != null) ||
          (jump is IASTBreakStatement && it is IASTSwitchStatement)
      }
    return (owner as IASTStatement?)?.takeIf { it !is IASTSwitchStatement }
  }

  private fun getLoopBody(statement: IASTStatement): IASTStatement? =
    when (statement) {
      is IASTForStatement -> statement.body
      is IASTWhileStatement -> statement.body
      is IASTDoStatement -> statement.body
      is ICPPASTRangeBasedForStatement -> statement.body
      else -> null
    }

  private fun getForInit(loop: IASTStatement): IASTStatement? =
    (loop as? IASTForStatement)?.initializerStatement?.takeIf { it !is IASTNullStatement }

  private fun createFreshLabel(usedLabels: Set<String>): String =
    generateSequence(0) { it + 1 }
      .map { if (it == 0) "end" else "end$it" }
      .first { it !in usedLabels }
}
