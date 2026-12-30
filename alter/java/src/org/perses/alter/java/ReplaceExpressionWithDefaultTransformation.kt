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
import org.eclipse.jdt.core.dom.Assignment
import org.eclipse.jdt.core.dom.ClassInstanceCreation
import org.eclipse.jdt.core.dom.CompilationUnit
import org.eclipse.jdt.core.dom.Expression
import org.eclipse.jdt.core.dom.ExpressionStatement
import org.eclipse.jdt.core.dom.FieldAccess
import org.eclipse.jdt.core.dom.ITypeBinding
import org.eclipse.jdt.core.dom.IVariableBinding
import org.eclipse.jdt.core.dom.MethodInvocation
import org.eclipse.jdt.core.dom.Name
import org.eclipse.jdt.core.dom.PostfixExpression
import org.eclipse.jdt.core.dom.PrefixExpression
import org.eclipse.jdt.core.dom.QualifiedName
import org.eclipse.jdt.core.dom.SimpleName
import org.eclipse.jdt.core.dom.SingleVariableDeclaration
import org.eclipse.jdt.core.dom.VariableDeclarationFragment
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * Replaces a value expression with the default literal of its type -- a reference with `null`, a
 * numeric with `0`, a boolean with `false` -- the Java analogue of clang_delta's callexpr-to-value.
 * Collapsing a method call or a variable read to a constant severs the dependency on whatever produced
 * it (a field, a helper method, an import), so the ordinary passes can then delete that, which is the
 * standard way a value gets pried out of an otherwise load-bearing expression. A spar-tree pass cannot
 * do this: substituting a literal for an expression is a rewrite, not a subtree deletion.
 *
 * Targeted expressions are method calls, constructor calls, field accesses, and variable reads (a name
 * resolving to a variable). Positions where a literal would be ill-formed are skipped -- an expression
 * statement (`expr;`), the target of an assignment, and the operand of `++`/`--`. Per the porting
 * guidelines, collection is otherwise liberal: a replacement that does not type-check in context is
 * emitted anyway and filtered by property testing.
 */
class ReplaceExpressionWithDefaultTransformation : AbstractJdtTransformation() {
  override fun collectTransformations(
    compilationUnit: CompilationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    compilationUnit.accept(
      object : ASTVisitor() {
        override fun visit(node: MethodInvocation): Boolean {
          replacement(node)?.let { transformations.add(it) }
          return super.visit(node)
        }

        override fun visit(node: ClassInstanceCreation): Boolean {
          replacement(node)?.let { transformations.add(it) }
          return super.visit(node)
        }

        override fun visit(node: FieldAccess): Boolean {
          replacement(node)?.let { transformations.add(it) }
          return super.visit(node)
        }

        override fun visit(node: SimpleName): Boolean {
          if (isVariableRead(node)) {
            replacement(node)?.let { transformations.add(it) }
          }
          return super.visit(node)
        }

        override fun visit(node: QualifiedName): Boolean {
          if (isVariableRead(node)) {
            replacement(node)?.let { transformations.add(it) }
          }
          return super.visit(node)
        }
      },
    )
    return transformations.build()
  }

  /** A name that reads a variable (field/local/parameter) and is not a sub-part of a larger name. */
  private fun isVariableRead(name: Name): Boolean {
    if (name.resolveBinding() !is IVariableBinding) {
      return false
    }
    val parent = name.parent
    if (parent is QualifiedName || parent is FieldAccess) {
      return false
    }
    // The declaration name of a variable is not a read -- replacing it would be ill-formed.
    val location = name.locationInParent
    return location != VariableDeclarationFragment.NAME_PROPERTY &&
      location != SingleVariableDeclaration.NAME_PROPERTY
  }

  private fun replacement(expression: Expression): SingleTextReplacement? {
    if (expression.startPosition < 0 || !isReplaceablePosition(expression)) {
      return null
    }
    val literal = defaultLiteral(expression.resolveTypeBinding() ?: return null) ?: return null
    return SingleTextReplacement(
      offset = expression.startPosition,
      length = expression.length,
      replacement = literal,
    )
  }

  /** False where a bare literal cannot syntactically stand: a statement, an assignment target, `++`/`--`. */
  private fun isReplaceablePosition(expression: Expression): Boolean {
    val parent = expression.parent
    return when {
      parent is ExpressionStatement -> false
      parent is Assignment && parent.leftHandSide === expression -> false
      parent is PostfixExpression -> false
      parent is PrefixExpression &&
        (
          parent.operator == PrefixExpression.Operator.INCREMENT ||
            parent.operator == PrefixExpression.Operator.DECREMENT
        ) -> false
      else -> true
    }
  }

  private fun defaultLiteral(type: ITypeBinding): String? =
    when {
      !type.isPrimitive -> "null"
      type.name == "void" -> null
      type.name == "boolean" -> "false"
      else -> "0"
    }
}
