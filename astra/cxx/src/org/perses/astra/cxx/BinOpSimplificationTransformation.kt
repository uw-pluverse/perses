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
import org.eclipse.cdt.core.dom.ast.IASTBinaryExpression
import org.eclipse.cdt.core.dom.ast.IASTCastExpression
import org.eclipse.cdt.core.dom.ast.IASTExpressionList
import org.eclipse.cdt.core.dom.ast.IASTNode
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.eclipse.cdt.core.dom.ast.IProblemType
import org.perses.astra.MultiTextReplacement
import org.perses.astra.Transformation

/**
 * A translation of CReduce's `BinOpSimplification` (clang_delta) transformation.
 *
 * It lifts a nested binary sub-expression into a fresh temporary: `x = a + (b + c)` becomes
 * `T tmp = b + c; x = a + tmp`. A binary expression qualifies when it is an operand of another
 * binary operator that is not a plain assignment (so the direct right-hand side of `x = ...` is not
 * itself lifted, but a sub-expression nested deeper is). One variant is produced per such
 * sub-expression.
 *
 * The temporary is declared and initialized just before the enclosing statement; produced variants
 * need not be valid, since they are filtered downstream by property testing.
 */
class BinOpSimplificationTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachExpression { expression ->
      if (expression is IASTBinaryExpression && isLiftableOperand(expression)) {
        buildReplacement(expression)?.let { transformations.add(it) }
      }
    }
    return transformations.build()
  }

  /**
   * True when [binop] is an operand (modulo enclosing parentheses/casts) of another binary operator
   * that is not a plain assignment. This mirrors CReduce, which only descends into the RHS of a plain
   * assignment (so its direct RHS is never lifted) but lifts operands of every other binary operator.
   *
   * CReduce/Clang model a comma expression as a binary operator too, so an operand of a comma is also
   * liftable. CDT instead models a comma as a flat [IASTExpressionList], so we accept that as a parent
   * as well. (One thing remains out of reach: Clang can lift a *sub-comma* of `(a, b, c)` -- e.g.
   * `(a, b)` -- as a unit, but CDT has no nested-comma node for it; that simplification is covered by
   * [SimplifyCommaExprTransformation] instead.)
   */
  private fun isLiftableOperand(binop: IASTBinaryExpression): Boolean {
    var current: IASTNode = binop
    while (true) {
      val parent = current.parent ?: return false
      when {
        parent is IASTUnaryExpression &&
          parent.operator == IASTUnaryExpression.op_bracketedPrimary -> current = parent
        parent is IASTCastExpression -> current = parent
        parent is IASTExpressionList -> return true
        else ->
          return parent is IASTBinaryExpression &&
            parent.operator != IASTBinaryExpression.op_assign
      }
    }
  }

  private fun buildReplacement(binop: IASTBinaryExpression): Transformation? {
    val hoistTarget = enclosingBlockStatement(binop) ?: return null
    val type = binop.expressionType
    val typeString = if (type != null && type !is IProblemType) ASTTypeUtil.getType(type) else "int"

    val declaration =
      insertBeforeNode(hoistTarget, "$typeString $TEMP_NAME = ${binop.rawSignature}; ")
        ?: return null
    val useTemp = replaceNode(binop, TEMP_NAME) ?: return null
    return MultiTextReplacement(ImmutableList.of(declaration, useTemp))
  }

  private companion object {
    const val TEMP_NAME = "__astra_binop_value"
  }
}
