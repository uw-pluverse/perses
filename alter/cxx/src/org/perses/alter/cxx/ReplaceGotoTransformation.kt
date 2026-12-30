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
package org.perses.alter.cxx

import com.google.common.collect.ImmutableList
import org.eclipse.cdt.core.dom.ast.IASTCompoundStatement
import org.eclipse.cdt.core.dom.ast.IASTDeclarationStatement
import org.eclipse.cdt.core.dom.ast.IASTFunctionDefinition
import org.eclipse.cdt.core.dom.ast.IASTGotoStatement
import org.eclipse.cdt.core.dom.ast.IASTIfStatement
import org.eclipse.cdt.core.dom.ast.IASTLabelStatement
import org.eclipse.cdt.core.dom.ast.IASTNullStatement
import org.eclipse.cdt.core.dom.ast.IASTStatement
import org.eclipse.cdt.core.dom.ast.IASTSwitchStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * Replaces a `goto` with something simpler, and drops its label if no other `goto` uses it. The
 * variants for each `goto l;` are:
 * - `return 0;`, or `return;` in a void function;
 * - `break;` in a loop or switch, and `continue;` in a loop;
 * - for `if (c) goto l; s l: t`, the skipped code becomes the branch: `if (!c) s t` and `if (c) s t`.
 *
 * Only `if (!c) s t` keeps the behavior; property testing decides about the others. No variant has
 * more tokens than the original.
 *
 * [UnwrapLoopTransformation] turns a `break` into a `goto`, but removes its loop as well, so the two do
 * not undo each other. CReduce has no counterpart.
 */
class ReplaceGotoTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachDeclaration { declaration ->
      if (declaration is IASTFunctionDefinition) {
        transformations.addAll(collectVariants(declaration))
      }
    }
    return transformations.build()
  }

  private fun collectVariants(function: IASTFunctionDefinition): List<Transformation> {
    val gotos = ArrayList<IASTGotoStatement>()
    val labels = HashMap<String, IASTLabelStatement>()
    function.forEachStatement { statement ->
      when (statement) {
        is IASTGotoStatement -> gotos.add(statement)
        is IASTLabelStatement -> labels[statement.name.toString()] = statement
      }
    }
    val useCounts = gotos.groupingBy { it.name.toString() }.eachCount()
    val returnText =
      if (returnsVoid(function.declSpecifier, function.declarator)) "return;" else "return 0;"

    return gotos.flatMap { goto ->
      val name = goto.name.toString()
      val label = labels[name]
      val labelRemoval =
        label?.takeIf { useCounts[name] == 1 }?.let { removeLabel(it) }
      val jumps =
        (listOf(returnText) + loopJumpsAt(goto)).mapNotNull { jump ->
          replaceNode(goto, jump)?.let { multiReplacementOrNull(listOfNotNull(it, labelRemoval)) }
        }
      jumps + label?.let { wrapSkippedCode(goto, it, labelRemoval) }.orEmpty()
    }
  }

  private fun loopJumpsAt(goto: IASTGotoStatement): List<String> {
    val ancestors =
      generateSequence(goto.parent) { it.parent }.filterIsInstance<IASTStatement>().toList()
    val isInLoop = ancestors.any { getLoopBody(it) != null }
    return when {
      isInLoop -> listOf("break;", "continue;")
      ancestors.any { it is IASTSwitchStatement } -> listOf("break;")
      else -> emptyList()
    }
  }

  private fun wrapSkippedCode(
    goto: IASTGotoStatement,
    label: IASTLabelStatement,
    labelRemoval: SingleTextReplacement?,
  ): List<Transformation> {
    val thenClause =
      (goto.parent as? IASTCompoundStatement)?.takeIf { it.statements.size == 1 } ?: goto
    val ifStatement = thenClause.parent as? IASTIfStatement ?: return emptyList()
    val labeledIf =
      generateSequence<IASTStatement>(ifStatement) { it.parent as? IASTLabelStatement }.last()
    val block = labeledIf.parent as? IASTCompoundStatement ?: return emptyList()
    // Null in C++ for a condition that declares a variable.
    val condition = ifStatement.conditionExpression ?: return emptyList()
    if (ifStatement.thenClause !== thenClause || ifStatement.elseClause != null) {
      return emptyList()
    }
    val following = block.statements.dropWhile { it !== labeledIf }.drop(1)
    val skipped = following.takeWhile { !isLabeledBy(it, label) }
    if (skipped.isEmpty() || skipped.size == following.size) {
      return emptyList()
    }

    val needsBraces = skipped.size > 1 || skipped.single() is IASTDeclarationStatement
    val replacements =
      listOfNotNull(
        replaceNode(thenClause, if (needsBraces) "{" else "") ?: return emptyList(),
        if (needsBraces) insertAfterNode(skipped.last(), " }") else null,
        labelRemoval,
      )
    val removedTokens =
      GOTO_TOKENS + (if (labelRemoval != null) 2 else 0) - (if (needsBraces) 2 else 0)
    val negated =
      negatedCondition(condition, removedTokens)?.let { replaceNode(condition, it) }
    return listOfNotNull(
      negated?.let { multiReplacementOrNull(listOf(it) + replacements) },
      multiReplacementOrNull(replacements),
    )
  }

  /** Whether [statement] starts with [label], also as the second one in `k: l: s`. */
  private fun isLabeledBy(
    statement: IASTStatement,
    label: IASTLabelStatement,
  ): Boolean =
    generateSequence(statement) { (it as? IASTLabelStatement)?.nestedStatement }
      .any { it === label }

  private fun removeLabel(label: IASTLabelStatement): SingleTextReplacement? {
    val labeled = label.nestedStatement
    if (labeled == null ||
      (labeled is IASTNullStatement && label.parent is IASTCompoundStatement)
    ) {
      return deleteNode(label)
    }
    val start = label.fileLocation?.nodeOffset ?: return null
    val end = labeled.fileLocation?.nodeOffset ?: return null
    return deletion(start, end - start)
  }

  private companion object {
    /** `goto l;` */
    const val GOTO_TOKENS = 3
  }
}
