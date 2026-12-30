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
import org.eclipse.jdt.core.dom.ClassInstanceCreation
import org.eclipse.jdt.core.dom.CompilationUnit
import org.eclipse.jdt.core.dom.FieldDeclaration
import org.eclipse.jdt.core.dom.ITypeBinding
import org.eclipse.jdt.core.dom.MethodDeclaration
import org.eclipse.jdt.core.dom.Type
import org.eclipse.jdt.core.dom.VariableDeclarationStatement
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * Generalizes a reference type to one of its supertypes -- the Java analogue of clang_delta's
 * `replace-derived-class-with-base`. For a type written in a declaration or anonymous-base position it
 * emits one variant per *proper supertype* (the superclass chain and every transitively-implemented
 * interface) and one for [Object]. Replacing a type with a supertype keeps every value assignment-
 * compatible, so widening a declared type is always sound; what it unlocks is the *removal of members*
 * the narrower type forced -- most importantly, downgrading an anonymous class's base from an
 * interface to `Object` makes its mandatory method implementations (and any now-unused import)
 * deletable by the ordinary passes. A spar-tree pass cannot do this: rewriting `Foo` to `Object` is a
 * substitution, not a subtree deletion.
 *
 * `Object` is always offered (the universal supertype: always in scope, no binding needed, sheds all
 * members), and the intermediate supertypes are offered too, because a value consumed at a fixed
 * supertype cannot always widen straight to `Object` in one step -- the reducer's fixpoint chains the
 * per-site widenings (field type, then return type, then the anonymous base) until the base reaches a
 * type with no obligations. Per the porting guidelines, collection is liberal: a widening that does
 * not type-check in its surroundings is emitted anyway and filtered by property testing.
 *
 * Targeted positions: an anonymous class's base type, a method's return type, and field/local-variable
 * declaration types. Parameter types (which change overload/override identity) are out of scope.
 */
class ReplaceTypeWithSupertypeTransformation : AbstractJdtTransformation() {
  override fun collectTransformations(
    compilationUnit: CompilationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    compilationUnit.accept(
      object : ASTVisitor() {
        override fun visit(node: ClassInstanceCreation): Boolean {
          // Only an anonymous creation forces its base type's members; a plain `new Foo()` does not.
          if (node.anonymousClassDeclaration != null) {
            generalize(node.type, transformations)
          }
          return super.visit(node)
        }

        override fun visit(node: MethodDeclaration): Boolean {
          node.returnType2?.let { generalize(it, transformations) }
          return super.visit(node)
        }

        override fun visit(node: FieldDeclaration): Boolean {
          generalize(node.type, transformations)
          return super.visit(node)
        }

        override fun visit(node: VariableDeclarationStatement): Boolean {
          generalize(node.type, transformations)
          return super.visit(node)
        }
      },
    )
    return transformations.build()
  }

  /** Emits one type-replacement variant per supertype of [type] (plus `Object`). */
  private fun generalize(
    type: Type,
    transformations: ImmutableList.Builder<Transformation>,
  ) {
    if (type.startPosition < 0) {
      return
    }
    val binding = type.resolveBinding() ?: return
    // Only reference types have supertypes to widen to; primitives, arrays and `Object` itself do not.
    if (binding.isPrimitive ||
      binding.isArray ||
      binding.erasure.qualifiedName == "java.lang.Object"
    ) {
      return
    }
    for (supertypeName in supertypeNames(binding)) {
      transformations.add(
        SingleTextReplacement(
          offset = type.startPosition,
          length = type.length,
          replacement = supertypeName,
        ),
      )
    }
  }

  /**
   * The simple names of every proper supertype of [binding] -- superclass chain and all transitively
   * implemented interfaces -- with `Object` last and [binding]'s own name excluded. Simple names are
   * used (rather than fully-qualified), so an intermediate supertype resolves only when it is already
   * in scope; `Object` always is.
   */
  private fun supertypeNames(binding: ITypeBinding): List<String> {
    val names = LinkedHashSet<String>()
    val visited = HashSet<String>()
    val queue = ArrayDeque<ITypeBinding>()

    fun enqueueSupertypes(type: ITypeBinding) {
      type.superclass?.let { queue.add(it) }
      type.interfaces.forEach { queue.add(it) }
    }
    enqueueSupertypes(binding)
    while (queue.isNotEmpty()) {
      val supertype = queue.removeFirst()
      val name = supertype.erasure.name
      if (visited.add(name)) {
        names.add(name)
        enqueueSupertypes(supertype)
      }
    }
    names.add("Object")
    names.remove(binding.erasure.name)
    return names.toList()
  }
}
