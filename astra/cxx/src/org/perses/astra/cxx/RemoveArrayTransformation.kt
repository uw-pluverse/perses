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
import org.eclipse.cdt.core.dom.ast.IASTArrayDeclarator
import org.eclipse.cdt.core.dom.ast.IASTArraySubscriptExpression
import org.eclipse.cdt.core.dom.ast.IASTCastExpression
import org.eclipse.cdt.core.dom.ast.IASTNode
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.eclipse.cdt.core.dom.ast.IVariable
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * A translation of CReduce's `RemoveArray` (clang_delta) transformation.
 *
 * It turns a one-dimensional array variable into a scalar: `int a[10];` becomes `int a;`, and every
 * subscript `a[i]` becomes `a`. A variable qualifies when it is a 1-D array with no initializer and
 * is referenced only as the base of a subscript (never bare). All of a variable's declarations and
 * subscripts are bundled into a single variant; one variant is produced per array variable.
 *
 * Produced variants need not be valid (the dropped index may have side effects), since they are
 * filtered downstream by property testing.
 */
class RemoveArrayTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  private class ArrayVar {
    val declarators = ArrayList<IASTArrayDeclarator>()
  }

  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    // Collect candidate 1-D, uninitialized array declarators, grouped by variable binding (in
    // first-discovery order for determinism).
    val candidates = LinkedHashMap<IVariable, ArrayVar>()
    translationUnit.forEachSimpleDeclaration { declaration ->
      for (declarator in declaration.declarators) {
        if (declarator is IASTArrayDeclarator &&
          declarator.arrayModifiers.size == 1 &&
          declarator.initializer == null
        ) {
          val binding = declarator.name.resolveBinding() as? IVariable ?: continue
          candidates.getOrPut(binding) { ArrayVar() }.declarators.add(declarator)
        }
      }
    }

    val transformations = ImmutableList.builder<Transformation>()
    for ((binding, arrayVar) in candidates) {
      buildReplacement(translationUnit, binding, arrayVar)?.let { transformations.add(it) }
    }
    return transformations.build()
  }

  private fun buildReplacement(
    translationUnit: IASTTranslationUnit,
    binding: IVariable,
    arrayVar: ArrayVar,
  ): Transformation? {
    // Every reference must be the base of a subscript; otherwise the variable is used as an array
    // elsewhere and is out of scope (matching CReduce).
    val subscripts = ArrayList<IASTArraySubscriptExpression>()
    for (reference in translationUnit.getReferences(binding)) {
      val subscript = enclosingSubscriptBase(reference.parent) ?: return null
      subscripts.add(subscript)
    }

    val replacements = ArrayList<SingleTextReplacement>()
    // Drop the `[N]` from each declaration.
    for (declarator in arrayVar.declarators) {
      for (modifier in declarator.arrayModifiers) {
        deleteNode(modifier)?.let { replacements.add(it) }
      }
    }
    // Rewrite each `a[i]` to `a` by deleting the `[i]` after the array expression.
    for (subscript in subscripts) {
      val arrayLocation = subscript.arrayExpression?.fileLocation
      val subscriptLocation = subscript.fileLocation
      if (arrayLocation != null && subscriptLocation != null) {
        val arrayEnd = arrayLocation.nodeEnd
        val subscriptEnd = subscriptLocation.nodeEnd
        deletion(arrayEnd, subscriptEnd - arrayEnd)?.let { replacements.add(it) }
      }
    }
    // Nested subscripts of the same variable (e.g. `a[a[0]]`) produce a deletion contained in
    // another; keep a pairwise-disjoint subset so the replacements never overlap.
    return multiReplacementOrNull(toDisjointReplacements(replacements))
  }

  /**
   * The [IASTArraySubscriptExpression] whose array (base) expression is [referenceParent] (modulo
   * enclosing parentheses/casts), or null when the reference is not used as a subscript base.
   */
  private fun enclosingSubscriptBase(referenceParent: IASTNode?): IASTArraySubscriptExpression? {
    var current: IASTNode = referenceParent ?: return null
    while (true) {
      val parent = current.parent ?: return null
      when {
        parent is IASTUnaryExpression &&
          parent.operator == IASTUnaryExpression.op_bracketedPrimary -> current = parent
        parent is IASTCastExpression -> current = parent
        parent is IASTArraySubscriptExpression && parent.arrayExpression === current ->
          return parent
        else -> return null
      }
    }
  }
}
