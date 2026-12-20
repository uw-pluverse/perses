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
import org.eclipse.cdt.core.dom.ast.IASTArraySubscriptExpression
import org.eclipse.cdt.core.dom.ast.IASTBinaryExpression
import org.eclipse.cdt.core.dom.ast.IASTCastExpression
import org.eclipse.cdt.core.dom.ast.IASTConditionalExpression
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTFieldReference
import org.eclipse.cdt.core.dom.ast.IASTFunctionCallExpression
import org.eclipse.cdt.core.dom.ast.IASTFunctionDefinition
import org.eclipse.cdt.core.dom.ast.IASTIdExpression
import org.eclipse.cdt.core.dom.ast.IASTLiteralExpression
import org.eclipse.cdt.core.dom.ast.IASTReturnStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.eclipse.cdt.core.dom.ast.IBasicType
import org.eclipse.cdt.core.dom.ast.IFunction
import org.eclipse.cdt.core.dom.ast.IParameter
import org.eclipse.cdt.core.dom.ast.IProblemBinding
import org.eclipse.cdt.core.dom.ast.IVariable
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * A translation of CReduce's `ReplaceCallExpr` (clang_delta `replace-callexpr`).
 *
 * It replaces a call `f(args)` with one of the callee's `return <expr>;` expressions, substituting
 * each reference to a parameter by the corresponding argument. The pass fires only when every leaf of
 * the return expression is a *global variable*, a *parameter*, or a *constant* (so the expression
 * still makes sense at the call site once parameters are substituted). For example, given
 * `int add(int a, int b) { return a + b; }`, the call `add(x, 1)` becomes `((x) + (1))`. If a callee
 * has several qualifying return statements, each is exercised as a separate variant for each call to
 * that callee.
 *
 * As CReduce notes, this is unsound (side effects of the callee on globals/parameters are dropped);
 * per the //astra prime directive that is fine — every variant is filtered downstream and need not be
 * valid.
 *
 * Intentional divergences from clang_delta, harmless under the prime directive (only the variant count
 * is compared, exact=False):
 * - **No code-bloat heuristic.** clang_delta skips a replacement whose substituted expression is much
 *   larger than the original call (`hasBadEffect`); this port omits that filter, so it may emit
 *   additional variants — never fewer.
 * - **No parameter cast.** clang_delta inserts a `(ParmType)` cast when the argument type differs from
 *   the parameter type; this port substitutes the parenthesized argument text directly.
 * - Any unresolved binding in the return expression defaults to *accepting* it (collect), so an
 *   opportunity is never dropped on analysis failure.
 *
 * Out of scope (mirroring the C focus): builtin/indirect callees with no resolvable function binding,
 * and C++-only return-expression forms.
 */
class ReplaceCallExprTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    // Each function's qualifying return statements, in discovery order.
    val functionReturns = LinkedHashMap<IFunction, MutableList<IASTReturnStatement>>()
    translationUnit.forEachDeclaration { declaration ->
      if (declaration is IASTFunctionDefinition) {
        val function = declaration.declarator.name.resolveBinding() as? IFunction
        val body = declaration.body
        if (function != null && body != null) {
          body.forEachStatement { statement ->
            if (statement is IASTReturnStatement) {
              val value = statement.returnValue
              if (value != null && !isVoidType(value) && isReplaceableReturnExpr(value)) {
                functionReturns.getOrPut(function) { ArrayList() }.add(statement)
              }
            }
          }
        }
      }
    }

    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachExpression { expression ->
      if (expression is IASTFunctionCallExpression && !isVoidType(expression)) {
        val callee =
          (expression.functionNameExpression as? IASTIdExpression)
            ?.name
            ?.resolveBinding() as? IFunction
        val returns = callee?.let { functionReturns[it] }
        if (callee != null && returns != null) {
          for (returnStatement in returns) {
            buildReplacement(expression, returnStatement, callee)?.let { transformations.add(it) }
          }
        }
      }
    }
    return transformations.build()
  }

  /**
   * Builds the variant replacing [call] with [callee]'s [returnStatement] expression, substituting
   * parameter references with the call's matching arguments. Returns null when a referenced parameter
   * has no matching argument (CReduce's unmatched-parameter skip) or a needed location is missing.
   */
  private fun buildReplacement(
    call: IASTFunctionCallExpression,
    returnStatement: IASTReturnStatement,
    callee: IFunction,
  ): Transformation? {
    val returnValue = returnStatement.returnValue ?: return null
    val returnLocation = returnValue.fileLocation ?: return null
    val parameters = callee.parameters
    val arguments = call.arguments

    // Parameter-reference substitutions, expressed as offsets relative to the return expression.
    val splices = ArrayList<SingleTextReplacement>()
    var unmatched = false
    returnValue.forEachExpression { inner ->
      if (inner is IASTIdExpression) {
        val binding = inner.name.resolveBinding()
        if (binding is IParameter) {
          val index = parameters.indexOfFirst { it.name == binding.name }
          if (index in arguments.indices) {
            val location = inner.fileLocation
            if (location != null) {
              splices.add(
                SingleTextReplacement(
                  offset = location.nodeOffset - returnLocation.nodeOffset,
                  length = location.nodeLength,
                  replacement = "(${arguments[index].rawSignature})",
                ),
              )
            }
          } else if (index >= 0) {
            // Referenced parameter has no matching argument: CReduce skips this instance.
            unmatched = true
          }
        }
      }
    }
    if (unmatched) {
      return null
    }

    return replaceNode(call, "(${applyTextSplices(returnValue.rawSignature, splices)})")
  }

  /**
   * True when every leaf of [expression] is a constant, a global variable, or a parameter (mirroring
   * CReduce's `isValidExpr`): so the expression is meaningful at a call site after parameters are
   * substituted. A local variable, a function reference, or a call makes it non-replaceable.
   */
  private fun isReplaceableReturnExpr(expression: IASTExpression): Boolean =
    when (expression) {
      is IASTLiteralExpression -> true
      is IASTIdExpression -> isReplaceableIdReference(expression)
      // Covers parentheses (op_bracketedPrimary), unary operators, address-of, sizeof-of-expression.
      is IASTUnaryExpression -> isReplaceableReturnExpr(expression.operand)
      is IASTCastExpression -> isReplaceableReturnExpr(expression.operand)
      is IASTBinaryExpression ->
        isReplaceableReturnExpr(expression.operand1) && isReplaceableReturnExpr(expression.operand2)
      is IASTConditionalExpression ->
        isReplaceableReturnExpr(expression.logicalConditionExpression) &&
          isReplaceableReturnExpr(expression.positiveResultExpression) &&
          isReplaceableReturnExpr(expression.negativeResultExpression)
      is IASTFieldReference -> isReplaceableReturnExpr(expression.fieldOwner)
      is IASTArraySubscriptExpression -> {
        val index = expression.argument as? IASTExpression
        index != null &&
          isReplaceableReturnExpr(expression.arrayExpression) &&
          isReplaceableReturnExpr(index)
      }
      else -> false
    }

  /** True when an identifier reference is a parameter, a global variable, or unresolved. */
  private fun isReplaceableIdReference(idExpression: IASTIdExpression): Boolean =
    when (val binding = idExpression.name.resolveBinding()) {
      is IParameter -> true
      is IFunction -> false
      is IVariable -> binding.owner !is IFunction // global storage; a local variable is not allowed
      // Unresolved (or any other shape): collect rather than risk missing an opportunity.
      is IProblemBinding, null -> true
      else -> false
    }

  /** True only when [expression]'s type is confidently `void` (so the call yields no value). */
  private fun isVoidType(expression: IASTExpression): Boolean {
    val type = unwrapType(expression.expressionType)
    return type is IBasicType && type.kind == IBasicType.Kind.eVoid
  }
}
