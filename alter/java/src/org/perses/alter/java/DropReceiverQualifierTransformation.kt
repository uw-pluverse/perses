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
import org.eclipse.jdt.core.dom.MethodInvocation
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * Drops the receiver from a qualified method call: `receiver.m(args)` becomes `m(args)`. When the
 * method is reachable unqualified (an enclosing or inherited method), the receiver expression is dead
 * weight -- and removing it often makes whatever produced the receiver (a field, a local) itself
 * unused and therefore deletable by the ordinary passes.
 *
 * The receiver is not a deletable node in the parse tree (the grammar ties `receiver .` to the call),
 * so a spar-tree pass cannot strip it; this is a targeted text edit that removes the receiver
 * expression together with its `.`. Per the porting guidelines, collection is liberal: the edit is
 * emitted even when the method is not actually accessible unqualified (yielding an uncompilable
 * variant), and property testing discards those.
 */
class DropReceiverQualifierTransformation : AbstractJdtTransformation() {
  override fun collectTransformations(
    compilationUnit: CompilationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    compilationUnit.accept(
      object : ASTVisitor() {
        override fun visit(node: MethodInvocation): Boolean {
          val receiver = node.expression
          if (receiver != null && receiver.startPosition >= 0 && node.name.startPosition >= 0) {
            // Delete from the start of the receiver up to the method name, i.e. `receiver .`.
            val length = node.name.startPosition - receiver.startPosition
            if (length > 0) {
              transformations.add(
                SingleTextReplacement(offset = receiver.startPosition, length = length),
              )
            }
          }
          return super.visit(node)
        }
      },
    )
    return transformations.build()
  }
}
