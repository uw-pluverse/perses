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
import org.eclipse.cdt.core.dom.ast.IASTCompoundStatement
import org.eclipse.cdt.core.dom.ast.IASTDeclSpecifier
import org.eclipse.cdt.core.dom.ast.IASTDeclarator
import org.eclipse.cdt.core.dom.ast.IASTExpressionStatement
import org.eclipse.cdt.core.dom.ast.IASTIdExpression
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IVariable
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * Folds the first assignment to a variable into its declaration: `T x; ... x = e;` becomes
 * `T x = e; ...`. One variant per declarator that has no initializer and is followed, anywhere later
 * in the file, by an assignment statement `x = e;`; local and global declarations alike.
 *
 * Moving `e` up is unsound when it reads something set in between, refers to a name declared in
 * between, or is not a constant for a global; property testing decides. CReduce has no counterpart.
 */
class FoldAssignmentIntoDeclarationTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  private class Assignment(
    val statement: IASTExpressionStatement,
    val value: IASTBinaryExpression,
    val offset: Int,
  )

  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val assignments = LinkedHashMap<IVariable, MutableList<Assignment>>()
    translationUnit.forEachStatement { statement ->
      if (statement !is IASTExpressionStatement) {
        return@forEachStatement
      }
      val assignment = statement.expression as? IASTBinaryExpression ?: return@forEachStatement
      if (assignment.operator != IASTBinaryExpression.op_assign) {
        return@forEachStatement
      }
      val target = assignment.operand1 as? IASTIdExpression ?: return@forEachStatement
      val variable = target.name.resolveBinding() as? IVariable ?: return@forEachStatement
      val offset = statement.fileLocation?.nodeOffset ?: return@forEachStatement
      assignments
        .getOrPut(variable) { ArrayList() }
        .add(Assignment(statement, assignment, offset))
    }

    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachSimpleDeclaration { declaration ->
      val storageClass = declaration.declSpecifier.storageClass
      if (storageClass == IASTDeclSpecifier.sc_typedef ||
        storageClass == IASTDeclSpecifier.sc_extern
      ) {
        return@forEachSimpleDeclaration
      }
      for (declarator in declaration.declarators) {
        buildFold(declarator, assignments)?.let { transformations.add(it) }
      }
    }
    return transformations.build()
  }

  private fun buildFold(
    declarator: IASTDeclarator,
    assignments: Map<IVariable, List<Assignment>>,
  ): Transformation? {
    if (declarator.initializer != null) {
      return null
    }
    val variable = declarator.name.resolveBinding() as? IVariable ?: return null
    val declaratorEnd = declarator.fileLocation?.nodeEnd ?: return null
    val first = assignments[variable]?.firstOrNull { it.offset >= declaratorEnd } ?: return null
    val valueText = first.value.operand2?.rawSignature ?: return null
    val initialize =
      SingleTextReplacement(offset = declaratorEnd, length = 0, replacement = " = $valueText")
    // A braceless body (`if (p) x = e;`) needs an empty statement left behind to stay well formed.
    val removal =
      if (first.statement.parent is IASTCompoundStatement) {
        deleteNode(first.statement)
      } else {
        replaceNode(first.statement, ";")
      } ?: return null
    return multiReplacementOrNull(listOf(initialize, removal))
  }
}
