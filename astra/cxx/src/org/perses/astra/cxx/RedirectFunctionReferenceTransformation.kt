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
import org.eclipse.cdt.core.dom.ast.IASTDeclarator
import org.eclipse.cdt.core.dom.ast.IASTFunctionDefinition
import org.eclipse.cdt.core.dom.ast.IASTIdExpression
import org.eclipse.cdt.core.dom.ast.IASTNode
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IFunction
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * Redirects the references to a function `f` inside the body of another function `g` to `g`
 * itself, so that `f` can lose its last use and be deleted by [RemoveUnusedFunctionTransformation].
 * For example, in
 *
 * ```
 * b() {}
 * V d() { V a = {b}; return a; }
 * ```
 *
 * the variant `V d() { V a = {d}; return a; }` leaves `b` unused. A bug that needs some function's
 * address, or some call, rarely needs that particular function, and the function the reference sits
 * in is the one other function always in scope there.
 *
 * One variant per pair of a function `f` and a function definition `g` whose body references `f`;
 * every such reference, whether a call or not, is rewritten. CReduce has no counterpart. Variants
 * may change behavior (a call becomes recursive) or not compile; property testing filters them.
 */
class RedirectFunctionReferenceTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val referencesByTarget =
      LinkedHashMap<Pair<IFunction, IASTFunctionDefinition>, MutableList<IASTIdExpression>>()
    translationUnit.forEachExpression { expression ->
      if (expression !is IASTIdExpression) {
        return@forEachExpression
      }
      val referenced = expression.name.resolveBinding() as? IFunction ?: return@forEachExpression
      val enclosing = enclosingFunctionDefinition(expression) ?: return@forEachExpression
      if (innermostDeclarator(enclosing.declarator).name.resolveBinding() == referenced) {
        return@forEachExpression
      }
      referencesByTarget.getOrPut(referenced to enclosing) { ArrayList() }.add(expression)
    }

    val transformations = ImmutableList.builder<Transformation>()
    for ((target, references) in referencesByTarget) {
      val enclosingName = innermostDeclarator(target.second.declarator).name.toString()
      if (enclosingName.isEmpty()) {
        continue
      }
      val replacements = ArrayList<SingleTextReplacement>()
      for (reference in references) {
        replaceNode(reference, enclosingName)?.let { replacements.add(it) }
      }
      multiReplacementOrNull(replacements)?.let { transformations.add(it) }
    }
    return transformations.build()
  }

  private fun enclosingFunctionDefinition(node: IASTNode): IASTFunctionDefinition? {
    var current: IASTNode? = node.parent
    while (current != null && current !is IASTFunctionDefinition) {
      current = current.parent
    }
    return current as? IASTFunctionDefinition
  }

  /** The declarator that holds the name, e.g. `f` in `int (*f(void))(int)`. */
  private fun innermostDeclarator(declarator: IASTDeclarator): IASTDeclarator {
    var current = declarator
    while (current.nestedDeclarator != null) {
      current = current.nestedDeclarator
    }
    return current
  }
}
