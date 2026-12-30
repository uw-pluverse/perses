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
import org.eclipse.cdt.core.dom.ast.IASTBinaryExpression
import org.eclipse.cdt.core.dom.ast.IASTExpressionStatement
import org.eclipse.cdt.core.dom.ast.IASTForStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.perses.alter.MultiTextReplacement
import org.perses.alter.Transformation

/**
 * A translation of CReduce's `LiftAssignmentExpr` (clang_delta) transformation.
 *
 * It lifts an assignment expression that is nested inside another expression out into its own
 * statement, leaving its left-hand side behind. For example `if (x = y) { ... }` becomes
 * `x = y; if (x) { ... }`, and `foo(a += b)` becomes `a += b; foo(a)`. One variant is produced per
 * such assignment.
 *
 * CReduce targets specific positions (if/while/do guards, for headers, call arguments); this port is
 * broader -- it lifts any assignment that is not already a top-level statement in a block -- which is
 * a conceptual superset. Produced variants need not be valid, since they are filtered downstream by
 * property testing.
 */
class LiftAssignmentExprTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachExpression { expression ->
      if (expression is IASTBinaryExpression &&
        isAssignmentOperator(expression.operator) &&
        isLiftable(expression)
      ) {
        buildReplacement(expression)?.let { transformations.add(it) }
      }
    }
    return transformations.build()
  }

  /**
   * True when [assignment] is a sub-expression worth lifting. An assignment that already is the whole
   * expression of a statement is not lifted (it is already a statement) -- except a `for` initializer,
   * which CReduce does lift out (`for (x = 0; ...)` -> `x = 0; for (x; ...)`).
   */
  private fun isLiftable(assignment: IASTBinaryExpression): Boolean {
    val parent = assignment.parent
    if (parent !is IASTExpressionStatement) {
      return true
    }
    val forStatement = parent.parent as? IASTForStatement ?: return false
    return forStatement.initializerStatement === parent
  }

  private fun buildReplacement(assignment: IASTBinaryExpression): Transformation? {
    val hoistTarget = enclosingBlockStatement(assignment) ?: return null
    val lhsText = assignment.operand1.rawSignature

    // Hoist the assignment before the enclosing block statement (listed first so it sorts ahead of
    // the in-place replacement when offsets coincide), and leave the LHS where the assignment was.
    val hoist = insertBeforeNode(hoistTarget, "${assignment.rawSignature}; ") ?: return null
    val replaceWithLhs = replaceNode(assignment, lhsText) ?: return null
    return MultiTextReplacement(ImmutableList.of(hoist, replaceWithLhs))
  }

  private fun isAssignmentOperator(operator: Int): Boolean =
    operator in IASTBinaryExpression.op_assign..IASTBinaryExpression.op_binaryOrAssign
}
