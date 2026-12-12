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
import org.eclipse.jdt.core.dom.MethodDeclaration
import org.eclipse.jdt.core.dom.Modifier
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * Turns an `abstract` method into a concrete, empty-bodied one: it deletes the `abstract` modifier and
 * replaces the declaration's terminating `;` with `{}`. This is a coordinated edit -- modifier removal
 * *plus* body synthesis -- that the spar-tree pass cannot make: it can delete the `abstract` keyword
 * but cannot add the `{}` body, so deleting the keyword alone yields an uncompilable bodyless method
 * in a class. Hence this is not subsumed by the main reducers. Collapsing an abstract method to a
 * no-op concrete one is frequently what unlocks deleting the enclosing abstract class hierarchy.
 *
 * Only methods that carry an explicit `abstract` modifier and have no body are rewritten; interface
 * methods (implicitly abstract, no modifier node) and `native` methods are left untouched, since they
 * have no `abstract` keyword to remove. Per the porting guidelines the result need not be meaningful
 * (the synthesized body just returns nothing); property testing filters non-interesting variants.
 */
class MakeAbstractMethodConcreteTransformation : AbstractJdtTransformation() {
  override fun collectTransformations(
    compilationUnit: CompilationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    compilationUnit.accept(
      object : ASTVisitor() {
        override fun visit(node: MethodDeclaration): Boolean {
          if (!node.isConstructor && node.body == null) {
            val abstractModifier = explicitAbstractModifier(node)
            if (abstractModifier != null) {
              buildVariant(node, abstractModifier)?.let { transformations.add(it) }
            }
          }
          return super.visit(node)
        }
      },
    )
    return transformations.build()
  }

  private fun explicitAbstractModifier(node: MethodDeclaration): Modifier? =
    node.modifiers().filterIsInstance<Modifier>().firstOrNull {
      it.isAbstract &&
        it.startPosition >= 0
    }

  /**
   * Deletes the `abstract` keyword and rewrites the trailing `;` (the last character of an abstract
   * method declaration) into a ` {}` body. Returns `null` if either position is unavailable.
   */
  private fun buildVariant(
    node: MethodDeclaration,
    abstractModifier: Modifier,
  ): Transformation? {
    val declarationEnd = node.startPosition + node.length
    if (node.startPosition < 0 || declarationEnd <= 0) {
      return null
    }
    val removeAbstract = JdtEdits.deleteNode(abstractModifier) ?: return null
    // An abstract method declaration's source extent ends at its `;`; turn that into an empty body.
    val addBody =
      SingleTextReplacement(offset = declarationEnd - 1, length = 1, replacement = " {}")
    return JdtEdits.multiReplacementOrNull(listOf(removeAbstract, addBody))
  }
}
