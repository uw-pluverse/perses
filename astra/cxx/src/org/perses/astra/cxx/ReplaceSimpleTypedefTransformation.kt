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
package org.perses.astra.cxx

import com.google.common.collect.ImmutableList
import org.eclipse.cdt.core.dom.ast.ASTTypeUtil
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IArrayType
import org.eclipse.cdt.core.dom.ast.IBasicType
import org.eclipse.cdt.core.dom.ast.ICompositeType
import org.eclipse.cdt.core.dom.ast.IEnumeration
import org.eclipse.cdt.core.dom.ast.IFunctionType
import org.eclipse.cdt.core.dom.ast.IPointerType
import org.eclipse.cdt.core.dom.ast.IProblemType
import org.eclipse.cdt.core.dom.ast.IType
import org.eclipse.cdt.core.dom.ast.ITypedef
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * A translation of CReduce's `ReplaceSimpleTypedef` (clang_delta `replace-simple-typedef`).
 *
 * For every typedef whose underlying type is "simple" — a scalar, an enum, a union, a (non
 * self-named) struct/class, or a pointer (any level) to a scalar — this pass replaces *all* uses of
 * the typedef name with that underlying type and deletes the typedef declaration. For example
 * `typedef int T; T a; T b;` -> `int a; int b;`. One variant per qualifying typedef; a typedef with
 * no uses still yields a variant that just removes its declaration (matching clang_delta, whose
 * declaration removal alone counts as a rewrite).
 *
 * Excluded underlying types (no variant), mirroring clang_delta: function types, array types,
 * `void`, pointers to a non-scalar (e.g. `struct S *`), and the self-named case
 * `typedef struct S { ... } S;`.
 *
 * Intentional divergences from clang_delta, harmless under the //astra prime directive (variants are
 * filtered downstream, so they need not be valid or match clang_delta's text):
 * - **Recursive vs. one-level rendering.** CDT's [ASTTypeUtil.getType] resolves the whole typedef
 *   chain where clang_delta renders only the immediate underlying type. The set of qualifying
 *   typedefs is identical, so the differential check compares only the variant count (exact=False).
 * - **Finer deletion.** clang_delta removes the entire typedef declaration text even for one name of
 *   a multi-name typedef; this port removes only the matching declarator.
 * - **No C++ class-template exclusion / no `S::Int` elaborated-qualifier cleanup.** The port is
 *   C-focused; for a C++ template-class underlying it would merely over-collect (an extra variant),
 *   never miss one.
 *
 * Per the prime directive, any analysis failure (unresolved underlying type) defaults to *collecting*
 * the typedef, so an opportunity is never dropped because a type could not be resolved.
 */
class ReplaceSimpleTypedefTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  private data class TypedefSite(
    val declaration: IASTSimpleDeclaration,
    val declaratorIndex: Int,
  )

  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val sites = LinkedHashMap<ITypedef, MutableList<TypedefSite>>()
    translationUnit.forEachSimpleDeclaration { declaration ->
      declaration.declarators.forEachIndexed { index, declarator ->
        val binding = declarator.name.resolveBinding()
        if (binding is ITypedef) {
          sites.getOrPut(binding) { ArrayList() }.add(TypedefSite(declaration, index))
        }
      }
    }

    val transformations = ImmutableList.builder<Transformation>()
    for ((typedef, declarationSites) in sites) {
      if (!hasSimpleUnderlyingType(typedef)) {
        continue
      }
      val replacements = ArrayList<SingleTextReplacement>()
      val replacementText = underlyingTypeString(typedef)
      for (use in translationUnit.getReferences(typedef)) {
        replaceNode(use, replacementText)?.let { replacements.add(it) }
      }
      replacements.addAll(
        translationUnit.replaceNameInAttributeArguments(typedef.name, replacementText),
      )
      for (site in declarationSites) {
        removeDeclaratorAt(site.declaration, site.declaratorIndex)?.let { replacements.add(it) }
      }
      multiReplacementOrNull(toDisjointReplacements(replacements))?.let { transformations.add(it) }
    }
    return transformations.build()
  }

  /** The underlying type of [typedef] as a C type string (see class KDoc on recursive rendering). */
  private fun underlyingTypeString(typedef: ITypedef): String {
    val underlying = typedef.type
    return if (underlying is ICompositeType) {
      compositeTypeName(underlying)
    } else {
      ASTTypeUtil.getType(underlying)
    }
  }

  /**
   * True when [typedef]'s underlying type is one clang_delta replaces: scalar, enum, union, a
   * non-self-named struct/class, or a (multi-level) pointer to a scalar. Any unresolved type defaults
   * to true so an opportunity is never dropped on analysis failure (prime directive).
   */
  private fun hasSimpleUnderlyingType(typedef: ITypedef): Boolean {
    val underlying = unwrapType(typedef.type)
    if (underlying == null || underlying is IProblemType) {
      return true
    }
    return when (underlying) {
      is IEnumeration -> true
      is ICompositeType ->
        underlying.key == ICompositeType.k_union || underlying.name != typedef.name
      is IBasicType -> underlying.kind != IBasicType.Kind.eVoid
      is IPointerType -> isScalar(basePointerElementType(underlying))
      is IArrayType, is IFunctionType -> false
      // Unknown shape: collect rather than risk missing an opportunity.
      else -> true
    }
  }

  /** Peels every pointer level, returning the innermost (non-pointer) element type. */
  private fun basePointerElementType(pointer: IPointerType): IType? {
    var current: IType? = pointer
    while (current is IPointerType) {
      current = unwrapType(current.type)
    }
    return current
  }

  /** Scalar means arithmetic/enum here (pointers are peeled away first); unresolved counts as scalar. */
  private fun isScalar(type: IType?): Boolean =
    when (type) {
      null, is IProblemType -> true
      is IBasicType -> type.kind != IBasicType.Kind.eVoid
      is IEnumeration -> true
      else -> false
    }
}
