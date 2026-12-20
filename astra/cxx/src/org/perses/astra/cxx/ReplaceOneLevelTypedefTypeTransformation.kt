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
import org.eclipse.cdt.core.dom.ast.ICompositeType
import org.eclipse.cdt.core.dom.ast.ITypedef
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * A translation of CReduce's `ReplaceOneLevelTypedefType` (clang_delta `replace-one-level-typedef-type`).
 *
 * For every typedef that is **used exactly once** as a type, this pass replaces that single use with
 * the typedef's underlying type and deletes the typedef declaration. For example, given
 * `typedef int T; T x;` it emits `int x;` (the `typedef int T;` line removed). One variant per such
 * typedef.
 *
 * Two intentional divergences from clang_delta, both harmless under the //astra prime directive
 * (variants are filtered downstream by property testing, so they need not be valid and need not match
 * clang_delta's text):
 * - **Recursive vs. one-level rendering.** clang_delta replaces with the *immediate* underlying type
 *   (`typedef int T; typedef T U; U x;` -> `T x;`), whereas CDT's [ASTTypeUtil.getType] resolves the
 *   whole typedef chain (`int x;`). The set of opportunities (typedefs used once) is identical, so the
 *   differential check compares only the variant count (exact=False).
 * - **Finer deletion.** clang_delta removes the entire typedef declaration text even for one name of a
 *   multi-name typedef (`typedef int A, B;`); this port removes only the matching declarator, which is
 *   strictly safer and never drops an opportunity.
 *
 * Grouping is keyed on the resolved [ITypedef] binding, which CDT resolves reliably within a single
 * translation unit. A use count of one is matched exactly; CDT counting a multi-declarator use site
 * (`T a, b;`) as a single reference where Clang sees two only makes this port collect an *extra*
 * candidate, never miss one.
 */
class ReplaceOneLevelTypedefTypeTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  private data class TypedefSite(
    val declaration: IASTSimpleDeclaration,
    val declaratorIndex: Int,
  )

  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    // Every declaration site of each typedef, in discovery order (a typedef may be redeclared, and a
    // single declaration may declare several typedef names).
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
      val replacementText = underlyingTypeString(typedef)
      val uses =
        translationUnit.getReferences(typedef).mapNotNull { replaceNode(it, replacementText) } +
          translationUnit.replaceNameInAttributeArguments(typedef.name, replacementText)
      if (uses.size != 1) {
        continue
      }
      val replacements = ArrayList<SingleTextReplacement>(uses)
      for (site in declarationSites) {
        removeDeclaratorAt(site.declaration, site.declaratorIndex)?.let { replacements.add(it) }
      }
      multiReplacementOrNull(toDisjointReplacements(replacements))?.let { transformations.add(it) }
    }
    return transformations.build()
  }

  /** The (one-level intent; see class KDoc) underlying type of [typedef] as a C type string. */
  private fun underlyingTypeString(typedef: ITypedef): String {
    val underlying = typedef.type
    return if (underlying is ICompositeType) {
      compositeTypeName(underlying)
    } else {
      ASTTypeUtil.getType(underlying)
    }
  }
}
