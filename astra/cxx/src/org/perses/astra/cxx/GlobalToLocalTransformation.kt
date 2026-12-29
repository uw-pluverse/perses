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
import org.eclipse.cdt.core.dom.ast.IASTCompositeTypeSpecifier
import org.eclipse.cdt.core.dom.ast.IASTCompoundStatement
import org.eclipse.cdt.core.dom.ast.IASTDeclSpecifier
import org.eclipse.cdt.core.dom.ast.IASTDeclarator
import org.eclipse.cdt.core.dom.ast.IASTEnumerationSpecifier
import org.eclipse.cdt.core.dom.ast.IASTForStatement
import org.eclipse.cdt.core.dom.ast.IASTNode
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IVariable
import org.perses.astra.Transformation

/**
 * Moves the declaration of a global variable down to its first assignment, which makes it a local:
 * `int b; int main() { s(); b = 7; ... }` becomes `int main() { s(); int b = 7; ... }`. The assignment
 * can also start a loop: `for (b = 0; ...)` becomes `for (int b = 0; ...)`. One variant per global
 * whose uses all come after the assignment and in the same block or loop.
 *
 * The variable loses its value between two runs of the block; property testing decides.
 *
 * It is the reverse of [LocalToGlobalTransformation], but the two cannot alternate forever: this one
 * needs an assignment and merges it into the declaration, and moving the result back out does not
 * bring the assignment back. CReduce has no counterpart.
 */
class GlobalToLocalTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val assignments = collectVariableAssignments(translationUnit)
    val transformations = ImmutableList.builder<Transformation>()
    for (declaration in translationUnit.declarations) {
      if (declaration !is IASTSimpleDeclaration || !canMove(declaration.declSpecifier)) {
        continue
      }
      for (index in declaration.declarators.indices) {
        buildMove(declaration, index, translationUnit, assignments)
          ?.let { transformations.add(it) }
      }
    }
    return transformations.build()
  }

  private fun canMove(specifier: IASTDeclSpecifier): Boolean =
    specifier.storageClass != IASTDeclSpecifier.sc_typedef &&
      specifier.storageClass != IASTDeclSpecifier.sc_extern &&
      specifier !is IASTCompositeTypeSpecifier &&
      specifier !is IASTEnumerationSpecifier

  private fun buildMove(
    declaration: IASTSimpleDeclaration,
    index: Int,
    translationUnit: IASTTranslationUnit,
    assignments: Map<IVariable, List<VariableAssignment>>,
  ): Transformation? {
    val declarator = declaration.declarators[index]
    val variable = declarator.name.resolveBinding() as? IVariable ?: return null
    val references = translationUnit.getReferences(variable)
    val assignment =
      assignments[variable]?.firstOrNull { coversAll(references, it.statement) } ?: return null

    val type = declaration.declSpecifier.rawSignature.replace(STATIC, "")
    val typeIsRepeated = declaration.declarators.size > 1
    if (typeIsRepeated &&
      declarator.initializer == null &&
      type.split(WHITESPACE).size > MAX_REPEATED_TYPE_WORDS
    ) {
      return null
    }
    val removal = removeDeclaratorAt(declaration, index) ?: return null
    val declaratorText = textWithoutInitializer(declarator) ?: return null
    val newDeclaration =
      replaceNode(assignment.expression.operand1, "$type $declaratorText") ?: return null
    return multiReplacementOrNull(listOf(removal, newDeclaration))
  }

  /**
   * Whether a variable declared by [assignment] is visible to all [references]. A use in the assigned
   * value rules it out: `int b = b + 1;` reads an uninitialized variable, which `r.sh` can miss.
   */
  private fun coversAll(
    references: Array<out IASTNode>,
    assignment: IASTStatement,
  ): Boolean {
    val scope = assignment.parent
    val canDeclare =
      scope is IASTCompoundStatement ||
        (scope is IASTForStatement && scope.initializerStatement === assignment)
    if (!canDeclare) {
      return false
    }
    val location = assignment.fileLocation ?: return false
    val end = scope.fileLocation?.nodeEnd ?: return false
    return references.all { reference ->
      val offset = reference.fileLocation?.nodeOffset
      offset == location.nodeOffset || (offset != null && offset in location.nodeEnd until end)
    }
  }

  private fun textWithoutInitializer(declarator: IASTDeclarator): String? {
    val initializer = declarator.initializer ?: return declarator.rawSignature
    val start = declarator.fileLocation?.nodeOffset ?: return null
    val end = initializer.fileLocation?.nodeOffset ?: return null
    return declarator.rawSignature.substring(0, end - start).trimEnd()
  }

  companion object {
    private val STATIC = Regex("\\bstatic\\s+|\\s+static\\b")
    private val WHITESPACE = Regex("\\s+")

    /**
     * `T a, b; ... b = 7;` becomes `T a; ... T b = 7;`, which removes the two tokens `, b` and repeats
     * `T`. A longer type would make the program larger.
     */
    private const val MAX_REPEATED_TYPE_WORDS = 2
  }
}
