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
import org.eclipse.jdt.core.dom.CompilationUnit
import org.eclipse.jdt.core.dom.MethodDeclaration
import org.eclipse.jdt.core.dom.PrimitiveType
import org.eclipse.jdt.core.dom.ReturnStatement
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * Turns a parameterless method whose entire body is `return E;` into a field initialized with `E`:
 * `T m() { return E; }` becomes `T m = E;`. During reduction a method often survives only because its
 * body holds a load-bearing expression (the one that still triggers the bug); once everything else is
 * gone, the method header and `return` are pure scaffolding. A spar-tree pass cannot shed them -- it
 * can delete the whole method (losing `E`) or the `return E` (losing the method's reason to exist),
 * but it cannot change a method declaration into a field, which is a different kind of construct.
 *
 * Emitted for any non-constructor, non-generic, parameterless method with a non-`void` return type
 * whose body is a single `return E;` with a value. The method need not be unreferenced: if it is still
 * called, the rewrite makes `m()` ill-formed and property testing discards the variant, so per the
 * porting guidelines collection stays liberal and leaves validity to the test.
 */
class MethodToFieldTransformation : AbstractJdtTransformation() {
  override fun collectTransformations(
    compilationUnit: CompilationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    compilationUnit.accept(
      object : ASTVisitor() {
        override fun visit(node: MethodDeclaration): Boolean {
          rewrite(node)?.let { transformations.add(it) }
          return super.visit(node)
        }
      },
    )
    return transformations.build()
  }

  private fun rewrite(node: MethodDeclaration): Transformation? {
    if (node.isConstructor ||
      node.parameters().isNotEmpty() ||
      node.typeParameters().isNotEmpty()
    ) {
      return null
    }
    val returnType = node.returnType2 ?: return null
    if (returnType is PrimitiveType && returnType.primitiveTypeCode == PrimitiveType.VOID) {
      return null
    }
    val body = node.body ?: return null
    val returnStatement = body.statements().singleOrNull() as? ReturnStatement ?: return null
    val value = returnStatement.expression ?: return null

    val methodStart = node.startPosition
    val returnTypeStart = returnType.startPosition
    val valueStart = value.startPosition
    if (methodStart < 0 || returnTypeStart < 0 || valueStart < 0) {
      return null
    }
    val name = node.name.identifier
    val prefixEnd = returnTypeStart + returnType.length
    val methodLength = node.length
    val valueEnd = valueStart + value.length
    return SourceComputedEdit { source ->
      if (methodStart + methodLength > source.length ||
        prefixEnd > source.length ||
        valueEnd > source.length
      ) {
        emptyList()
      } else {
        // `<modifiers + return type> <name> = <value>;`, e.g. `static Object m` + ` b` + ` = E;`.
        val fieldText =
          "${source.substring(
            methodStart,
            prefixEnd,
          )} $name = ${source.substring(valueStart, valueEnd)};"
        listOf(
          SingleTextReplacement(
            offset = methodStart,
            length = methodLength,
            replacement = fieldText,
          ),
        )
      }
    }
  }
}
