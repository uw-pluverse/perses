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
import org.eclipse.cdt.core.dom.ast.IASTCompoundStatement
import org.eclipse.cdt.core.dom.ast.IASTDeclSpecifier
import org.eclipse.cdt.core.dom.ast.IASTDeclarationStatement
import org.eclipse.cdt.core.dom.ast.IASTDeclarator
import org.eclipse.cdt.core.dom.ast.IASTForStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IVariable
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * Folds the first assignment to a local variable into its declaration: `T x; ... x = e;` becomes
 * `T x = e; ...`. One variant per local declarator that has no initializer and whose first later
 * assignment statement `x = e;` sits directly in the same block as the declaration, or is the init of
 * a `for` that does: `T x; for (x = e; ...)` becomes `T x = e; for (; ...)`.
 *
 * Global and static declarations, and assignments nested in a loop, a branch or an inner block, are
 * left alone: folding them moves `e` out of the code that runs it, e.g. from a loop body into a
 * static initializer the compiler evaluates at compile time. Such a fold can keep a compiler bug
 * while stranding the reduction in a shape no later pass can undo. Moving `e` up within the block
 * is still unsound when it reads something set in between; property testing decides. CReduce has
 * no counterpart.
 */
class FoldAssignmentIntoDeclarationTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val assignments = collectVariableAssignments(translationUnit)
    val transformations = ImmutableList.builder<Transformation>()
    translationUnit.forEachSimpleDeclaration { declaration ->
      val block =
        (declaration.parent as? IASTDeclarationStatement)?.parent as? IASTCompoundStatement
          ?: return@forEachSimpleDeclaration
      val storageClass = declaration.declSpecifier.storageClass
      if (storageClass == IASTDeclSpecifier.sc_typedef ||
        storageClass == IASTDeclSpecifier.sc_extern ||
        storageClass == IASTDeclSpecifier.sc_static
      ) {
        return@forEachSimpleDeclaration
      }
      for (declarator in declaration.declarators) {
        buildFold(declarator, block, assignments)?.let { transformations.add(it) }
      }
    }
    return transformations.build()
  }

  private fun buildFold(
    declarator: IASTDeclarator,
    block: IASTCompoundStatement,
    assignments: Map<IVariable, List<VariableAssignment>>,
  ): Transformation? {
    if (declarator.initializer != null) {
      return null
    }
    val variable = declarator.name.resolveBinding() as? IVariable ?: return null
    val declaratorEnd = declarator.fileLocation?.nodeEnd ?: return null
    val first =
      assignments[variable]?.firstOrNull { it.offset >= declaratorEnd } ?: return null
    val parent = first.statement.parent
    val isForInit =
      parent is IASTForStatement &&
        parent.initializerStatement === first.statement &&
        parent.parent === block
    if (parent !== block && !isForInit) {
      return null
    }
    val valueText = first.expression.operand2?.rawSignature ?: return null
    val initialize =
      SingleTextReplacement(offset = declaratorEnd, length = 0, replacement = " = $valueText")
    val removal =
      (if (isForInit) replaceNode(first.statement, ";") else deleteNode(first.statement))
        ?: return null
    return multiReplacementOrNull(listOf(initialize, removal))
  }
}
