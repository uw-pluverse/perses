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
import org.eclipse.jdt.core.dom.ASTNode
import org.eclipse.jdt.core.dom.ASTVisitor
import org.eclipse.jdt.core.dom.CompilationUnit
import org.eclipse.jdt.core.dom.Expression
import org.eclipse.jdt.core.dom.FieldDeclaration
import org.eclipse.jdt.core.dom.VariableDeclarationFragment
import org.eclipse.jdt.core.dom.VariableDeclarationStatement
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * Drops a variable's declaration but keeps its side-effecting initializer: a local
 * `T v = expr;` becomes the expression statement `expr;`, and a field `T v = expr;` becomes an
 * instance-initializer block `{ expr; }`. When the value `v` is unused and only the initializer's
 * effect matters (typically a method call), the type, name and `=` are pure scaffolding -- but a
 * spar-tree pass can only delete the whole declaration (losing `expr` with it) or the `= expr` part
 * (losing the effect); it cannot turn a declaration into a statement, which changes the construct's
 * kind. Hence this is not subsumed by the ordinary passes.
 *
 * Only initializers that are valid expression statements are rewritten -- method/constructor calls,
 * assignments, and increments/decrements -- so the result is itself a statement. Per the porting
 * guidelines, collection is liberal: the variant is emitted even when `v` is still referenced
 * elsewhere (making the result uncompilable), and property testing discards those.
 */
class ReplaceDeclarationWithInitializerTransformation : AbstractJdtTransformation() {
  override fun collectTransformations(
    compilationUnit: CompilationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    compilationUnit.accept(
      object : ASTVisitor() {
        override fun visit(node: VariableDeclarationStatement): Boolean {
          soleStatementInitializer(node.fragments())?.let { initializer ->
            // A local declaration can be replaced by a bare expression statement.
            rewrite(node, initializer, prefix = "", suffix = ";")?.let { transformations.add(it) }
          }
          return super.visit(node)
        }

        override fun visit(node: FieldDeclaration): Boolean {
          soleStatementInitializer(node.fragments())?.let { initializer ->
            // A field has no statement position, so its effect is preserved in an instance initializer.
            rewrite(
              node,
              initializer,
              prefix = "{ ",
              suffix = "; }",
            )?.let { transformations.add(it) }
          }
          return super.visit(node)
        }
      },
    )
    return transformations.build()
  }

  /**
   * The initializer of [fragments] when there is exactly one declarator and its initializer is a valid
   * expression statement; otherwise null (multiple declarators, no initializer, or a non-statement
   * initializer such as a literal).
   */
  private fun soleStatementInitializer(fragments: List<*>): Expression? {
    val fragment = fragments.singleOrNull() as? VariableDeclarationFragment ?: return null
    val initializer = fragment.initializer ?: return null
    return initializer.takeIf { JdtEdits.isStatementExpression(it) }
  }

  /** Replaces declaration [node] with [prefix] + the initializer's source + [suffix], at apply time. */
  private fun rewrite(
    node: ASTNode,
    initializer: Expression,
    prefix: String,
    suffix: String,
  ): Transformation? {
    val start = node.startPosition
    val end = start + node.length
    val initializerStart = initializer.startPosition
    val initializerEnd = initializerStart + initializer.length
    if (start < 0 || initializerStart < 0) {
      return null
    }
    return SourceComputedEdit { source ->
      if (end > source.length || initializerEnd > source.length) {
        emptyList()
      } else {
        val initializerText = source.substring(initializerStart, initializerEnd)
        listOf(SingleTextReplacement(start, end - start, prefix + initializerText + suffix))
      }
    }
  }
}
