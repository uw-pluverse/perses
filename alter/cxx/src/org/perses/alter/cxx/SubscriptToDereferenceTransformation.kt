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
import org.eclipse.cdt.core.dom.ast.IASTArraySubscriptExpression
import org.eclipse.cdt.core.dom.ast.IASTBinaryExpression
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTFieldReference
import org.eclipse.cdt.core.dom.ast.IASTFunctionCallExpression
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.perses.alter.Transformation

/**
 * Rewrites an access to the first element of an array or pointer to a dereference: `a[0]` becomes
 * `*a`, two tokens shorter, and `a[0].f` becomes `a->f`, three tokens shorter. One variant per access.
 *
 * An access that would need parentheses, as in `(*a)[i]` or `(*a)++`, is left alone, as the program
 * would not get shorter. The meaning is the same. CReduce has no counterpart.
 */
class SubscriptToDereferenceTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachExpression { expression ->
      if (expression is IASTArraySubscriptExpression) {
        buildRewrite(expression)?.let { transformations.add(it) }
      }
    }
    return transformations.build()
  }

  private fun buildRewrite(access: IASTArraySubscriptExpression): Transformation? {
    if (integerLiteralValue(access.argument as? IASTExpression) != 0) {
      return null
    }
    val pointer = access.arrayExpression?.rawSignature ?: return null
    val parent = access.parent
    return when {
      parent is IASTFieldReference && !parent.isPointerDereference ->
        replaceNode(parent, "$pointer->${parent.fieldName.rawSignature}")
      isOperandOfPostfixOperator(access) -> null
      // Without the space, `b/a[0]` would become `b/*a`, which starts a comment.
      parent is IASTBinaryExpression && parent.operator == IASTBinaryExpression.op_divide ->
        replaceNode(access, " *$pointer")
      else -> replaceNode(access, "*$pointer")
    }
  }

  private fun isOperandOfPostfixOperator(access: IASTArraySubscriptExpression): Boolean =
    when (val parent = access.parent) {
      is IASTFieldReference -> true
      is IASTArraySubscriptExpression -> parent.arrayExpression === access
      is IASTFunctionCallExpression -> parent.functionNameExpression === access
      is IASTUnaryExpression ->
        parent.operator == IASTUnaryExpression.op_postFixIncr ||
          parent.operator == IASTUnaryExpression.op_postFixDecr
      else -> false
    }
}
