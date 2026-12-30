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
import org.eclipse.jdt.core.dom.ConstructorInvocation
import org.eclipse.jdt.core.dom.MethodDeclaration
import org.eclipse.jdt.core.dom.MethodInvocation
import org.eclipse.jdt.core.dom.SuperConstructorInvocation
import org.eclipse.jdt.core.dom.SuperMethodInvocation
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * The JDT port of clang_delta's `remove-unused-function-param`, generalized in the alter style: it
 * emits one variant per formal parameter that deletes that parameter *together with the matching
 * positional argument at every call site in the file*. Removing the declared parameter alone would
 * break every call, and removing an argument alone would break the signature; only the coordinated
 * edit yields a coherent, interesting variant.
 *
 * Crucially, the unit of coordination is the *override family*, not a single method: a parameter is
 * dropped from a base method and **every method that overrides it** at once (along with all their call
 * sites). Java requires an override to keep the base's signature, so thinning a parameter from only
 * one side leaves the override relationship broken; grouping by [OverrideFamilies] and editing the
 * whole family together is what makes the variant coherent. A method with no overrides forms a
 * one-member family, recovering the ordinary single-method case.
 *
 * Call sites are matched by resolved bindings ([MethodInvocation.resolveMethodBinding] and the
 * constructor-invocation analogues), normalized to the original declaration via
 * `getMethodDeclaration().getKey()`, so detection is semantic rather than textual and survives
 * overloading. When a binding cannot be resolved the call site is simply not matched and the variant
 * is left smaller, never mis-edited.
 *
 * Following the porting guidelines, collection is liberal: a parameter that is actually *used* in a
 * body still yields a variant (which may not compile), because property testing filters variants
 * during reduction. Cross-file call sites and cross-file override families are out of scope for this
 * per-file pass.
 */
class RemoveMethodParameterTransformation : AbstractJdtTransformation() {
  override fun collectTransformations(
    compilationUnit: CompilationUnit,
  ): ImmutableList<Transformation> {
    // Index every call site by the key of the declaration it resolves to, so each method can find its
    // arguments in one pass instead of re-scanning the tree per method.
    val argumentListsByMethodKey = HashMap<String, MutableList<List<*>>>()
    val methods = ArrayList<MethodDeclaration>()
    compilationUnit.accept(
      object : ASTVisitor() {
        override fun visit(node: MethodDeclaration): Boolean {
          if (node.parameters().isNotEmpty() && node.resolveBinding() != null) {
            methods.add(node)
          }
          return super.visit(node)
        }

        override fun visit(node: MethodInvocation): Boolean {
          record(node.resolveMethodBinding()?.methodDeclaration?.key, node.arguments())
          return super.visit(node)
        }

        override fun visit(node: SuperMethodInvocation): Boolean {
          record(node.resolveMethodBinding()?.methodDeclaration?.key, node.arguments())
          return super.visit(node)
        }

        override fun visit(node: ClassInstanceCreation): Boolean {
          record(node.resolveConstructorBinding()?.methodDeclaration?.key, node.arguments())
          return super.visit(node)
        }

        override fun visit(node: ConstructorInvocation): Boolean {
          record(node.resolveConstructorBinding()?.methodDeclaration?.key, node.arguments())
          return super.visit(node)
        }

        override fun visit(node: SuperConstructorInvocation): Boolean {
          record(node.resolveConstructorBinding()?.methodDeclaration?.key, node.arguments())
          return super.visit(node)
        }

        private fun record(
          key: String?,
          arguments: List<*>,
        ) {
          if (key != null) {
            argumentListsByMethodKey.getOrPut(key) { ArrayList() }.add(arguments)
          }
        }
      },
    )

    val transformations = ImmutableList.builder<Transformation>()
    // Every method collected above has a non-null binding (filtered in the visitor), so reading it
    // back for the override-family grouping is safe.
    for (family in OverrideFamilies.group(methods) { it.resolveBinding()!! }) {
      // All members share a name and parameter count (the families bucket on both), so any member's
      // parameter count is the family's.
      val parameterCount = family.first().parameters().size
      for (parameterIndex in 0 until parameterCount) {
        buildVariant(
          family,
          parameterIndex,
          argumentListsByMethodKey,
        )?.let { transformations.add(it) }
      }
    }
    return transformations.build()
  }

  /**
   * Builds the variant that drops parameter [parameterIndex] from every member of [family] and the
   * same-position argument from every call site of any member. Returns `null` if no deletable range
   * can be computed (e.g. recovered nodes with invalid source positions).
   */
  private fun buildVariant(
    family: List<MethodDeclaration>,
    parameterIndex: Int,
    argumentListsByMethodKey: Map<String, MutableList<List<*>>>,
  ): Transformation? {
    val ranges = ArrayList<SingleTextReplacement>()
    for (member in family) {
      JdtEdits
        .commaSeparatedElementDeletion(
          member.parameters(),
          parameterIndex,
        )?.let { ranges.add(it) }
      val callArgumentLists =
        argumentListsByMethodKey[member.resolveBinding()!!.methodDeclaration.key] ?: emptyList()
      for (arguments in callArgumentLists) {
        // A call may supply fewer arguments than the declaration has parameters (e.g. varargs); only
        // touch a call that actually has an argument in this position.
        if (parameterIndex < arguments.size) {
          JdtEdits.commaSeparatedElementDeletion(arguments, parameterIndex)?.let { ranges.add(it) }
        }
      }
    }
    // Nested calls can yield overlapping deletions (an argument that itself contains a call whose
    // argument is also dropped); keep only the disjoint, outermost ranges.
    return JdtEdits.multiReplacementOrNull(JdtEdits.toDisjoint(ranges))
  }
}
