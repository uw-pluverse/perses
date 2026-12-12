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
import org.eclipse.jdt.core.dom.ParameterizedType
import org.eclipse.jdt.core.dom.TypeDeclaration
import org.perses.astra.CrossFileEdit
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation
import org.perses.program.AbstractReductionFile

/**
 * The cross-file analogue of the per-file [RemoveTypeParameterTransformation]: it emits one whole-set
 * variant per class/interface type parameter that deletes that parameter from the declaration
 * *together with the matching type argument at every parameterized use of that type anywhere in the
 * file set*. The per-file pass can only coordinate a declaration and its uses when they live in the
 * same file; the common Java case is the opposite -- a generic type declared in one file and
 * instantiated from another (e.g. `class Foo<A, B> {}` in one file used as `new Foo<X, Y>(){}` in a
 * subclass/caller in a different file). There, deleting the parameter alone leaves the cross-file use
 * over-applied, and deleting the argument alone leaves the declaration unchanged; only the coordinated
 * whole-set edit yields a coherent variant. This is the type-parameter sibling of
 * [RemoveMethodParameterAcrossFilesTransformation].
 *
 * Uses are matched to the declaration by resolved binding key
 * ([org.eclipse.jdt.core.dom.ITypeBinding.getTypeDeclaration]), tagged with the file they live in, so
 * detection is semantic (survives shadowing/qualification) and each edit lands in the right file. A
 * use nested inside another matched use (`Box<Box<int[]>>`) is skipped because the outer edit already
 * deletes it. Unresolved bindings are simply not matched, leaving the variant smaller rather than
 * mis-edited, per the porting guidelines (a produced variant may still not compile -- e.g. a remaining
 * bare reference to the dropped type variable -- and property testing filters those out).
 *
 * To avoid duplicating the per-file pass, a variant is emitted only when its edit genuinely spans two
 * or more files; a type parameter whose declaration and every use sit in one file is left to
 * [RemoveTypeParameterTransformation]. Type parameters on generic *methods* are out of scope, as in
 * the per-file pass.
 */
class RemoveTypeParameterAcrossFilesTransformation : AbstractCrossFileJdtTransformation() {
  override fun collectEdits(
    compilationUnits: Map<AbstractReductionFile<*, *>, CompilationUnit>,
  ): ImmutableList<CrossFileEdit> {
    // Index every parameterized use by the key of the generic type it instantiates, tagged with its
    // file, so each declaration can find its uses (wherever they are) in one pass over the whole set.
    val usesByTypeKey = HashMap<String, MutableList<UseSite>>()
    val declarations = ArrayList<DeclarationSite>()
    compilationUnits.forEach { (file, compilationUnit) ->
      compilationUnit.accept(
        object : ASTVisitor() {
          override fun visit(node: TypeDeclaration): Boolean {
            val binding = node.resolveBinding()
            if (node.typeParameters().isNotEmpty() && binding != null) {
              declarations.add(DeclarationSite(file, node, binding.typeDeclaration.key))
            }
            return super.visit(node)
          }

          override fun visit(node: ParameterizedType): Boolean {
            val key = node.resolveBinding()?.typeDeclaration?.key
            if (key != null) {
              usesByTypeKey.getOrPut(key) { ArrayList() }.add(UseSite(file, node))
            }
            return super.visit(node)
          }
        },
      )
    }

    val edits = ImmutableList.builder<CrossFileEdit>()
    for (declaration in declarations) {
      // Keep only the outermost uses; an inner use is removed wholesale by its enclosing use's edit.
      val uses =
        (usesByTypeKey[declaration.key] ?: emptyList())
          .filterNot { JdtEdits.isParameterizedTypeNestedUnder(it.node, declaration.key) }
      val typeParameters = declaration.node.typeParameters()
      for (parameterIndex in typeParameters.indices) {
        buildVariant(declaration, parameterIndex, uses)?.let { edits.add(it) }
      }
    }
    return edits.build()
  }

  /**
   * Builds the whole-set edit dropping type parameter [parameterIndex] from [declaration] and the
   * same-position type argument from every use in [uses], grouping the per-file deletions into one
   * [Transformation] per file. Returns `null` unless the resulting edit touches at least two files --
   * single-file cases belong to [RemoveTypeParameterTransformation]. The exact ranges -- which for the
   * single-parameter case span the `<`/`>` brackets that have no AST node -- are finished against each
   * file's source at apply time via [SourceComputedEdit].
   */
  private fun buildVariant(
    declaration: DeclarationSite,
    parameterIndex: Int,
    uses: List<UseSite>,
  ): CrossFileEdit? {
    // Per file, the producers that compute (at apply time, when the source is in hand) the ranges to
    // delete: the declaration's type parameter in its file, and the matching type argument per use.
    val producersByFile =
      LinkedHashMap<AbstractReductionFile<*, *>, MutableList<(String) -> SingleTextReplacement?>>()
    val typeParameters = declaration.node.typeParameters()
    producersByFile
      .getOrPut(declaration.file) { ArrayList() }
      .add { source -> JdtEdits.angleClauseElementDeletion(source, typeParameters, parameterIndex) }
    for (use in uses) {
      val arguments = use.node.typeArguments()
      // A raw or diamond use, or one with fewer arguments, has nothing in this position.
      if (parameterIndex < arguments.size) {
        producersByFile
          .getOrPut(use.file) { ArrayList() }
          .add { JdtEdits.angleArgumentDeletion(use.node, arguments, parameterIndex) }
      }
    }
    if (producersByFile.size < 2) {
      return null
    }
    val editsByFile = ImmutableMap.builder<AbstractReductionFile<*, *>, Transformation>()
    producersByFile.forEach { (file, producers) ->
      // Deletions within a file are disjoint (declaration header vs. type references, outermost uses
      // only), but pass through toDisjoint defensively so MultiTextReplacement always sees a safe set.
      editsByFile.put(
        file,
        SourceComputedEdit { source -> JdtEdits.toDisjoint(producers.mapNotNull { it(source) }) },
      )
    }
    return CrossFileEdit(editsByFile.build())
  }

  /** A generic type declaration located in a specific file, with its binding-declaration key. */
  private class DeclarationSite(
    val file: AbstractReductionFile<*, *>,
    val node: TypeDeclaration,
    val key: String,
  )

  /** A parameterized use of a generic type, tagged with the file it lives in. */
  private class UseSite(
    val file: AbstractReductionFile<*, *>,
    val node: ParameterizedType,
  )
}
