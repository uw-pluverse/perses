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
import org.eclipse.cdt.core.dom.ast.IASTCastExpression
import org.eclipse.cdt.core.dom.ast.IASTFunctionCallExpression
import org.eclipse.cdt.core.dom.ast.IASTIdExpression
import org.eclipse.cdt.core.dom.ast.IASTNode
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.eclipse.cdt.core.dom.ast.IBasicType
import org.eclipse.cdt.core.dom.ast.IEnumeration
import org.eclipse.cdt.core.dom.ast.IFunction
import org.eclipse.cdt.core.dom.ast.IPointerType
import org.eclipse.cdt.core.dom.ast.IProblemType
import org.eclipse.cdt.core.dom.ast.IType
import org.perses.alter.Transformation

/**
 * A translation of CReduce's `RemoveAddrTaken` (clang_delta) transformation.
 *
 * It removes an address-of operator (`&E` becomes `E`) when removing it is plausibly harmless:
 *  - the operand is a pointer (`&p` where `p` is a pointer), or
 *  - the operand is an integer and the `&E` is an operand of a comparison, or
 *  - the `&E` is an argument of a call to a no-parameter function.
 *
 * One variant is produced per qualifying operator. Following the porting guidelines, the type
 * filters are soft: an unresolved operand type is treated as matching, so an opportunity is never
 * dropped on analysis failure. Produced variants need not be valid.
 */
class RemoveAddrTakenTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachExpression { expression ->
      if (expression is IASTUnaryExpression &&
        expression.operator == IASTUnaryExpression.op_amper &&
        qualifies(expression)
      ) {
        // Delete the leading `&` (everything up to the operand).
        val operandOffset = expression.operand?.fileLocation?.nodeOffset
        val start = expression.fileLocation?.nodeOffset
        if (operandOffset != null && start != null && operandOffset > start) {
          deletion(start, operandOffset - start)?.let { transformations.add(it) }
        }
      }
    }
    return transformations.build()
  }

  private fun qualifies(addrOf: IASTUnaryExpression): Boolean {
    val operandType = unwrapType(addrOf.operand?.expressionType)
    // (1) operand is a pointer.
    if (!isResolved(operandType) || operandType is IPointerType) {
      return true
    }
    // (2) operand is an integer and the `&E` is an operand of a comparison.
    if (isIntegerLike(operandType) && isComparisonOperand(addrOf)) {
      return true
    }
    // (3) the `&E` is an argument of a call to a no-parameter function.
    return isArgumentOfNoParamCall(addrOf)
  }

  /** Mirrors Clang's `isIntegerType()`: every integral basic type plus enumerations. */
  private fun isIntegerLike(type: IType?): Boolean =
    when (type) {
      is IEnumeration -> true
      is IBasicType ->
        when (type.kind) {
          IBasicType.Kind.eInt, IBasicType.Kind.eInt128, IBasicType.Kind.eChar,
          IBasicType.Kind.eChar8, IBasicType.Kind.eChar16, IBasicType.Kind.eChar32,
          IBasicType.Kind.eWChar, IBasicType.Kind.eBoolean,
          -> true
          else -> false
        }
      else -> false
    }

  /** True when [node] (modulo enclosing parentheses/casts) is an operand of a comparison operator. */
  private fun isComparisonOperand(node: IASTNode): Boolean {
    val parent = skipParensAndCastsUpward(node)
    return parent is IASTBinaryExpression && isComparisonOperator(parent.operator)
  }

  /** True when [node] (modulo enclosing parentheses/casts) is an argument of a no-parameter call. */
  private fun isArgumentOfNoParamCall(node: IASTNode): Boolean {
    val parent = skipParensAndCastsUpward(node)
    if (parent !is IASTFunctionCallExpression) {
      return false
    }
    // Unresolved callee signature -> treat as matching (soft filter).
    val function = functionBinding(parent) ?: return true
    return function.parameters.isEmpty()
  }

  private fun functionBinding(call: IASTFunctionCallExpression): IFunction? {
    val idExpression = call.functionNameExpression as? IASTIdExpression ?: return null
    return idExpression.name.resolveBinding() as? IFunction
  }

  private fun skipParensAndCastsUpward(node: IASTNode): IASTNode? {
    var current: IASTNode = node
    while (true) {
      val parent = current.parent ?: return null
      when {
        parent is IASTUnaryExpression &&
          parent.operator == IASTUnaryExpression.op_bracketedPrimary -> current = parent
        parent is IASTCastExpression -> current = parent
        else -> return parent
      }
    }
  }

  private fun isComparisonOperator(operator: Int): Boolean =
    operator == IASTBinaryExpression.op_lessThan ||
      operator == IASTBinaryExpression.op_greaterThan ||
      operator == IASTBinaryExpression.op_lessEqual ||
      operator == IASTBinaryExpression.op_greaterEqual ||
      operator == IASTBinaryExpression.op_equals ||
      operator == IASTBinaryExpression.op_notequals

  private fun isResolved(type: IType?): Boolean = type != null && type !is IProblemType
}
