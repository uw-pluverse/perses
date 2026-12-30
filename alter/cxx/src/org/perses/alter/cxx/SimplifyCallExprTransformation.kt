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
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTFunctionCallExpression
import org.eclipse.cdt.core.dom.ast.IASTInitializerClause
import org.eclipse.cdt.core.dom.ast.IASTNode
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IBasicType
import org.eclipse.cdt.core.dom.ast.ICompositeType
import org.eclipse.cdt.core.dom.ast.IType
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * A translation of CReduce's `SimplifyCallExpr` (clang_delta) transformation.
 *
 * It replaces a function call with a comma expression that drops the callee and evaluates a
 * stand-in for each argument: `0` for scalar/pointer arguments, a fresh global temporary for
 * struct/union arguments. A representative return value is appended as the comma expression's last
 * operand -- nothing for a void call, a fresh global temporary for a struct/union call, `0`
 * otherwise. For example `foo(i, p, s)` becomes `(0, 0, tmp, 0)`. A no-argument call is replaced
 * with the empty string. One variant is produced per call.
 *
 * This is the more aggressive sibling of [CallExprToValueTransformation] (which collapses the whole
 * call to a single value). Produced variants need not be valid; they are filtered downstream by
 * property testing.
 */
class SimplifyCallExprTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachExpression { expression ->
      if (expression is IASTFunctionCallExpression) {
        buildReplacement(expression)?.let { transformations.add(it) }
      }
    }
    return transformations.build()
  }

  private fun buildReplacement(call: IASTFunctionCallExpression): Transformation? {
    val arguments = call.arguments
    if (arguments.isEmpty()) {
      // CReduce replaces a no-argument call with the empty string.
      return replaceNode(call, "")
    }

    // Temporaries for struct/union stand-ins are declared just before the enclosing top-level
    // declaration (typically the enclosing function), mirroring CReduce's insertStringBeforeFunc.
    val topLevel = enclosingTopLevelDeclaration(call)
    val replacements = ArrayList<SingleTextReplacement>()
    val tempCounter = intArrayOf(0)

    val commaExpression =
      buildString {
        append('(')
        for (index in arguments.indices) {
          if (index > 0) {
            append(',')
          }
          append(argumentStandIn(arguments[index], topLevel, replacements, tempCounter))
        }
        returnStandIn(call.expressionType, topLevel, replacements, tempCounter)?.let {
          append(',').append(it)
        }
        append(')')
      }

    val replaceCall = replaceNode(call, commaExpression) ?: return null
    replacements.add(replaceCall)
    return multiReplacementOrNull(replacements)
  }

  /** The stand-in for one argument: a fresh temporary for struct/union, `0` otherwise. */
  private fun argumentStandIn(
    argument: IASTInitializerClause,
    topLevel: IASTNode?,
    replacements: MutableList<SingleTextReplacement>,
    tempCounter: IntArray,
  ): String {
    val type = unwrapType((argument as? IASTExpression)?.expressionType)
    return tempOrDefault(type, topLevel, replacements, tempCounter, default = "0")
  }

  /**
   * The appended representative return value: null for a void call (nothing appended), a fresh
   * temporary for struct/union, `0` otherwise.
   */
  private fun returnStandIn(
    returnType: IType?,
    topLevel: IASTNode?,
    replacements: MutableList<SingleTextReplacement>,
    tempCounter: IntArray,
  ): String? {
    val type = unwrapType(returnType)
    if (type is IBasicType && type.kind == IBasicType.Kind.eVoid) {
      return null
    }
    return tempOrDefault(type, topLevel, replacements, tempCounter, default = "0")
  }

  /**
   * For a struct/union [type], introduces a fresh global temporary of that type (inserted before
   * [topLevel]) and returns its name; for anything else returns [default]. Falls back to [default]
   * when the temporary cannot be placed.
   */
  private fun tempOrDefault(
    type: IType?,
    topLevel: IASTNode?,
    replacements: MutableList<SingleTextReplacement>,
    tempCounter: IntArray,
    default: String,
  ): String {
    if (type !is ICompositeType || topLevel == null) {
      return default
    }
    val name = "$TEMP_PREFIX${tempCounter[0]}"
    val declaration =
      insertBeforeNode(topLevel, "${compositeTypeName(type)} $name;\n") ?: return default
    tempCounter[0]++
    replacements.add(declaration)
    return name
  }

  private companion object {
    const val TEMP_PREFIX = "__alter_simplify_call_value_"
  }
}
