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
import org.eclipse.cdt.core.dom.ast.IASTBinaryExpression
import org.eclipse.cdt.core.dom.ast.IASTCastExpression
import org.eclipse.cdt.core.dom.ast.IASTDeclarator
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTLiteralExpression
import org.eclipse.cdt.core.dom.ast.IASTNode
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.eclipse.cdt.core.dom.ast.IParameter
import org.eclipse.cdt.core.dom.ast.IVariable
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * A translation of CReduce's `RemovePointer` (clang_delta) transformation.
 *
 * It reduces the indirection level of a pointer variable by one (`int *p;` becomes `int p;`) when the
 * variable is never referenced or dereferenced except as the non-literal operand of a comparison
 * against an integer literal (`p == 0`). Only the variable's declaration is changed; one `*` is
 * dropped from each of its declarations. One variant is produced per qualifying variable.
 *
 * Parameters and variables with an initializer are out of scope (matching CReduce). Produced variants
 * need not be valid, since they are filtered downstream by property testing.
 */
class RemovePointerTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  private class PointerVar {
    val declarators = ArrayList<IASTDeclarator>()
  }

  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    // Collect pointer-typed, uninitialized, non-parameter variable declarators, grouped by binding
    // in first-discovery order for determinism.
    val candidates = LinkedHashMap<IVariable, PointerVar>()
    translationUnit.forEachSimpleDeclaration { declaration ->
      for (declarator in declaration.declarators) {
        if (declarator.pointerOperators.isNotEmpty() && declarator.initializer == null) {
          val binding = declarator.name.resolveBinding()
          if (binding is IVariable && binding !is IParameter) {
            candidates.getOrPut(binding) { PointerVar() }.declarators.add(declarator)
          }
        }
      }
    }

    val transformations = ImmutableList.builder<Transformation>()
    for ((binding, pointerVar) in candidates) {
      buildReplacement(translationUnit, binding, pointerVar)?.let { transformations.add(it) }
    }
    return transformations.build()
  }

  private fun buildReplacement(
    translationUnit: IASTTranslationUnit,
    binding: IVariable,
    pointerVar: PointerVar,
  ): Transformation? {
    // Every reference must be the non-literal operand of a comparison against an integer literal;
    // otherwise the pointer is used in a way that forbids dropping a level (matching CReduce).
    for (reference in translationUnit.getReferences(binding)) {
      if (!isComparedAgainstLiteral(reference.parent)) {
        return null
      }
    }

    val replacements = ArrayList<SingleTextReplacement>()
    for (declarator in pointerVar.declarators) {
      // Drop one `*` (the one nearest the name) from this declaration.
      removeLastPointerOperator(declarator)?.let { replacements.add(it) }
    }
    return multiReplacementOrNull(replacements)
  }

  /**
   * True when the reference at [referenceParent] (the id expression, modulo enclosing
   * parentheses/casts) is an operand of a comparison whose other operand is an integer literal.
   */
  private fun isComparedAgainstLiteral(referenceParent: IASTNode?): Boolean {
    var current: IASTNode = referenceParent ?: return false
    while (true) {
      val parent = current.parent ?: return false
      when {
        parent is IASTUnaryExpression &&
          parent.operator == IASTUnaryExpression.op_bracketedPrimary -> current = parent
        parent is IASTCastExpression -> current = parent
        parent is IASTBinaryExpression && isComparisonOperator(parent.operator) -> {
          val other = if (parent.operand1 === current) parent.operand2 else parent.operand1
          return isIntegerLiteral(other)
        }
        else -> return false
      }
    }
  }

  private fun isIntegerLiteral(expression: IASTExpression?): Boolean {
    var current: IASTExpression = expression ?: return false
    while (true) {
      current =
        when {
          current is IASTUnaryExpression &&
            current.operator == IASTUnaryExpression.op_bracketedPrimary -> current.operand
          current is IASTCastExpression -> current.operand
          else ->
            return current is IASTLiteralExpression &&
              current.kind == IASTLiteralExpression.lk_integer_constant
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
}
