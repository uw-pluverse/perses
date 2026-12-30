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
import org.eclipse.jdt.core.dom.IMethodBinding
import org.eclipse.jdt.core.dom.ITypeBinding
import org.eclipse.jdt.core.dom.MethodDeclaration
import org.eclipse.jdt.core.dom.Type
import org.eclipse.jdt.core.dom.TypeDeclaration
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * Removes a superinterface from a class's `implements` clause **together with every method in the
 * class that implements one of that interface's methods**. The two are entangled: a concrete class
 * that `implements I` must define `I`'s abstract methods, so deleting `implements I` alone leaves
 * those methods overriding nothing (and any use of `I`'s default methods dangling), while deleting the
 * implementing method alone leaves the class no longer satisfying `I` -- neither single deletion
 * compiles. Only removing the interface and its implementing methods in one edit yields a coherent
 * variant, which is why a spar-tree pass (one node at a time) cannot make this reduction.
 *
 * Implementing methods are found semantically, via [IMethodBinding.overrides] against the interface's
 * (transitively inherited) methods. A variant is emitted only when at least one implementing method is
 * found; an interface with no implemented methods (a marker, or one contributing only default methods)
 * is just an optional clause the ordinary passes can drop, so it is left to them.
 *
 * Per the porting guidelines, collection is liberal: the variant is emitted even if other code still
 * depends on the interface (making the result uncompilable); property testing filters such variants.
 */
class RemoveImplementedInterfaceTransformation : AbstractJdtTransformation() {
  override fun collectTransformations(
    compilationUnit: CompilationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    compilationUnit.accept(
      object : ASTVisitor() {
        override fun visit(node: TypeDeclaration): Boolean {
          // Only classes implement interfaces; an interface's `extends` list is a different concept.
          if (!node.isInterface) {
            collectForClass(node, transformations)
          }
          return super.visit(node)
        }
      },
    )
    return transformations.build()
  }

  private fun collectForClass(
    node: TypeDeclaration,
    transformations: ImmutableList.Builder<Transformation>,
  ) {
    val interfaces = node.superInterfaceTypes()
    if (interfaces.isEmpty()) {
      return
    }
    val classMethods = node.methods.toList()
    for (index in interfaces.indices) {
      val interfaceBinding = (interfaces[index] as Type).resolveBinding() ?: continue
      val interfaceMethods = allInterfaceMethods(interfaceBinding)
      if (interfaceMethods.isEmpty()) {
        continue
      }
      val implementingMethods =
        classMethods.filter { method ->
          val binding = method.resolveBinding() ?: return@filter false
          interfaceMethods.any { binding.overrides(it) }
        }
      // Nothing to coordinate -- removing a bare clause is the ordinary passes' job.
      if (implementingMethods.isNotEmpty()) {
        transformations.add(buildVariant(interfaces, index, implementingMethods))
      }
    }
  }

  /** Every method declared on [interfaceBinding] or any interface it (transitively) extends. */
  private fun allInterfaceMethods(interfaceBinding: ITypeBinding): List<IMethodBinding> {
    val methods = ArrayList<IMethodBinding>()
    val seen = HashSet<String>()

    fun walk(type: ITypeBinding?) {
      if (type == null || !seen.add(type.key)) {
        return
      }
      methods.addAll(type.declaredMethods)
      type.interfaces.forEach { walk(it) }
    }
    walk(interfaceBinding)
    return methods
  }

  /**
   * Builds the edit that drops the interface at [index] from [interfaces] and deletes every method in
   * [implementingMethods]. The interface clause's exact extent -- the `implements`/`,` punctuation,
   * which has no AST node -- is resolved against the source at apply time.
   */
  private fun buildVariant(
    interfaces: List<*>,
    index: Int,
    implementingMethods: List<MethodDeclaration>,
  ): Transformation {
    return SourceComputedEdit { source ->
      val replacements = ArrayList<SingleTextReplacement>()
      interfaceClauseDeletion(source, interfaces, index)?.let { replacements.add(it) }
        ?: return@SourceComputedEdit emptyList()
      implementingMethods.forEach { method ->
        JdtEdits.deleteNode(method)?.let { replacements.add(it) }
      }
      JdtEdits.toDisjoint(replacements)
    }
  }

  /**
   * The range removing interface [index]. When it is the sole interface, the whole `implements I`
   * clause goes (from the `implements` keyword through the type); otherwise just the element and one
   * adjacent comma, leaving the keyword and the surviving interfaces.
   */
  private fun interfaceClauseDeletion(
    source: String,
    interfaces: List<*>,
    index: Int,
  ): SingleTextReplacement? {
    if (interfaces.size > 1) {
      return JdtEdits.commaSeparatedElementDeletion(interfaces, index)
    }
    val onlyInterface = interfaces[index] as Type
    val start = onlyInterface.startPosition
    if (start < 0) {
      return null
    }
    val keywordStart = source.lastIndexOf("implements", start)
    if (keywordStart < 0) {
      return null
    }
    return SingleTextReplacement(
      offset = keywordStart,
      length =
        start + onlyInterface.length - keywordStart,
    )
  }
}
