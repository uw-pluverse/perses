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
import org.eclipse.jdt.core.dom.ParameterizedType
import org.eclipse.jdt.core.dom.TypeDeclaration
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * Removes a generic type parameter from a class/interface declaration *together with the matching
 * type argument at every parameterized use of that type in the same file*. This is the generics
 * analogue of [RemoveMethodParameterTransformation], and -- like removing an override family -- it is
 * exactly the coordinated edit that Perses's spar-tree pass cannot make: deleting the declaration's
 * `<T>` alone leaves `Foo<int[]>` uses over-applied, and deleting a use's `<int[]>` alone leaves the
 * declaration unchanged; only the joint edit yields a coherent variant. So this is not subsumed by the
 * main reducers.
 *
 * Uses are matched to the declaration by resolved binding key
 * ([org.eclipse.jdt.core.dom.ITypeBinding.getTypeDeclaration]), so detection is semantic and survives
 * shadowing/qualification. A parameter at index `i` is paired with the type argument at index `i` of
 * each [ParameterizedType] use. When the declaration has a single parameter the whole `<...>` clause
 * is removed (on both the declaration and each single-argument use); otherwise the element and one
 * adjacent comma are removed. A use nested inside another matched use (`Box<Box<int[]>>`) is skipped
 * because the outer edit already deletes it, which also keeps the per-variant edits disjoint.
 *
 * Per the porting guidelines, collection is liberal: references to the type *variable* elsewhere in
 * the body (e.g. a `T field;`) are intentionally left untouched, so a produced variant may not
 * compile; property testing during reduction filters those out. Type parameters on generic *methods*
 * are out of scope for this pass.
 */
class RemoveTypeParameterTransformation : AbstractJdtTransformation() {
  override fun collectTransformations(
    compilationUnit: CompilationUnit,
  ): ImmutableList<Transformation> {
    // Index every parameterized use by the key of the generic type it instantiates, so each
    // declaration can find its uses in one pass.
    val usesByTypeKey = HashMap<String, MutableList<ParameterizedType>>()
    val declarations = ArrayList<TypeDeclaration>()
    compilationUnit.accept(
      object : ASTVisitor() {
        override fun visit(node: TypeDeclaration): Boolean {
          if (node.typeParameters().isNotEmpty() && node.resolveBinding() != null) {
            declarations.add(node)
          }
          return super.visit(node)
        }

        override fun visit(node: ParameterizedType): Boolean {
          val key = node.resolveBinding()?.typeDeclaration?.key
          if (key != null) {
            usesByTypeKey.getOrPut(key) { ArrayList() }.add(node)
          }
          return super.visit(node)
        }
      },
    )

    val transformations = ImmutableList.builder<Transformation>()
    for (declaration in declarations) {
      val typeParameters = declaration.typeParameters()
      val declarationKey = declaration.resolveBinding()!!.typeDeclaration.key
      // Keep only the outermost uses; an inner use is removed wholesale by its enclosing use's edit.
      val uses =
        (usesByTypeKey[declarationKey] ?: emptyList())
          .filterNot { JdtEdits.isParameterizedTypeNestedUnder(it, declarationKey) }
      for (parameterIndex in typeParameters.indices) {
        transformations.add(buildVariant(typeParameters, parameterIndex, uses))
      }
    }
    return transformations.build()
  }

  /**
   * Builds the variant dropping type parameter [index] from [typeParameters] (the declaration) and the
   * same-position type argument from each use in [uses]. The exact ranges -- which for the
   * single-parameter case span the `<`/`>` brackets that have no AST node -- are finished against the
   * source at apply time via [SourceComputedEdit].
   */
  private fun buildVariant(
    typeParameters: List<*>,
    index: Int,
    uses: List<ParameterizedType>,
  ): Transformation =
    SourceComputedEdit { source ->
      val replacements = ArrayList<SingleTextReplacement>()
      JdtEdits
        .angleClauseElementDeletion(
          source,
          typeParameters,
          index,
        )?.let { replacements.add(it) }
      for (use in uses) {
        val arguments = use.typeArguments()
        // A raw or diamond use has no argument in this position; leave it alone.
        if (index < arguments.size) {
          JdtEdits.angleArgumentDeletion(use, arguments, index)?.let { replacements.add(it) }
        }
      }
      replacements
    }
}
