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
import org.eclipse.cdt.core.dom.ast.IASTDeclarator
import org.eclipse.cdt.core.dom.ast.IASTEqualsInitializer
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTIdExpression
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.eclipse.cdt.core.dom.ast.IParameter
import org.eclipse.cdt.core.dom.ast.IVariable
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * A translation of CReduce's `ReducePointerPairs` (clang_delta) transformation.
 *
 * CReduce targets the pattern `int **p1; int ***p2 = &p1;` where `p2` holds the address of another
 * pointer `p1`, and reduces the indirection level of *both* by one (`int *p1; int **p2 = &p1;`).
 * CReduce additionally requires that `p1` and `p2` be used only as the two operands of comparisons
 * against each other (`p2 == &p1`); this port intentionally drops that use-restriction analysis. Per
 * the superset directive (§0), over-generating variants for pairs CReduce would reject is acceptable
 * — invalid variants are filtered downstream by property testing — while never missing a pair CReduce
 * would accept.
 *
 * A pair `(p2, p1)` is formed when a pointer variable `p2` is initialized with, or assigned, `&p1`
 * where `p1` is itself a pointer variable. One variant is produced per pair: it drops one `*` from
 * every declarator of `p2` and of `p1`. Parameters are out of scope, matching CReduce.
 */
class ReducePointerPairsTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    // Collect every pointer variable's declarators, grouped by binding in discovery order so a pair
    // can drop a `*` from each declaration of both members.
    val declaratorsByBinding = LinkedHashMap<IVariable, ArrayList<IASTDeclarator>>()
    translationUnit.forEachSimpleDeclaration { declaration ->
      for (declarator in declaration.declarators) {
        if (declarator.pointerOperators.isEmpty()) continue
        val binding = declarator.name.resolveBinding()
        if (binding is IVariable && binding !is IParameter) {
          declaratorsByBinding.getOrPut(binding) { ArrayList() }.add(declarator)
        }
      }
    }

    // Discover pairs (p2 -> p1) from `&p1` initializers and assignments, in discovery order. Keep the
    // first pairing for each p2, matching CReduce's `if (!ValidPointerPairs[VD])` guard.
    val pairs = LinkedHashMap<IVariable, IVariable>()

    fun recordPair(
      target: IVariable?,
      addressOf: IASTExpression?,
    ) {
      if (target == null || target !in declaratorsByBinding || target in pairs) return
      val paired = pointerVarOfAddressOf(addressOf) ?: return
      if (paired !in declaratorsByBinding) return
      pairs[target] = paired
    }

    translationUnit.forEachSimpleDeclaration { declaration ->
      for (declarator in declaration.declarators) {
        val initializer = declarator.initializer
        if (initializer is IASTEqualsInitializer) {
          val target = declarator.name.resolveBinding() as? IVariable
          recordPair(target, initializer.initializerClause as? IASTExpression)
        }
      }
    }
    translationUnit.forEachExpression { expression ->
      if (expression is IASTBinaryExpression &&
        expression.operator == IASTBinaryExpression.op_assign
      ) {
        val target =
          (expression.operand1 as? IASTIdExpression)?.name?.resolveBinding() as? IVariable
        recordPair(target, expression.operand2)
      }
    }

    val transformations = ImmutableList.builder<Transformation>()
    for ((target, paired) in pairs) {
      val replacements = ArrayList<SingleTextReplacement>()
      for (declarator in declaratorsByBinding.getValue(target)) {
        removeLastPointerOperator(declarator)?.let { replacements.add(it) }
      }
      for (declarator in declaratorsByBinding.getValue(paired)) {
        removeLastPointerOperator(declarator)?.let { replacements.add(it) }
      }
      multiReplacementOrNull(replacements)?.let { transformations.add(it) }
    }
    return transformations.build()
  }

  /** If [expression] is `&v` for a pointer variable `v` (modulo parens/casts), returns `v`. */
  private fun pointerVarOfAddressOf(expression: IASTExpression?): IVariable? {
    val unwrapped = unwrapExpression(expression ?: return null)
    if (unwrapped !is IASTUnaryExpression || unwrapped.operator != IASTUnaryExpression.op_amper) {
      return null
    }
    val operand = unwrapExpression(unwrapped.operand) as? IASTIdExpression ?: return null
    val binding = operand.name.resolveBinding()
    return if (binding is IVariable && binding !is IParameter) binding else null
  }
}
