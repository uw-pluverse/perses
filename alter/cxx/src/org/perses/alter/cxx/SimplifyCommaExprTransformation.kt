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
import org.eclipse.cdt.core.dom.ast.IASTExpressionList
import org.eclipse.cdt.core.dom.ast.IASTFunctionCallExpression
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.perses.alter.MultiTextReplacement
import org.perses.alter.Transformation

/**
 * A translation of CReduce's `SimplifyCommaExpr` (clang_delta) transformation.
 *
 * It splits a comma expression by hoisting a leading sub-expression out as its own statement before
 * the enclosing statement. For `(x, y);` it produces `x; (y);`. A comma expression with more than two
 * operands (`(a, b, c)`) yields one variant per split point -- `a; (b, c);` and `a, b; (c);` --
 * matching CReduce's per-comma instances.
 *
 * Like CReduce, the hoist is intentionally unsound for comma expressions inside loop conditions (the
 * hoisted side effect then runs only once); validity is not required, since variants are filtered
 * downstream by property testing. Only comma expressions inside a function body (i.e. with an
 * enclosing block statement) are handled, mirroring CReduce.
 */
class SimplifyCommaExprTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachExpression { expression ->
      // CDT models a comma expression as a flat IASTExpressionList. Function-call argument lists are
      // a different construct, but guard against them defensively.
      if (expression is IASTExpressionList && expression.parent !is IASTFunctionCallExpression) {
        collectSplits(expression, transformations)
      }
    }
    return transformations.build()
  }

  private fun collectSplits(
    commaExpression: IASTExpressionList,
    transformations: ImmutableList.Builder<Transformation>,
  ) {
    val operands = commaExpression.expressions
    if (operands.size < 2) {
      return
    }
    // Hoist before the nearest enclosing block-level statement; absent one (e.g. a file-scope
    // initializer) the comma expression is out of scope, matching CReduce's function-body-only reach.
    val hoistTarget = enclosingBlockStatement(commaExpression) ?: return
    val firstOffset = operands[0].fileLocation?.nodeOffset ?: return

    // One variant per split point k: hoist operands[0..k] as a statement, keep operands[k+1..].
    for (k in 0 until operands.size - 1) {
      val suffixOffset = operands[k + 1].fileLocation?.nodeOffset ?: continue
      val prefixText = (0..k).joinToString(",") { operands[it].rawSignature }

      val hoist = insertBeforeNode(hoistTarget, "$prefixText; ") ?: continue
      val removal = deletion(firstOffset, suffixOffset - firstOffset) ?: continue
      // Insertion is listed first so it sorts before the removal when they share an offset (a bare
      // `a, b;` statement), keeping the replacements disjoint.
      transformations.add(MultiTextReplacement(ImmutableList.of(hoist, removal)))
    }
  }
}
