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
import org.eclipse.cdt.core.dom.ast.IASTArraySubscriptExpression
import org.eclipse.cdt.core.dom.ast.IASTBinaryExpression
import org.eclipse.cdt.core.dom.ast.IASTEqualsInitializer
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTFieldReference
import org.eclipse.cdt.core.dom.ast.IASTIdExpression
import org.eclipse.cdt.core.dom.ast.IASTInitializerClause
import org.eclipse.cdt.core.dom.ast.IASTInitializerList
import org.eclipse.cdt.core.dom.ast.IASTLiteralExpression
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.eclipse.cdt.core.dom.ast.IField
import org.eclipse.cdt.core.dom.ast.IVariable
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * A translation of CReduce's `CopyPropagation` (clang_delta `copy-propagation`).
 *
 * CReduce propagates a "copy": when a location holds a copy of another value, later reads of that
 * location are replaced with the copied value's source text. One variant per copy source. There are
 * two independent mechanisms, both reproduced here:
 *
 * 1. **Variable copies.** A variable `v` obtains a copy from an initializer (`int v = a;`) or a simple
 *    assignment (`v = a;`, including compound assignments), where the right-hand side is a variable,
 *    member access, array subscript, or literal. Every later read of `v` may be replaced with that
 *    right-hand side. One variant per such (assignment/initializer) site that has at least one later
 *    read.
 * 2. **Aggregate-member copies from an initializer.** A member or array access `s.f` / `a[i]` of a
 *    variable initialized with an aggregate initializer list obtains its copy from the corresponding
 *    initializer element. Every read of that same access is replaced with the element's text, grouped
 *    by the initializer element. (CReduce keys member/subscript copies on the initializer only — a
 *    `s.f = x` assignment does *not* propagate to later `s.f` reads, because it tracks them by AST
 *    node identity; this port matches that.)
 *
 * Per the //astra prime directive this is a deliberate **superset**: variants need not be valid or
 * match CReduce's exact text, and the only thing that must never happen is missing an opportunity.
 * Consequently this port intentionally over-approximates CReduce's flow analysis: it does not stop a
 * variable copy at a later re-assignment and ignores the increment/decrement-of-constant guard, so it
 * may emit additional variants (e.g. a copy whose only read follows a re-assignment). It applies only
 * CReduce's filters that *remove* candidates clang_delta also removes (a read identical to its source
 * node, or with identical source text), so it never drops a clang_delta opportunity. Out-of-range or
 * union initializer indices are clamped to the last clause (covering unions without resolving the
 * aggregate type), which only adds variants.
 *
 * The differential check compares variant counts only (exact=False): the propagated text differs from
 * clang_delta whenever the over-approximation fires, and member/subscript replacement text comes from
 * CDT's syntactic initializer list.
 */
class CopyPropagationTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  private class VariableCopy(
    val variable: IVariable,
    val value: IASTExpression,
    val anchorOffset: Int,
  )

  private class VariableRead(
    val variable: IVariable,
    val node: IASTIdExpression,
    val offset: Int,
  )

  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val copies = ArrayList<VariableCopy>()
    val reads = ArrayList<VariableRead>()
    // Variables initialized with an aggregate initializer list (for the member/subscript mechanism).
    val aggregateInitializers = LinkedHashMap<IVariable, IASTInitializerList>()
    // Member/array reads grouped by the initializer element they resolve to (mechanism 2).
    val memberGroups = LinkedHashMap<IASTInitializerClause, MutableList<IASTExpression>>()

    translationUnit.forEachSimpleDeclaration { declaration ->
      for (declarator in declaration.declarators) {
        val variable = declarator.name.resolveBinding() as? IVariable ?: continue
        val initializer = declarator.initializer as? IASTEqualsInitializer ?: continue
        when (val clause = initializer.initializerClause) {
          is IASTInitializerList -> aggregateInitializers[variable] = clause
          is IASTExpression -> {
            val value = unwrapExpression(clause)
            if (isValidCopyValue(value)) {
              value.fileLocation?.let { copies.add(VariableCopy(variable, value, it.nodeOffset)) }
            }
          }
        }
      }
    }

    translationUnit.forEachExpression { expression ->
      when (expression) {
        is IASTBinaryExpression ->
          if (isAssignmentOperator(expression.operator)) {
            collectAssignmentCopy(expression, copies)
          }
        is IASTIdExpression ->
          collectVariableRead(expression, reads)
        is IASTFieldReference, is IASTArraySubscriptExpression ->
          collectMemberCopy(expression, aggregateInitializers, memberGroups)
      }
    }

    val transformations = ImmutableList.builder<Transformation>()
    // Mechanism 1: variable copies, in source order.
    copies.sortBy { it.anchorOffset }
    for (copy in copies) {
      val valueText = copy.value.rawSignature
      val replacements = ArrayList<SingleTextReplacement>()
      for (read in reads) {
        if (read.variable != copy.variable || read.offset <= copy.anchorOffset) {
          continue
        }
        if (read.node === copy.value || read.node.rawSignature == valueText) {
          continue
        }
        replaceNode(read.node, valueText)?.let { replacements.add(it) }
      }
      multiReplacementOrNull(toDisjointReplacements(replacements))?.let { transformations.add(it) }
    }
    // Mechanism 2: aggregate-member copies, grouped by initializer element (discovery order).
    for ((element, accesses) in memberGroups) {
      val valueText = element.rawSignature
      val replacements = ArrayList<SingleTextReplacement>()
      for (access in accesses) {
        replaceNode(access, valueText)?.let { replacements.add(it) }
      }
      multiReplacementOrNull(toDisjointReplacements(replacements))?.let { transformations.add(it) }
    }
    return transformations.build()
  }

  private fun collectAssignmentCopy(
    assignment: IASTBinaryExpression,
    copies: MutableList<VariableCopy>,
  ) {
    val lhs = unwrapExpression(assignment.operand1)
    if (lhs !is IASTIdExpression) {
      return
    }
    val variable = lhs.name.resolveBinding() as? IVariable ?: return
    val value = unwrapExpression(assignment.operand2)
    if (!isValidCopyValue(value)) {
      return
    }
    value.fileLocation?.let { copies.add(VariableCopy(variable, value, it.nodeOffset)) }
  }

  private fun collectVariableRead(
    expression: IASTIdExpression,
    reads: MutableList<VariableRead>,
  ) {
    val variable = expression.name.resolveBinding() as? IVariable ?: return
    if (isWriteOrBaseOrAddressed(expression)) {
      return
    }
    expression.fileLocation?.let { reads.add(VariableRead(variable, expression, it.nodeOffset)) }
  }

  private fun collectMemberCopy(
    access: IASTExpression,
    aggregateInitializers: Map<IVariable, IASTInitializerList>,
    memberGroups: LinkedHashMap<IASTInitializerClause, MutableList<IASTExpression>>,
  ) {
    // Only the outermost access is tracked; a base sub-access (e.g. `a[0]` within `a[0][1]`) is not.
    if (isSubAccessBase(access) || isWriteOrBaseOrAddressed(access)) {
      return
    }
    val (base, indicesLeafToRoot) = computeAccessPath(access)
    val variable = base?.name?.resolveBinding() as? IVariable ?: return
    val initializerList = aggregateInitializers[variable] ?: return
    val element = navigateInitializer(initializerList, indicesLeafToRoot.asReversed()) ?: return
    if (access.rawSignature == element.rawSignature) {
      return
    }
    memberGroups.getOrPut(element) { ArrayList() }.add(access)
  }

  /** An aggregate access decomposed into its base identifier and the index path, leaf component first. */
  private data class AccessPath(
    val base: IASTIdExpression?,
    val indicesLeafToRoot: List<Int>,
  )

  /** Walks an access leaf-to-root, returning the base id-expression and the index path (leaf first). */
  private fun computeAccessPath(access: IASTExpression): AccessPath {
    val indices = ArrayList<Int>()
    var current: IASTExpression = access
    while (true) {
      when (val node = unwrapExpression(current)) {
        is IASTFieldReference -> {
          indices.add(fieldIndex(node) ?: 0)
          current = node.fieldOwner
        }
        is IASTArraySubscriptExpression -> {
          indices.add(integerLiteralValue(node.argument as? IASTExpression) ?: 0)
          current = node.arrayExpression
        }
        is IASTIdExpression -> return AccessPath(node, indices)
        else -> return AccessPath(null, indices)
      }
    }
  }

  /**
   * Resolves the [indicesRootToLeaf] index path into [initializerList], returning the addressed
   * initializer element (a scalar clause, or a sub-list when the path stops at one). An out-of-range
   * index is clamped to the last clause so unions (and over-long paths) still resolve; the path fails
   * (null) only when a clause is missing or a scalar is reached before the path is exhausted.
   */
  private fun navigateInitializer(
    initializerList: IASTInitializerList,
    indicesRootToLeaf: List<Int>,
  ): IASTInitializerClause? {
    var currentList = initializerList
    var element: IASTInitializerClause? = null
    var consumed = 0
    for (index in indicesRootToLeaf) {
      consumed++
      val clauses = currentList.clauses
      if (clauses.isEmpty()) {
        return null
      }
      element = clauses[if (index < clauses.size) index else clauses.size - 1]
      val sub = element
      if (sub is IASTInitializerList) {
        currentList = sub
      } else {
        break
      }
    }
    return if (consumed == indicesRootToLeaf.size) element else null
  }

  private fun fieldIndex(fieldReference: IASTFieldReference): Int? {
    val field = fieldReference.fieldName.resolveBinding() as? IField ?: return null
    val owner = field.compositeTypeOwner ?: return null
    val fields = owner.fields
    for (i in fields.indices) {
      if (fields[i].name == field.name) {
        return i
      }
    }
    return null
  }

  /** True when [expression] is the LHS of an assignment, the operand of `&`, or the base of an access. */
  private fun isWriteOrBaseOrAddressed(expression: IASTExpression): Boolean {
    val parent = expression.parent
    return when (parent) {
      is IASTBinaryExpression ->
        isAssignmentOperator(parent.operator) && parent.operand1 === expression
      is IASTUnaryExpression ->
        parent.operator == IASTUnaryExpression.op_amper && parent.operand === expression
      is IASTFieldReference -> parent.fieldOwner === expression
      is IASTArraySubscriptExpression -> parent.arrayExpression === expression
      else -> false
    }
  }

  /** True when [access] is itself the base of an enclosing member/array access (a partial sub-access). */
  private fun isSubAccessBase(access: IASTExpression): Boolean {
    val parent = access.parent
    return when (parent) {
      is IASTFieldReference -> parent.fieldOwner === access
      is IASTArraySubscriptExpression -> parent.arrayExpression === access
      else -> false
    }
  }

  /** A right-hand side CReduce treats as a propagatable copy: var/member/subscript/literal. */
  private fun isValidCopyValue(expression: IASTExpression): Boolean =
    when (expression) {
      is IASTIdExpression,
      is IASTFieldReference,
      is IASTArraySubscriptExpression,
      is IASTLiteralExpression,
      -> true
      else -> false
    }

  private fun isAssignmentOperator(operator: Int): Boolean =
    when (operator) {
      IASTBinaryExpression.op_assign,
      IASTBinaryExpression.op_multiplyAssign,
      IASTBinaryExpression.op_divideAssign,
      IASTBinaryExpression.op_moduloAssign,
      IASTBinaryExpression.op_plusAssign,
      IASTBinaryExpression.op_minusAssign,
      IASTBinaryExpression.op_shiftLeftAssign,
      IASTBinaryExpression.op_shiftRightAssign,
      IASTBinaryExpression.op_binaryAndAssign,
      IASTBinaryExpression.op_binaryXorAssign,
      IASTBinaryExpression.op_binaryOrAssign,
      -> true
      else -> false
    }
}
