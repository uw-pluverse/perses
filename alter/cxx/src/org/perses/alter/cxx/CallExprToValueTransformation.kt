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
import org.eclipse.cdt.core.dom.ast.IASTFunctionCallExpression
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.ICompositeType
import org.perses.alter.MultiTextReplacement
import org.perses.alter.Transformation

/**
 * A translation of CReduce's `CallExprToValue` (clang_delta) transformation.
 *
 * It replaces a function call expression with a value, one variant per call. An integer/pointer
 * (or otherwise scalar/void/unresolved) call is replaced with `0`. A struct/union call has no scalar
 * literal, so -- like CReduce -- a fresh temporary variable of the call's type is introduced as a
 * global and used in its place. The result need not be valid, since variants are filtered by
 * property testing.
 */
class CallExprToValueTransformation(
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
    val type = unwrapType(call.expressionType)
    if (type is ICompositeType) {
      // struct/union: no scalar literal works, so introduce a fresh global temporary of the call's
      // type and use it. Fall back to `0` only if the temp cannot be placed.
      val topLevel = enclosingTopLevelDeclaration(call)
      if (topLevel != null) {
        val useTemp = replaceNode(call, TEMP_NAME) ?: return null
        val declareTemp =
          insertBeforeNode(topLevel, "${compositeTypeName(type)} $TEMP_NAME;\n") ?: return null
        return MultiTextReplacement(ImmutableList.of(declareTemp, useTemp))
      }
    }
    return replaceNode(call, "0")
  }

  private companion object {
    const val TEMP_NAME = "__alter_call_value"
  }
}
