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
import com.google.common.collect.ImmutableMap
import org.eclipse.jdt.core.dom.ASTVisitor
import org.eclipse.jdt.core.dom.ClassInstanceCreation
import org.eclipse.jdt.core.dom.CompilationUnit
import org.eclipse.jdt.core.dom.ConstructorInvocation
import org.eclipse.jdt.core.dom.IMethodBinding
import org.eclipse.jdt.core.dom.MethodDeclaration
import org.eclipse.jdt.core.dom.MethodInvocation
import org.eclipse.jdt.core.dom.SuperConstructorInvocation
import org.eclipse.jdt.core.dom.SuperMethodInvocation
import org.perses.alter.CrossFileEdit
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation
import org.perses.program.AbstractReductionFile

/**
 * The cross-file analogue of the per-file [RemoveMethodParameterTransformation]: it emits one
 * whole-set variant per formal parameter that deletes that parameter from the declaration *together
 * with the matching positional argument at every call site anywhere in the file set*. The per-file
 * pass can only coordinate a declaration and its call sites when they live in the same file; the
 * common Java case is the opposite -- a method declared in one file and called from another (e.g. a
 * base method `M.foo(a, b, c)` invoked as `foo(x, y, z)` from a subclass in a different file). There,
 * deleting the parameter alone breaks the cross-file call, and deleting the argument alone breaks the
 * signature; only the coordinated whole-set edit yields a coherent variant.
 *
 * As in the per-file pass, the unit of coordination is the *override family* (see [OverrideFamilies]),
 * here grouped across the whole set: a parameter is dropped from a base method and **every method
 * that overrides it** in any file at once, along with all of their call sites. A method with no
 * overrides forms a one-member family, recovering the ordinary single-declaration case -- which is
 * still cross-file whenever that declaration is called from another file.
 *
 * Call sites are matched by resolved bindings normalized to the original declaration via
 * `methodDeclaration.key` (semantic, not textual, so overloading is handled), tagged with the file
 * they live in so each edit lands in the right file. Unresolved bindings are simply not matched,
 * leaving the variant smaller rather than mis-edited, per the porting guidelines.
 *
 * To avoid duplicating the per-file pass, a variant is emitted only when its edit genuinely spans two
 * or more files; a parameter whose declaration and every call site sit in one file is left to
 * [RemoveMethodParameterTransformation].
 */
class RemoveMethodParameterAcrossFilesTransformation : AbstractCrossFileJdtTransformation() {
  override fun collectEdits(
    compilationUnits: Map<AbstractReductionFile<*, *>, CompilationUnit>,
  ): ImmutableList<CrossFileEdit> {
    // Index every call site by the key of the declaration it resolves to, tagged with its file, so
    // each method can find its arguments (wherever they are) in one pass over the whole set.
    val argumentSitesByMethodKey = HashMap<String, MutableList<ArgumentSite>>()
    val methods = ArrayList<MethodSite>()
    compilationUnits.forEach { (file, compilationUnit) ->
      compilationUnit.accept(
        object : ASTVisitor() {
          override fun visit(node: MethodDeclaration): Boolean {
            val binding = node.resolveBinding()
            if (node.parameters().isNotEmpty() && binding != null) {
              methods.add(MethodSite(file, node, binding))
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
              argumentSitesByMethodKey
                .getOrPut(
                  key,
                ) { ArrayList() }
                .add(ArgumentSite(file, arguments))
            }
          }
        },
      )
    }

    val edits = ImmutableList.builder<CrossFileEdit>()
    for (family in OverrideFamilies.group(methods) { it.binding }) {
      // All members share a name and parameter count (the families bucket on both), so any member's
      // parameter count is the family's.
      val parameterCount =
        family
          .first()
          .node
          .parameters()
          .size
      for (parameterIndex in 0 until parameterCount) {
        buildVariant(family, parameterIndex, argumentSitesByMethodKey)?.let { edits.add(it) }
      }
    }
    return edits.build()
  }

  /**
   * Builds the whole-set edit that drops parameter [parameterIndex] from every member of [family] and
   * the same-position argument from every call site of any member, grouping the per-file text
   * deletions into one [Transformation] per file. Returns `null` unless the resulting edit touches at
   * least two files -- single-file cases belong to [RemoveMethodParameterTransformation].
   */
  private fun buildVariant(
    family: List<MethodSite>,
    parameterIndex: Int,
    argumentSitesByMethodKey: Map<String, MutableList<ArgumentSite>>,
  ): CrossFileEdit? {
    val rangesByFile =
      LinkedHashMap<AbstractReductionFile<*, *>, MutableList<SingleTextReplacement>>()
    for (member in family) {
      JdtEdits.commaSeparatedElementDeletion(member.node.parameters(), parameterIndex)?.let {
        rangesByFile.getOrPut(member.file) { ArrayList() }.add(it)
      }
      val sites = argumentSitesByMethodKey[member.binding.methodDeclaration.key] ?: emptyList()
      for (site in sites) {
        // A call may supply fewer arguments than the declaration has parameters (e.g. varargs); only
        // touch a call that actually has an argument in this position.
        if (parameterIndex < site.arguments.size) {
          JdtEdits.commaSeparatedElementDeletion(site.arguments, parameterIndex)?.let {
            rangesByFile.getOrPut(site.file) { ArrayList() }.add(it)
          }
        }
      }
    }
    val editsByFile = ImmutableMap.builder<AbstractReductionFile<*, *>, Transformation>()
    rangesByFile.forEach { (file, ranges) ->
      // Nested calls can yield overlapping deletions within a file (an argument that itself contains a
      // call whose argument is also dropped); keep only the disjoint, outermost ranges.
      JdtEdits
        .multiReplacementOrNull(
          JdtEdits.toDisjoint(ranges),
        )?.let { editsByFile.put(file, it) }
    }
    val built = editsByFile.build()
    return if (built.size >= 2) CrossFileEdit(built) else null
  }

  /** A method declaration located in a specific file of the set, with its resolved binding. */
  private class MethodSite(
    val file: AbstractReductionFile<*, *>,
    val node: MethodDeclaration,
    val binding: IMethodBinding,
  )

  /** A call site's argument list, tagged with the file it lives in. */
  private class ArgumentSite(
    val file: AbstractReductionFile<*, *>,
    val arguments: List<*>,
  )
}
