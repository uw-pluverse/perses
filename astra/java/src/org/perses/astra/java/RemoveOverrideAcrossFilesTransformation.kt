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
import com.google.common.collect.ImmutableMap
import org.eclipse.jdt.core.dom.ASTVisitor
import org.eclipse.jdt.core.dom.CompilationUnit
import org.eclipse.jdt.core.dom.IMethodBinding
import org.eclipse.jdt.core.dom.MethodDeclaration
import org.perses.astra.CrossFileEdit
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation
import org.perses.program.AbstractReductionFile

/**
 * Removes an *override family* -- a method together with every method that overrides it (directly or
 * transitively) anywhere in the file set -- in a single whole-set edit. This is the canonical
 * cross-file reduction: deleting a base method alone leaves dangling `@Override`s that no longer
 * compile, and deleting one override alone is just an ordinary single-file edit; only removing the
 * base declaration and *all* its overrides together yields a valid, interesting variant.
 *
 * Families are found by resolved bindings ([IMethodBinding.overrides]), so detection is semantic, not
 * textual, and never depends on an `@Override` annotation. Each family becomes one variant, so the
 * reducer can keep the families whose removal preserves the property and discard the rest. Methods
 * whose base lies outside the set (e.g. an override of `Object.toString`) form a one-member family
 * and are left untouched -- this pass only deletes declarations it can see and edit.
 */
class RemoveOverrideAcrossFilesTransformation : AbstractCrossFileJdtTransformation() {
  override fun collectEdits(
    compilationUnits: Map<AbstractReductionFile<*, *>, CompilationUnit>,
  ): ImmutableList<CrossFileEdit> {
    val methods = collectMethods(compilationUnits)
    if (methods.size < 2) {
      return ImmutableList.of()
    }
    val edits = ImmutableList.builder<CrossFileEdit>()
    for (family in OverrideFamilies.group(methods) { it.binding }) {
      // A family of one method has no override relationship within the set -- nothing cross-cutting
      // to remove, so leave it to the single-file passes.
      if (family.size >= 2) {
        edits.add(buildRemovalEdit(family))
      }
    }
    return edits.build()
  }

  private fun collectMethods(
    compilationUnits: Map<AbstractReductionFile<*, *>, CompilationUnit>,
  ): List<MethodSite> {
    val methods = ArrayList<MethodSite>()
    compilationUnits.forEach { (file, compilationUnit) ->
      compilationUnit.accept(
        object : ASTVisitor() {
          override fun visit(node: MethodDeclaration): Boolean {
            // Constructors cannot override; skip them. A null binding means resolution failed, so
            // skip rather than risk a mis-edit.
            if (!node.isConstructor) {
              node.resolveBinding()?.let { methods.add(MethodSite(file, node, it)) }
            }
            return super.visit(node)
          }
        },
      )
    }
    return methods
  }

  private fun buildRemovalEdit(family: List<MethodSite>): CrossFileEdit {
    val removalsByFile =
      LinkedHashMap<AbstractReductionFile<*, *>, MutableList<SingleTextReplacement>>()
    for (info in family) {
      JdtEdits.deleteNode(info.node)?.let {
        removalsByFile.getOrPut(info.file) { ArrayList() }.add(it)
      }
    }
    val editsByFile = ImmutableMap.builder<AbstractReductionFile<*, *>, Transformation>()
    removalsByFile.forEach { (file, removals) ->
      JdtEdits.multiReplacementOrNull(removals)?.let { editsByFile.put(file, it) }
    }
    return CrossFileEdit(editsByFile.build())
  }

  /** A method declaration located in a specific file of the set, with its resolved binding. */
  private class MethodSite(
    val file: AbstractReductionFile<*, *>,
    val node: MethodDeclaration,
    val binding: IMethodBinding,
  )
}
