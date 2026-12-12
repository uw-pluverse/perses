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
import org.eclipse.jdt.core.dom.ASTNode
import org.eclipse.jdt.core.dom.ASTVisitor
import org.eclipse.jdt.core.dom.CompilationUnit
import org.eclipse.jdt.core.dom.ITypeBinding
import org.eclipse.jdt.core.dom.TypeDeclaration
import org.perses.astra.CrossFileEdit
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation
import org.perses.program.AbstractReductionFile

/**
 * The JDT port of clang_delta's `remove-base-class`, as a *cross-file* transformation: it collapses an
 * inheritance edge by **absorbing a base class into its subclasses and removing the base**. For a base
 * class `B` (declared in the set) with subclasses `S1..Sn` (also in the set), one variant copies `B`'s
 * member declarations into every `Si`, drops `extends B` from each, and deletes `B`'s own declaration.
 *
 * This is the whole-set reduction that the per-file passes and the file-deletion reducer cannot do on
 * their own: a base class that a subclass still extends (and whose inherited members the subclass uses)
 * cannot be deleted -- removing it leaves a dangling `extends` and unresolved inherited references. By
 * pulling `B`'s members down and severing the `extends`, the variant makes `B` unreferenced, so the
 * ordinary passes can then delete the now-orphaned `B` and the file-deletion reducer can drop a file
 * left empty by that removal. (Concretely, this is what lets a two-file `class A extends Base { ...
 * uses Base.m ... }` / `class Base { m }` reduce to a single self-contained file.)
 *
 * Following the porting guidelines, collection is liberal and syntax-first: the absorbed members are
 * re-serialized from the AST (their exact text/formatting does not matter), and the variant is emitted
 * even if `B` is still referenced elsewhere (a field type, a `new B()`, an external subclass), which
 * would make the result uncompilable -- property testing filters such variants downstream. Only direct
 * subclasses found in the set are flattened; interfaces are out of scope (a class's `extends` names a
 * single base class).
 */
class RemoveBaseClassAcrossFilesTransformation : AbstractCrossFileJdtTransformation() {
  override fun collectEdits(
    compilationUnits: Map<AbstractReductionFile<*, *>, CompilationUnit>,
  ): ImmutableList<CrossFileEdit> {
    // Every class in the set, keyed by its (generic) declaration so subclass->base lookups by binding
    // match regardless of type arguments.
    val classesByKey = HashMap<String, TypeSite>()
    compilationUnits.forEach { (file, compilationUnit) ->
      compilationUnit.accept(
        object : ASTVisitor() {
          override fun visit(node: TypeDeclaration): Boolean {
            val binding = node.resolveBinding()
            if (!node.isInterface && binding != null) {
              classesByKey[binding.typeDeclaration.key] = TypeSite(file, node, binding)
            }
            return super.visit(node)
          }
        },
      )
    }

    // Group each base (declared in the set) with the subclasses in the set that directly extend it.
    val subclassesByBaseKey = LinkedHashMap<String, MutableList<TypeSite>>()
    for (site in classesByKey.values) {
      val superKey =
        site.binding.superclass
          ?.typeDeclaration
          ?.key ?: continue
      if (classesByKey.containsKey(superKey)) {
        subclassesByBaseKey.getOrPut(superKey) { ArrayList() }.add(site)
      }
    }

    val edits = ImmutableList.builder<CrossFileEdit>()
    for ((baseKey, subclasses) in subclassesByBaseKey) {
      buildVariant(classesByKey.getValue(baseKey), subclasses)?.let { edits.add(it) }
    }
    return edits.build()
  }

  /**
   * Builds the whole-set edit that deletes [base] and, in every [subclass][subclasses], drops the
   * `extends [base]` clause and inserts [base]'s member declarations. Per-file the (possibly several)
   * deletions/insertions are grouped into one [SourceComputedEdit] -- the `extends`-keyword extent has
   * no AST node, so it is resolved against that file's source at apply time. Returns `null` if no file
   * ends up with an edit.
   */
  private fun buildVariant(
    base: TypeSite,
    subclasses: List<TypeSite>,
  ): CrossFileEdit? {
    // The base members, re-serialized from the AST (text fidelity is irrelevant per the guidelines).
    val membersText =
      base.node
        .bodyDeclarations()
        .joinToString(separator = "\n") { (it as ASTNode).toString().trimEnd() }

    // Each affected file accumulates replacement factories; offset-based ones ignore the source, the
    // `extends` removal reads it. They are combined disjointly per file at apply time.
    val factoriesByFile =
      LinkedHashMap<AbstractReductionFile<*, *>, MutableList<(String) -> SingleTextReplacement?>>()

    fun addFactory(
      file: AbstractReductionFile<*, *>,
      factory: (String) -> SingleTextReplacement?,
    ) {
      factoriesByFile.getOrPut(file) { ArrayList() }.add(factory)
    }

    // Remove the base class declaration itself.
    addFactory(base.file) { JdtEdits.deleteNode(base.node) }

    for (subclass in subclasses) {
      val superclassType = subclass.node.superclassType ?: continue
      // Drop `extends <base>` (keyword has no node -> scan the source for it).
      addFactory(
        subclass.file,
      ) { source ->
        extendsClauseDeletion(
          source,
          superclassType.startPosition,
          superclassType.length,
        )
      }
      // Insert the absorbed members just before the subclass's closing brace.
      if (membersText.isNotBlank()) {
        val insertOffset = subclass.node.startPosition + subclass.node.length - 1
        addFactory(
          subclass.file,
        ) { _ ->
          SingleTextReplacement(
            offset = insertOffset,
            length = 0,
            replacement = "\n$membersText\n",
          )
        }
      }
    }

    val editsByFile = ImmutableMap.builder<AbstractReductionFile<*, *>, Transformation>()
    factoriesByFile.forEach { (file, factories) ->
      editsByFile.put(
        file,
        SourceComputedEdit { source -> JdtEdits.toDisjoint(factories.mapNotNull { it(source) }) },
      )
    }
    val built = editsByFile.build()
    return if (built.isEmpty()) null else CrossFileEdit(built)
  }

  /**
   * The range removing `extends <type>` from a class header: from the `extends` keyword (no AST node,
   * located by scanning back from the superclass type) through the end of the superclass type. `null`
   * if the type has no valid position or the keyword cannot be found.
   */
  private fun extendsClauseDeletion(
    source: String,
    superclassTypeStart: Int,
    superclassTypeLength: Int,
  ): SingleTextReplacement? {
    if (superclassTypeStart < 0) {
      return null
    }
    val keywordStart = source.lastIndexOf("extends", superclassTypeStart)
    if (keywordStart < 0) {
      return null
    }
    return SingleTextReplacement(
      offset = keywordStart,
      length = superclassTypeStart + superclassTypeLength - keywordStart,
    )
  }

  /** A class declaration located in a specific file of the set, with its resolved binding. */
  private class TypeSite(
    val file: AbstractReductionFile<*, *>,
    val node: TypeDeclaration,
    val binding: ITypeBinding,
  )
}
