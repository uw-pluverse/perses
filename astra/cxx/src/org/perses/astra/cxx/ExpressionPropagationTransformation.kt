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
import org.eclipse.cdt.core.dom.ast.ASTTypeUtil
import org.eclipse.cdt.core.dom.ast.IASTArraySubscriptExpression
import org.eclipse.cdt.core.dom.ast.IASTBinaryExpression
import org.eclipse.cdt.core.dom.ast.IASTCastExpression
import org.eclipse.cdt.core.dom.ast.IASTCompoundStatement
import org.eclipse.cdt.core.dom.ast.IASTDeclarationStatement
import org.eclipse.cdt.core.dom.ast.IASTEqualsInitializer
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTExpressionStatement
import org.eclipse.cdt.core.dom.ast.IASTFieldReference
import org.eclipse.cdt.core.dom.ast.IASTFunctionCallExpression
import org.eclipse.cdt.core.dom.ast.IASTIdExpression
import org.eclipse.cdt.core.dom.ast.IASTInitializerList
import org.eclipse.cdt.core.dom.ast.IASTLiteralExpression
import org.eclipse.cdt.core.dom.ast.IASTReturnStatement
import org.eclipse.cdt.core.dom.ast.IASTStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.eclipse.cdt.core.dom.ast.IBasicType
import org.eclipse.cdt.core.dom.ast.IBinding
import org.eclipse.cdt.core.dom.ast.IVariable
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * Propagates a variable's value when it is a compound expression: after `int d = e;` or `d = e;`,
 * every later read of `d` becomes `e`, parenthesized unless the read sits where any expression fits
 * unparenthesized. One variant per initializer or assignment. A later pass can then drop `d`.
 *
 * CReduce's copy-propagation (ported as [CopyPropagationTransformation]) only propagates variables,
 * member accesses, subscripts and literals, so it misses even `-5`. This pass covers the rest. Like
 * the CReduce port it ignores intervening writes; property testing decides.
 *
 * A value with a side effect (a call, an assignment, `++` or `--`) is moved instead of copied: the
 * write goes, and with it the variable if nothing else mentions it. Copies of a call to several reads
 * would grow the program, so it moves only when it is read once before the next write:
 * `d = f(a); b = d - 1; d = 2;` becomes `b = f(a) - 1; d = 2;`.
 *
 * Both passes drop the conversion that storing the value in `d` applies: after `unsigned d = 1 - a;`,
 * a read of `d` is never negative but a read of `1 - a` can be. When the types differ, or the value
 * has a cast of its own, a second variant keeps the conversion: `(unsigned)(1 - a)`. It covers the
 * values of [CopyPropagationTransformation] too, so that pass can stay a plain port. It is limited to
 * a variable of arithmetic type with a single later read, because every cast adds tokens.
 */
class ExpressionPropagationTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  private class Copy(
    val variable: IVariable,
    /** The value as written, casts included. */
    val rawValue: IASTExpression,
    val offset: Int,
  ) {
    val value: IASTExpression = unwrapExpression(rawValue)
  }

  /** A write to [variable]; [remove] deletes it, given all mentions of the variable. */
  private class Move(
    val variable: IVariable,
    val value: IASTExpression,
    val valueEnd: Int,
    val remove: (mentions: List<IASTIdExpression>) -> SingleTextReplacement?,
  )

  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val copies = ArrayList<Copy>()
    val moves = ArrayList<Move>()
    translationUnit.forEachSimpleDeclaration { declaration ->
      for ((index, declarator) in declaration.declarators.withIndex()) {
        val variable = declarator.name.resolveBinding() as? IVariable ?: continue
        val initializer = declarator.initializer as? IASTEqualsInitializer ?: continue
        if (initializer.initializerClause is IASTInitializerList) {
          continue
        }
        val value = initializer.initializerClause as? IASTExpression ?: continue
        addCopy(variable, value, copies)
        addMove(variable, value, moves) { mentions ->
          val statement = declaration.parent
          when {
            mentions.size > 1 -> deleteNode(initializer)
            declaration.declarators.size == 1 && statement is IASTDeclarationStatement ->
              removeStatement(statement)
            else -> removeDeclaratorAt(declaration, index)
          }
        }
      }
    }
    val mentionsOf = HashMap<IBinding, MutableList<IASTIdExpression>>()
    val reads = ArrayList<IASTIdExpression>()
    translationUnit.forEachExpression { expression ->
      if (expression is IASTIdExpression) {
        expression.name.resolveBinding()?.let {
          mentionsOf.getOrPut(it) { ArrayList() }.add(expression)
        }
      }
      if (expression is IASTBinaryExpression &&
        expression.operator == IASTBinaryExpression.op_assign
      ) {
        val target = unwrapExpression(expression.operand1) as? IASTIdExpression
        val variable = target?.name?.resolveBinding() as? IVariable
        if (variable != null) {
          addCopy(variable, expression.operand2, copies)
          val statement = expression.parent
          if (statement is IASTExpressionStatement) {
            addMove(variable, expression.operand2, moves) { removeStatement(statement) }
          }
        }
      } else if (expression is IASTIdExpression && !isWrittenOrAddressed(expression)) {
        reads.add(expression)
      }
    }

    val transformations = ImmutableList.builder<Transformation>()
    for (copy in copies.sortedBy { it.offset }) {
      val laterReads =
        reads.filter {
          val offset = it.fileLocation?.nodeOffset
          offset != null && offset > copy.offset && it.name.resolveBinding() == copy.variable
        }
      if (!isCopyPropagationValue(copy.value)) {
        val replacements =
          laterReads.mapNotNull { replaceNode(it, replacementText(it, copy.value)) }
        multiReplacementOrNull(toDisjointReplacements(replacements))
          ?.let { transformations.add(it) }
      }
      laterReads
        .singleOrNull()
        ?.let { read ->
          convertedValueText(copy)?.let { text ->
            replaceNode(read, if (isPostfixBase(read)) "($text)" else text)
          }
        }?.let { transformations.add(it) }
    }
    for (move in moves.sortedBy { it.valueEnd }) {
      val mentions = mentionsOf[move.variable] ?: continue
      val read = onlyReadBeforeNextWrite(move, mentions) ?: continue
      multiReplacementOrNull(
        listOf(
          move.remove(mentions) ?: continue,
          replaceNode(read, replacementText(read, move.value)) ?: continue,
        ),
      )?.let { transformations.add(it) }
    }
    return transformations.build()
  }

  private fun onlyReadBeforeNextWrite(
    move: Move,
    mentions: List<IASTIdExpression>,
  ): IASTIdExpression? {
    val later = mentions.filter { (it.fileLocation?.nodeOffset ?: -1) >= move.valueEnd }
    val nextTarget = later.firstOrNull { isAssignmentTarget(it) }
    // The value assigned by the next write still reads the old one, as in `d = d + 1`.
    val end = nextTarget?.parent?.fileLocation?.nodeEnd ?: Int.MAX_VALUE
    return later
      .filter { it !== nextTarget && (it.fileLocation?.nodeOffset ?: end) < end }
      .singleOrNull()
      ?.takeUnless { isWrittenOrAddressed(it) }
  }

  private fun isAssignmentTarget(expression: IASTIdExpression): Boolean {
    val parent = expression.parent
    return parent is IASTBinaryExpression &&
      parent.operator == IASTBinaryExpression.op_assign &&
      parent.operand1 === expression
  }

  /** A `for` initializer and a body without braces have to stay as an empty statement. */
  private fun removeStatement(statement: IASTStatement): SingleTextReplacement? =
    if (statement.parent is IASTCompoundStatement) {
      deleteNode(statement)
    } else {
      replaceNode(statement, ";")
    }

  private fun addMove(
    variable: IVariable,
    rawValue: IASTExpression,
    moves: MutableList<Move>,
    remove: (mentions: List<IASTIdExpression>) -> SingleTextReplacement?,
  ) {
    if (hasSideEffect(rawValue)) {
      val valueEnd = rawValue.fileLocation?.nodeEnd ?: return
      moves.add(Move(variable, unwrapExpression(rawValue), valueEnd, remove))
    }
  }

  private fun addCopy(
    variable: IVariable,
    rawValue: IASTExpression,
    copies: MutableList<Copy>,
  ) {
    // A value reading its own target (`s = s + 2`) would re-create the read it replaces, so the
    // reduction loop would keep growing the program.
    if (hasSideEffect(rawValue) || readsVariable(rawValue, variable)) {
      return
    }
    val offset = unwrapExpression(rawValue).fileLocation?.nodeOffset ?: return
    copies.add(Copy(variable, rawValue, offset))
  }

  /**
   * The value of [copy] with the conversions applied on the way into its variable, or null when there
   * are none or the variable is not of arithmetic type.
   */
  private fun convertedValueText(copy: Copy): String? {
    val variableType = unwrapType(copy.variable.type) as? IBasicType ?: return null
    val value = stripParentheses(copy.rawValue)
    val text = value.rawSignature
    if (unwrapType(value.expressionType)?.isSameType(variableType) == true) {
      return if (value is IASTCastExpression) text else null
    }
    val needsParentheses = value !is IASTCastExpression && !isPrimaryOrUnary(value)
    return "(${shortTypeName(variableType)})" + if (needsParentheses) "($text)" else text
  }

  private fun stripParentheses(expression: IASTExpression): IASTExpression {
    var current = expression
    while (current is IASTUnaryExpression &&
      current.operator == IASTUnaryExpression.op_bracketedPrimary
    ) {
      current = current.operand
    }
    return current
  }

  private fun isPrimaryOrUnary(value: IASTExpression): Boolean =
    isCopyPropagationValue(value) || value is IASTUnaryExpression

  /** Drops the optional `int`, as in `unsigned int` and `long int`, to save a token. */
  private fun shortTypeName(type: IBasicType): String =
    ASTTypeUtil.getType(type).removeSuffix(" int")

  private fun isPostfixBase(read: IASTIdExpression): Boolean {
    val parent = read.parent
    return parent is IASTArraySubscriptExpression && parent.arrayExpression === read
  }

  /** The values [CopyPropagationTransformation] already propagates. */
  private fun isCopyPropagationValue(value: IASTExpression): Boolean =
    value is IASTIdExpression ||
      value is IASTFieldReference ||
      value is IASTArraySubscriptExpression ||
      value is IASTLiteralExpression

  private fun hasSideEffect(value: IASTExpression): Boolean {
    var found = false
    value.forEachExpression { expression ->
      found =
        found ||
        expression is IASTFunctionCallExpression ||
        (expression is IASTBinaryExpression && isAssignment(expression.operator)) ||
        (expression is IASTUnaryExpression && isIncrementOrDecrement(expression.operator))
    }
    return found
  }

  private fun readsVariable(
    value: IASTExpression,
    variable: IVariable,
  ): Boolean {
    var found = false
    value.forEachExpression { expression ->
      found =
        found ||
        (expression is IASTIdExpression && expression.name.resolveBinding() == variable)
    }
    return found
  }

  private fun isWrittenOrAddressed(read: IASTIdExpression): Boolean =
    when (val parent = read.parent) {
      is IASTBinaryExpression -> isAssignment(parent.operator) && parent.operand1 === read
      is IASTUnaryExpression ->
        parent.operator == IASTUnaryExpression.op_amper || isIncrementOrDecrement(parent.operator)
      else -> false
    }

  private fun replacementText(
    read: IASTIdExpression,
    value: IASTExpression,
  ): String {
    val text = value.rawSignature
    if (needsParentheses(read, value)) {
      return "($text)"
    }
    // Keeps `-c` with `c = -5` from gluing into the `--` token.
    return if (text.first() in "+-&*") " $text" else text
  }

  // A prefix-unary value binds tighter than every binary operator; only a postfix position (call
  // name, subscript or member base) needs parentheses around it. Any other compound value is safe
  // unparenthesized only where a whole expression fits.
  private fun needsParentheses(
    read: IASTIdExpression,
    value: IASTExpression,
  ): Boolean {
    val parent = read.parent
    if (value is IASTFunctionCallExpression ||
      parent is IASTEqualsInitializer ||
      parent is IASTExpressionStatement ||
      parent is IASTReturnStatement ||
      (
        parent is IASTUnaryExpression &&
          parent.operator == IASTUnaryExpression.op_bracketedPrimary
      ) ||
      (parent is IASTFunctionCallExpression && parent.functionNameExpression !== read) ||
      (parent is IASTBinaryExpression && parent.operator == IASTBinaryExpression.op_assign)
    ) {
      return false
    }
    if (value is IASTUnaryExpression && !isPostfix(value.operator)) {
      return parent !is IASTUnaryExpression && parent !is IASTBinaryExpression
    }
    return true
  }

  private fun isPostfix(operator: Int): Boolean =
    operator == IASTUnaryExpression.op_postFixIncr || operator == IASTUnaryExpression.op_postFixDecr

  private fun isIncrementOrDecrement(operator: Int): Boolean =
    operator == IASTUnaryExpression.op_prefixIncr ||
      operator == IASTUnaryExpression.op_prefixDecr ||
      isPostfix(operator)

  private fun isAssignment(operator: Int): Boolean =
    when (operator) {
      IASTBinaryExpression.op_assign,
      IASTBinaryExpression.op_multiplyAssign,
      IASTBinaryExpression.op_divideAssign,
      IASTBinaryExpression.op_moduloAssign,
      IASTBinaryExpression.op_plusAssign,
      IASTBinaryExpression.op_minusAssign,
      IASTBinaryExpression.op_shiftLeftAssign,
      IASTBinaryExpression.op_shiftRightAssign,
      IASTBinaryExpression.op_binaryAndAssign,
      IASTBinaryExpression.op_binaryXorAssign,
      IASTBinaryExpression.op_binaryOrAssign,
      -> true
      else -> false
    }
}
