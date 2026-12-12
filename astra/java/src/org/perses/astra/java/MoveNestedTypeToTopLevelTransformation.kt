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
package org.perses.astra.java

import com.google.common.collect.ImmutableList
import org.eclipse.jdt.core.dom.ASTVisitor
import org.eclipse.jdt.core.dom.CompilationUnit
import org.eclipse.jdt.core.dom.TypeDeclaration
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * Hoists a member (nested) type out to the top level: it deletes the nested type from its enclosing
 * type and re-inserts its verbatim text at the end of the file. This is a structural *move* -- a
 * deletion plus an insertion of the same text -- which a spar-tree pass cannot express (it can only
 * delete subtrees, never relocate one), so the reduction it enables (collapsing an enclosing type down
 * to an empty shell that the ordinary passes can then delete) is otherwise unreachable.
 *
 * One variant is emitted per member type. Per the porting guidelines, collection is liberal and
 * unconditional: a nested type that actually depends on its enclosing instance or type parameters
 * becomes uncompilable once hoisted, but rather than analysing for that here, the move is emitted
 * anyway and property testing discards the variants that do not hold. Top-level types (whose parent is
 * the compilation unit) and local/anonymous classes (not [TypeDeclaration] members) are left alone.
 */
class MoveNestedTypeToTopLevelTransformation : AbstractJdtTransformation() {
  override fun collectTransformations(
    compilationUnit: CompilationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    compilationUnit.accept(
      object : ASTVisitor() {
        override fun visit(node: TypeDeclaration): Boolean {
          // A member type is a type declared directly inside another type. Top-level types have the
          // compilation unit as parent and are skipped.
          if (node.parent is TypeDeclaration && node.startPosition >= 0) {
            transformations.add(buildHoist(node))
          }
          return super.visit(node)
        }
      },
    )
    return transformations.build()
  }

  /**
   * Moves [node] to file scope: delete it where it is, append its text at the end of the source. The
   * text is taken from the source at apply time, so the move stays a single self-contained edit.
   */
  private fun buildHoist(node: TypeDeclaration): Transformation {
    val start = node.startPosition
    val end = start + node.length
    return SourceComputedEdit { source ->
      if (start < 0 || end > source.length) {
        emptyList()
      } else {
        val movedText = source.substring(start, end)
        listOf(
          SingleTextReplacement(offset = start, length = end - start),
          SingleTextReplacement(
            offset = source.length,
            length = 0,
            replacement =
              "\n\n" + movedText + "\n",
          ),
        )
      }
    }
  }
}
