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
import org.eclipse.cdt.core.dom.ast.ASTTypeUtil
import org.eclipse.cdt.core.dom.ast.IASTArraySubscriptExpression
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTIdExpression
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IArrayType
import org.eclipse.cdt.core.dom.ast.IBasicType
import org.eclipse.cdt.core.dom.ast.IEnumeration
import org.eclipse.cdt.core.dom.ast.IPointerType
import org.eclipse.cdt.core.dom.ast.IProblemType
import org.eclipse.cdt.core.dom.ast.IType
import org.eclipse.cdt.core.dom.ast.IVariable
import org.perses.alter.Transformation

/**
 * A translation of CReduce's `ReplaceArrayAccessWithIndex` (clang_delta) transformation.
 *
 * It replaces an access to a one-dimensional scalar array with the index expression itself, cast to
 * the element type: `a[i]` becomes `(int)(i)`. The base must be a plain variable of one-dimensional
 * array-of-scalar type. One variant is produced per such access.
 *
 * Produced variants need not be valid, since they are filtered downstream by property testing.
 */
class ReplaceArrayAccessWithIndexTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachExpression { expression ->
      if (expression is IASTArraySubscriptExpression && isOneDimensionalScalarArray(expression)) {
        buildReplacement(expression)?.let { transformations.add(it) }
      }
    }
    return transformations.build()
  }

  private fun isOneDimensionalScalarArray(subscript: IASTArraySubscriptExpression): Boolean {
    val arrayExpression = subscript.arrayExpression ?: return false
    val base = unwrapExpression(arrayExpression)
    if (base !is IASTIdExpression) {
      return false
    }
    val binding = base.name.resolveBinding() as? IVariable ?: return false
    val arrayType = unwrapType(binding.type) as? IArrayType ?: return false
    return isScalar(unwrapType(arrayType.type))
  }

  private fun buildReplacement(subscript: IASTArraySubscriptExpression): Transformation? {
    val index = subscript.argument as? IASTExpression ?: return null
    val indexText = index.rawSignature
    val accessType = unwrapType(subscript.expressionType)
    val replacement =
      if (accessType != null && accessType !is IProblemType) {
        "(${ASTTypeUtil.getType(accessType)})($indexText)"
      } else {
        indexText
      }
    return replaceNode(subscript, replacement)
  }

  private fun isScalar(type: IType?): Boolean =
    when (type) {
      is IBasicType -> type.kind != IBasicType.Kind.eVoid
      is IPointerType -> true
      is IEnumeration -> true
      else -> false
    }
}
