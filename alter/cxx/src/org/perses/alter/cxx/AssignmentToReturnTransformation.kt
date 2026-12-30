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
import org.eclipse.cdt.core.dom.ast.IASTCompoundStatement
import org.eclipse.cdt.core.dom.ast.IASTDeclarationStatement
import org.eclipse.cdt.core.dom.ast.IASTEqualsInitializer
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTExpressionStatement
import org.eclipse.cdt.core.dom.ast.IASTForStatement
import org.eclipse.cdt.core.dom.ast.IASTFunctionDefinition
import org.eclipse.cdt.core.dom.ast.IASTInitializerList
import org.eclipse.cdt.core.dom.ast.IASTLabelStatement
import org.eclipse.cdt.core.dom.ast.IASTNode
import org.eclipse.cdt.core.dom.ast.IASTReturnStatement
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.perses.alter.Transformation

/**
 * Returns a value instead of storing it: a block that ends in `d = e;` or `int d = e;` ends in
 * `return e;` instead. A `return d;` right after the store is dropped with it. One variant per store.
 *
 * The block can be any block, not only the function body: returning from a loop body also lets a later
 * pass drop the loop. Losing the store can change the behavior; property testing decides.
 *
 * CReduce has no counterpart.
 */
class AssignmentToReturnTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  private class Store(
    val target: IASTNode,
    val value: IASTExpression,
  )

  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachStatement { statement ->
      buildReturn(statement)?.let { transformations.add(it) }
    }
    return transformations.build()
  }

  private fun buildReturn(statement: IASTStatement): Transformation? {
    val store = storeOf(statement) ?: return null
    val function = enclosingFunction(statement) ?: return null
    if (returnsVoid(function.declSpecifier, function.declarator)) {
      return null
    }
    val following = statementsAfter(statement) ?: return null
    val redundantReturn = following.singleOrNull()?.takeIf { returnsTarget(it, store) }
    if (following.isNotEmpty() && redundantReturn == null) {
      return null
    }
    return multiReplacementOrNull(
      listOfNotNull(
        replaceNode(statement, "return ${store.value.rawSignature};") ?: return null,
        redundantReturn?.let { deleteNode(it) },
      ),
    )
  }

  private fun storeOf(statement: IASTStatement): Store? =
    when (statement) {
      is IASTExpressionStatement -> {
        val assignment = statement.expression as? IASTBinaryExpression
        if (assignment?.operator == IASTBinaryExpression.op_assign) {
          assignment.operand2?.let { Store(assignment.operand1, it) }
        } else {
          null
        }
      }
      is IASTDeclarationStatement -> {
        val declarator =
          (statement.declaration as? IASTSimpleDeclaration)?.declarators?.singleOrNull()
        val value = (declarator?.initializer as? IASTEqualsInitializer)?.initializerClause
        if (value is IASTExpression && value !is IASTInitializerList) {
          Store(declarator.name, value)
        } else {
          null
        }
      }
      else -> null
    }

  private fun enclosingFunction(statement: IASTStatement): IASTFunctionDefinition? =
    generateSequence<IASTNode>(statement) { it.parent }
      .firstNotNullOfOrNull { it as? IASTFunctionDefinition }

  /** The statements after [statement] in its block, or null when it is a `for` initializer. */
  private fun statementsAfter(statement: IASTStatement): List<IASTStatement>? {
    var labeled = statement
    while (true) {
      labeled = labeled.parent as? IASTLabelStatement ?: break
    }
    return when (val parent = labeled.parent) {
      is IASTCompoundStatement -> parent.statements.dropWhile { it !== labeled }.drop(1)
      is IASTForStatement -> if (parent.body === labeled) emptyList() else null
      else -> emptyList()
    }
  }

  private fun returnsTarget(
    statement: IASTStatement,
    store: Store,
  ): Boolean {
    val returned = (statement as? IASTReturnStatement)?.returnValue ?: return false
    return unwrapExpression(returned).rawSignature == store.target.rawSignature
  }
}
