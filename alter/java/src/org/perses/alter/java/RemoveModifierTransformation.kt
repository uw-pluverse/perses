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
import org.eclipse.jdt.core.dom.Modifier
import org.perses.alter.Transformation

/**
 * A small, deliberately simple Java transformation used to prove the //alter/java wiring end-to-end:
 * for every modifier keyword (`public`, `private`, `static`, `final`, ...) it emits one variant that
 * deletes that keyword. It is purely syntactic — it needs no binding resolution — which makes it a
 * reliable first port; binding-dependent transformations (the reason JDT was chosen) build on the
 * same [AbstractJdtTransformation] base, which already requests bindings.
 *
 * Following the porting guidelines, collection is liberal: every modifier yields a variant, and
 * because produced variants are filtered by property testing during reduction, validity is not
 * required here.
 */
class RemoveModifierTransformation : AbstractJdtTransformation() {
  override fun collectTransformations(
    compilationUnit: CompilationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    compilationUnit.accept(
      object : ASTVisitor() {
        override fun visit(node: Modifier): Boolean {
          // A zero-length (recovered) modifier has nothing to delete; deleteNode handles the offset.
          if (node.length > 0) {
            JdtEdits.deleteNode(node)?.let { transformations.add(it) }
          }
          return super.visit(node)
        }
      },
    )
    return transformations.build()
  }
}
