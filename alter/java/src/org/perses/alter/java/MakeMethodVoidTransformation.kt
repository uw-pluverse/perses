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
package org.perses.alter.java

import com.google.common.collect.ImmutableList
import org.eclipse.jdt.core.dom.ASTVisitor
import org.eclipse.jdt.core.dom.AnonymousClassDeclaration
import org.eclipse.jdt.core.dom.CompilationUnit
import org.eclipse.jdt.core.dom.LambdaExpression
import org.eclipse.jdt.core.dom.MethodDeclaration
import org.eclipse.jdt.core.dom.PrimitiveType
import org.eclipse.jdt.core.dom.ReturnStatement
import org.eclipse.jdt.core.dom.Type
import org.eclipse.jdt.core.dom.TypeDeclaration
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * Makes a value-returning method `void`: it rewrites the return type to `void` and rewrites each of
 * the method's own `return expr;` statements -- dropping the `return ` keyword when `expr` is a valid
 * expression statement (so `return f();` becomes `f();`), and dropping the value otherwise (so
 * `return x;` becomes `return;`). The two halves are entangled: changing the return type alone leaves
 * `return expr;` returning a value from a `void` method, and dropping the value alone leaves a
 * value-returning method with a bare `return;` -- neither compiles. A spar-tree pass cannot do this:
 * `Foo` -> `void` is a substitution, and `return expr;` -> `expr;` changes the statement's kind.
 *
 * Only the method's *own* returns are touched; the traversal does not descend into nested type, lambda
 * or anonymous-class bodies, whose `return`s target a different method. Per the porting guidelines,
 * collection is liberal: the variant is emitted even when callers use the result (making it
 * uncompilable), and property testing filters those.
 */
class MakeMethodVoidTransformation : AbstractJdtTransformation() {
  override fun collectTransformations(
    compilationUnit: CompilationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    compilationUnit.accept(
      object : ASTVisitor() {
        override fun visit(node: MethodDeclaration): Boolean {
          val returnType = node.returnType2
          if (!node.isConstructor && returnType != null && !isVoid(returnType)) {
            buildVariant(node, returnType)?.let { transformations.add(it) }
          }
          return super.visit(node)
        }
      },
    )
    return transformations.build()
  }

  private fun isVoid(type: Type): Boolean =
    type is PrimitiveType && type.primitiveTypeCode == PrimitiveType.VOID

  private fun buildVariant(
    node: MethodDeclaration,
    returnType: Type,
  ): Transformation? {
    val replacements = ArrayList<SingleTextReplacement>()
    if (returnType.startPosition < 0) {
      return null
    }
    replacements.add(
      SingleTextReplacement(
        offset = returnType.startPosition,
        length = returnType.length,
        replacement = "void",
      ),
    )
    for (returnStatement in ownReturns(node)) {
      returnValueRemoval(returnStatement)?.let { replacements.add(it) }
    }
    return JdtEdits.multiReplacementOrNull(JdtEdits.toDisjoint(replacements))
  }

  /** Rewrites one `return expr;` for a now-`void` method: drop `return ` if `expr` is a statement. */
  private fun returnValueRemoval(returnStatement: ReturnStatement): SingleTextReplacement? {
    val expression = returnStatement.expression ?: return null
    if (returnStatement.startPosition < 0 || expression.startPosition < 0) {
      return null
    }
    return if (JdtEdits.isStatementExpression(expression)) {
      // `return expr;` -> `expr;` by deleting the `return ` keyword that precedes the expression.
      SingleTextReplacement(
        offset = returnStatement.startPosition,
        length = expression.startPosition - returnStatement.startPosition,
      )
    } else {
      // `return expr;` -> `return;` by deleting just the value.
      SingleTextReplacement(offset = expression.startPosition, length = expression.length)
    }
  }

  /**
   * The [ReturnStatement]s that belong to [method] itself -- those reached without crossing into a
   * nested method, lambda, local type or anonymous class, each of which retargets `return`.
   */
  private fun ownReturns(method: MethodDeclaration): List<ReturnStatement> {
    val body = method.body ?: return emptyList()
    val returns = ArrayList<ReturnStatement>()
    body.accept(
      object : ASTVisitor() {
        override fun visit(node: ReturnStatement): Boolean {
          returns.add(node)
          return false
        }

        override fun visit(node: TypeDeclaration): Boolean = false

        override fun visit(node: AnonymousClassDeclaration): Boolean = false

        override fun visit(node: LambdaExpression): Boolean = false
      },
    )
    return returns
  }
}
