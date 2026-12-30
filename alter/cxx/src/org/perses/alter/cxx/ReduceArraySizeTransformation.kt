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
import org.eclipse.cdt.core.dom.ast.IASTArraySubscriptExpression
import org.eclipse.cdt.core.dom.ast.IASTEqualsInitializer
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTIdExpression
import org.eclipse.cdt.core.dom.ast.IASTInitializerList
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
 * A translation of CReduce's `ReduceArraySize` (clang_delta) transformation.
 *
 * It shrinks a constant-size array dimension to the maximum index used to access it: `int a[10]` with
 * accesses up to `a[2]` becomes `int a[3]`. Each constant-size dimension of a multi-dimensional array
 * is handled independently (one variant per reducible dimension); a dimension reached only by a
 * non-constant index is left alone.
 *
 * Produced variants need not be valid (a missed access shrinks the array past it), since they are
 * filtered downstream by property testing.
 */
class ReduceArraySizeTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  private class Dimension(
    val originalSize: Long,
  ) {
    var maxIndex = 0
    var reducible = true
  }

  private class ArrayVar {
    val declarators = ArrayList<IASTArrayDeclarator>()
    val dimensions = ArrayList<Dimension?>()
  }

  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    // Pass 1: collect array variables (grouped by binding) and their known-size dimensions. Sizes are
    // read from the variable's type (so an inferred `int a[] = {...}` size is handled too).
    val arrays = LinkedHashMap<IVariable, ArrayVar>()
    translationUnit.forEachSimpleDeclaration { declaration ->
      for (declarator in declaration.declarators) {
        if (declarator is IASTArrayDeclarator) {
          val binding = declarator.name.resolveBinding()
          if (binding is IVariable && binding !is IParameter && binding !is IField) {
            val info = arrays.getOrPut(binding) { ArrayVar() }
            info.declarators.add(declarator)
            if (info.dimensions.isEmpty()) {
              info.dimensions.addAll(dimensionSizes(binding.type, declarator.arrayModifiers.size))
              if (info.dimensions.firstOrNull() == null) {
                inferredOutermostSize(declarator)?.let { info.dimensions[0] = Dimension(it) }
              }
            }
          }
        }
      }
    }

    // Pass 2: for each full (scalar/record) access, update the per-dimension maximum index.
    translationUnit.forEachExpression { expression ->
      if (expression is IASTArraySubscriptExpression && isFullAccess(expression.expressionType)) {
        recordAccess(expression, arrays)
      }
    }

    // Pass 3: emit one variant per reducible dimension whose size can shrink.
    val transformations = ImmutableList.builder<Transformation>()
    for (info in arrays.values) {
      for (dimensionIndex in info.dimensions.indices) {
        val dimension = info.dimensions[dimensionIndex] ?: continue
        if (!dimension.reducible) {
          continue
        }
        val newSize = dimension.maxIndex + 1
        if (newSize.toLong() >= dimension.originalSize) {
          continue
        }
        buildResize(info, dimensionIndex, newSize)?.let { transformations.add(it) }
      }
    }
    return transformations.build()
  }

  private fun recordAccess(
    subscript: IASTArraySubscriptExpression,
    arrays: Map<IVariable, ArrayVar>,
  ) {
    // Collect the chain's indices outermost-to-innermost, then the base expression.
    val indices = ArrayList<IASTExpression?>()
    var node: IASTExpression = subscript
    while (node is IASTArraySubscriptExpression) {
      indices.add(node.argument as? IASTExpression)
      node = unwrapExpression(node.arrayExpression)
    }
    val base = node as? IASTIdExpression ?: return
    val binding = base.name.resolveBinding() as? IVariable ?: return
    val info = arrays[binding] ?: return

    // indices reversed is dimension order (dimension 0 first).
    val byDimension = indices.asReversed()
    for (dimensionIndex in byDimension.indices) {
      if (dimensionIndex >= info.dimensions.size) {
        break
      }
      val dimension = info.dimensions[dimensionIndex] ?: continue
      if (!dimension.reducible) {
        continue
      }
      val value = integerLiteralValue(byDimension[dimensionIndex])
      if (value == null) {
        dimension.reducible = false
      } else if (value > dimension.maxIndex) {
        dimension.maxIndex = value
      }
    }
  }

  /** Per-dimension sizes (up to [modifierCount]) read from [type]; null where the size is unknown. */
  private fun dimensionSizes(
    type: IType?,
    modifierCount: Int,
  ): List<Dimension?> {
    val dimensions = ArrayList<Dimension?>()
    var current = unwrapType(type)
    while (dimensions.size < modifierCount) {
      val arrayType = current as? IArrayType ?: break
      val size = if (arrayType.hasSize()) arrayType.size?.numberValue()?.toLong() else null
      dimensions.add(size?.let { Dimension(it) })
      current = unwrapType(arrayType.type)
    }
    // Pad with nulls if the type has fewer array layers than source modifiers (e.g. typedefs).
    while (dimensions.size < modifierCount) {
      dimensions.add(null)
    }
    return dimensions
  }

  /**
   * The size of an outermost `[]` dimension that its initializer determines. CDT's C front end leaves
   * such an array type without a size (its C++ front end infers it), so it is read off the
   * initializer here: the element count of `{...}`, or the array type of a string literal.
   */
  private fun inferredOutermostSize(declarator: IASTArrayDeclarator): Long? {
    if (declarator.arrayModifiers.firstOrNull()?.constantExpression != null) {
      return null
    }
    val initializer = declarator.initializer as? IASTEqualsInitializer
    return when (val clause = initializer?.initializerClause) {
      is IASTInitializerList -> clause.clauses.size.toLong()
      is IASTExpression -> {
        val type = unwrapType(clause.expressionType) as? IArrayType
        if (type != null && type.hasSize()) type.size?.numberValue()?.toLong() else null
      }
      else -> null
    }
  }

  private fun buildResize(
    info: ArrayVar,
    dimensionIndex: Int,
    newSize: Int,
  ): Transformation? {
    val replacements = ArrayList<SingleTextReplacement>()
    for (declarator in info.declarators) {
      val modifiers = declarator.arrayModifiers
      if (dimensionIndex >= modifiers.size) {
        continue
      }
      val modifier = modifiers[dimensionIndex]
      val sizeExpression = modifier.constantExpression
      if (sizeExpression != null) {
        // `[N]` -> `[newSize]`.
        replaceNode(sizeExpression, newSize.toString())?.let { replacements.add(it) }
      } else {
        // Inferred-size `[]` -> `[newSize]`: insert right after the `[`.
        modifier.fileLocation?.let { location ->
          replacements.add(SingleTextReplacement(location.nodeOffset + 1, 0, newSize.toString()))
        }
      }
    }
    return multiReplacementOrNull(replacements)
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
