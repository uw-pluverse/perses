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
import org.eclipse.cdt.core.dom.ast.IASTArrayDeclarator
import org.eclipse.cdt.core.dom.ast.IASTArrayModifier
import org.eclipse.cdt.core.dom.ast.IASTArraySubscriptExpression
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTIdExpression
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IArrayType
import org.eclipse.cdt.core.dom.ast.IBasicType
import org.eclipse.cdt.core.dom.ast.IField
import org.eclipse.cdt.core.dom.ast.IFunctionType
import org.eclipse.cdt.core.dom.ast.IParameter
import org.eclipse.cdt.core.dom.ast.IProblemType
import org.eclipse.cdt.core.dom.ast.IType
import org.eclipse.cdt.core.dom.ast.IVariable
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * A translation of CReduce's `ReduceArrayDim` (clang_delta) transformation.
 *
 * It collapses the last two dimensions of a multi-dimensional array into one:
 * ```
 * int a[2][3][4];  ... a[i][j][k] ...
 * ===>
 * int a[2][3 * 4]; ... a[i][3 * j + k] ...
 * ```
 * One variant is produced per multi-dimensional (`>= 2` dims) constant- or incomplete-size array
 * variable. For each, every declaration of the variable has its last `[..]` removed and its
 * second-to-last bracket resized to `last * secondToLast`, and every fully-indexed access folds its
 * last two indices using the second-to-last dimension's size as the stride (matching clang_delta,
 * which computes the result to a constant when both indices are integer literals).
 *
 * Variable-length arrays are skipped (as in clang_delta); struct/union fields and parameters are out
 * of scope. Produced variants need not be valid, since they are filtered downstream by property
 * testing.
 *
 * One intentional divergence from clang_delta: when the second-to-last dimension is incomplete (only
 * the outermost dimension may be, e.g. `int c[][2]`), clang_delta's stride is left uninitialized and
 * it emits an out-of-bounds fold; this port keeps the dimension incomplete (`int c[]`) and folds with
 * the inner size as the stride, a correct row-major flattening. The variant count is unchanged, so
 * the superset property still holds.
 */
class ReduceArrayDimTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  private class ArrayVar {
    val declarators = ArrayList<IASTArrayDeclarator>()
  }

  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    // Collect multi-dimensional array variable declarators, grouped by binding in discovery order.
    val candidates = LinkedHashMap<IVariable, ArrayVar>()
    translationUnit.forEachSimpleDeclaration { declaration ->
      for (declarator in declaration.declarators) {
        if (declarator !is IASTArrayDeclarator || declarator.arrayModifiers.size < 2) continue
        val binding = declarator.name.resolveBinding()
        if (binding is IVariable && binding !is IParameter && binding !is IField) {
          candidates.getOrPut(binding) { ArrayVar() }.declarators.add(declarator)
        }
      }
    }

    val transformations = ImmutableList.builder<Transformation>()
    for ((binding, info) in candidates) {
      buildVariant(translationUnit, binding, info)?.let { transformations.add(it) }
    }
    return transformations.build()
  }

  private fun buildVariant(
    translationUnit: IASTTranslationUnit,
    binding: IVariable,
    info: ArrayVar,
  ): Transformation? {
    val dimensions = arrayDimensions(binding.type) ?: return null
    val lastSize = dimensions[dimensions.size - 1] ?: return null
    val secondToLastSize = dimensions[dimensions.size - 2]
    // The stride used to fold the two indices; for an incomplete second-to-last dimension (only the
    // outermost dimension may be incomplete) fall back to the inner size for a valid row-major fold.
    val stride = secondToLastSize ?: lastSize

    val replacements = ArrayList<SingleTextReplacement>()
    rewriteDeclarations(info, lastSize, secondToLastSize, replacements)
    rewriteAccesses(translationUnit, binding, stride, replacements)
    return multiReplacementOrNull(toDisjointReplacements(replacements))
  }

  /** Removes the last bracket of every declaration and resizes the second-to-last to the product. */
  private fun rewriteDeclarations(
    info: ArrayVar,
    lastSize: Long,
    secondToLastSize: Long?,
    replacements: ArrayList<SingleTextReplacement>,
  ) {
    for (declarator in info.declarators) {
      val modifiers = declarator.arrayModifiers
      if (modifiers.size < 2) continue
      val lastModifier: IASTArrayModifier = modifiers[modifiers.size - 1]
      val secondModifier: IASTArrayModifier = modifiers[modifiers.size - 2]
      deleteNode(lastModifier)?.let { replacements.add(it) }
      if (secondToLastSize != null) {
        val product = (lastSize * secondToLastSize).toString()
        val sizeExpression = secondModifier.constantExpression
        if (sizeExpression != null) {
          replaceNode(sizeExpression, product)?.let { replacements.add(it) }
        }
      }
      // An incomplete second-to-last bracket (`[]`) is kept as-is.
    }
  }

  /** Folds the last two indices of every fully-indexed access of [binding]. */
  private fun rewriteAccesses(
    translationUnit: IASTTranslationUnit,
    binding: IVariable,
    stride: Long,
    replacements: ArrayList<SingleTextReplacement>,
  ) {
    translationUnit.forEachExpression { expression ->
      if (expression !is IASTArraySubscriptExpression) return@forEachExpression
      if (!isFullAccess(unwrapType(expression.expressionType))) return@forEachExpression
      val (base, indices) = baseAndIndices(expression)
      if (indices.size < 2) return@forEachExpression
      val baseBinding = (base as? IASTIdExpression)?.name?.resolveBinding()
      if (baseBinding != binding) return@forEachExpression

      // indices are innermost-written first: indices[0] is the last `[..]`, indices[1] the second.
      val last = indices[0]
      val second = indices[1]

      // Remove the last bracket `[..]` (everything after the array sub-expression of `expression`).
      val arrayLocation = expression.arrayExpression?.fileLocation
      val expressionLocation = expression.fileLocation
      if (arrayLocation != null && expressionLocation != null) {
        val bracketStart = arrayLocation.nodeEnd
        val bracketEnd = expressionLocation.nodeEnd
        deletion(bracketStart, bracketEnd - bracketStart)?.let { replacements.add(it) }
      }
      replaceNode(second, foldedIndex(second, last, stride))?.let { replacements.add(it) }
    }
  }

  /** The folded index text for `[second][last]` with the given [stride] (constant when possible). */
  private fun foldedIndex(
    second: IASTExpression,
    last: IASTExpression,
    stride: Long,
  ): String {
    val secondValue = integerLiteralValue(second)
    val lastValue = integerLiteralValue(last)
    if (secondValue != null && lastValue != null) {
      return (secondValue * stride + lastValue).toString()
    }
    val secondText = second.rawSignature
    val lastText = last.rawSignature
    return when {
      stride == 1L -> "$secondText+$lastText"
      secondValue == 1 -> "$stride+$lastText"
      else -> "($secondText)*$stride+$lastText"
    }
  }

  /** A subscript access decomposed into its base expression and its indices, innermost first. */
  private data class BaseAndIndices(
    val base: IASTExpression,
    val indices: List<IASTExpression>,
  )

  /** Walks a (possibly nested) subscript down to its base, collecting indices innermost-first. */
  private fun baseAndIndices(subscript: IASTArraySubscriptExpression): BaseAndIndices {
    val indices = ArrayList<IASTExpression>()
    var current: IASTExpression = subscript
    while (current is IASTArraySubscriptExpression) {
      (current.argument as? IASTExpression)?.let { indices.add(it) }
      current = unwrapExpression(current.arrayExpression ?: break)
    }
    return BaseAndIndices(current, indices)
  }

  /** Per-dimension sizes from [type] (null where incomplete); null when any dimension is a VLA. */
  private fun arrayDimensions(type: IType?): List<Long?>? {
    val dimensions = ArrayList<Long?>()
    var current = unwrapType(type)
    while (current is IArrayType) {
      if (current.hasSize()) {
        dimensions.add(current.size?.numberValue()?.toLong() ?: return null)
      } else {
        dimensions.add(null)
      }
      current = unwrapType(current.type)
    }
    return if (dimensions.size >= 2) dimensions else null
  }

  /** True for a fully-indexed access (scalar/record/pointer/unknown), false for a partial one. */
  private fun isFullAccess(type: IType?): Boolean =
    when {
      type == null || type is IProblemType -> true
      type is IArrayType || type is IFunctionType -> false
      type is IBasicType -> type.kind != IBasicType.Kind.eVoid
      else -> true
    }
}
