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
import org.eclipse.cdt.core.dom.ast.ASTTypeUtil
import org.eclipse.cdt.core.dom.ast.IASTFunctionCallExpression
import org.eclipse.cdt.core.dom.ast.IASTNode
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.ICompositeType
import org.eclipse.cdt.core.dom.ast.IProblemType
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * A translation of CReduce's `RemoveNestedFunction` (clang_delta `remove-nested-function`).
 *
 * It lifts a *nested* function invocation — a call that appears inside the argument list of another
 * call — into a temporary variable: it introduces `T tmp = g(...);` immediately before the enclosing
 * statement and replaces the call with `tmp`. For example, `bar(foo());` becomes
 * `int tmp = foo(); bar(tmp);`. One variant per nested call. As CReduce notes, this is unsound (it
 * changes evaluation in loop/condition contexts); per the //astra prime directive that is fine —
 * variants are filtered downstream and need not be valid.
 *
 * A call is an instance iff one of its ancestors is a function call in whose *argument* subtree it
 * lies (not the callee/function-name expression) and it has an enclosing statement (i.e. it is inside
 * a function body — a nested call in a file-scope initializer has no enclosing statement and is
 * skipped, matching CReduce, which only visits function definitions). When the enclosing statement is
 * a braceless control-flow body (`if (c) bar(foo());`) the introduced declaration and body are wrapped
 * in braces so the lift stays within the branch.
 *
 * Divergences from clang_delta, all harmless under the prime directive (only the variant count is
 * checked, exact=False):
 * - The temporary's name is a fixed deterministic `__rnf_tmp_<n>` rather than clang_delta's
 *   `__trans_tmp_<n>`, and its declaration is combined with the assignment (one statement) instead of
 *   a separate declaration at the function top.
 * - The temporary's type is rendered by CDT ([ASTTypeUtil]); an unresolved call return type defaults
 *   to `int` so a variant is still emitted (never dropped on analysis failure).
 * - C++ member-initializer and operator-call subtleties are not modeled (C-focused port).
 */
class RemoveNestedFunctionTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val nestedCalls = ArrayList<IASTFunctionCallExpression>()
    translationUnit.forEachExpression { expression ->
      if (expression is IASTFunctionCallExpression && isNestedInCallArgument(expression)) {
        nestedCalls.add(expression)
      }
    }
    nestedCalls.sortBy { it.fileLocation?.nodeOffset ?: Int.MAX_VALUE }

    val transformations = ImmutableList.builder<Transformation>()
    var sequence = 1
    for (call in nestedCalls) {
      buildTransformation(call, sequence)?.let {
        transformations.add(it)
        sequence++
      }
    }
    return transformations.build()
  }

  /** True when [call] lies within the argument subtree of some ancestor function call. */
  private fun isNestedInCallArgument(call: IASTFunctionCallExpression): Boolean {
    var child: IASTNode = call
    var parent = child.parent
    while (parent != null) {
      if (parent is IASTFunctionCallExpression && parent.functionNameExpression !== child) {
        return true
      }
      child = parent
      parent = child.parent
    }
    return false
  }

  private fun buildTransformation(
    call: IASTFunctionCallExpression,
    sequence: Int,
  ): Transformation? {
    val (statement, needsBraces) = enclosingStatementForInsertion(call) ?: return null
    val tmpName = "__rnf_tmp_$sequence"
    val declaration = "${tmpVariableType(call)} $tmpName = ${call.rawSignature};"

    val replacements = ArrayList<SingleTextReplacement>()
    replaceNode(call, tmpName)?.let { replacements.add(it) } ?: return null
    if (needsBraces) {
      insertBeforeNode(statement, "{ $declaration ")?.let { replacements.add(it) }
      insertAfterNode(statement, " }")?.let { replacements.add(it) }
    } else {
      insertBeforeNode(statement, "$declaration ")?.let { replacements.add(it) }
    }
    return multiReplacementOrNull(toDisjointReplacements(replacements))
  }

  /** The temporary's type: the call's (return) type, or `int` when it cannot be resolved. */
  private fun tmpVariableType(call: IASTFunctionCallExpression): String {
    val type = call.expressionType
    return when {
      type == null || type is IProblemType -> "int"
      type is ICompositeType -> compositeTypeName(type)
      else -> ASTTypeUtil.getType(type)
    }
  }
}
