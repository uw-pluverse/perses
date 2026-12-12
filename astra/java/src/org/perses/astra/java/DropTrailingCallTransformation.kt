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
import org.eclipse.jdt.core.dom.ASTVisitor
import org.eclipse.jdt.core.dom.CompilationUnit
import org.eclipse.jdt.core.dom.MethodInvocation
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * Drops the trailing call from a method chain: `receiver.m(args)` becomes `receiver`. The mirror of
 * [DropReceiverQualifierTransformation] (which keeps the call and drops the receiver), this keeps the
 * receiver and drops the call -- shortening fluent chains such as
 * `xs.stream().map(f).collect(c)` to `xs.stream().map(f)`, which then tends to free whatever the
 * dropped call needed (an import, a helper) for the ordinary passes.
 *
 * A spar-tree pass cannot do this: the call and its receiver are one method-invocation node, so
 * deleting the node removes the receiver too; keeping the receiver while removing `.m(args)` is a
 * targeted text edit. Per the porting guidelines, collection is liberal: the edit is emitted even when
 * the receiver's type is not what the surrounding context expects (an uncompilable variant), and
 * property testing filters those.
 */
class DropTrailingCallTransformation : AbstractJdtTransformation() {
  override fun collectTransformations(
    compilationUnit: CompilationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    compilationUnit.accept(
      object : ASTVisitor() {
        override fun visit(node: MethodInvocation): Boolean {
          val receiver = node.expression
          if (receiver != null && receiver.startPosition >= 0 && node.startPosition >= 0) {
            // Delete from the end of the receiver to the end of the call, i.e. `.m(args)`.
            val receiverEnd = receiver.startPosition + receiver.length
            val nodeEnd = node.startPosition + node.length
            if (nodeEnd > receiverEnd) {
              transformations.add(
                SingleTextReplacement(
                  offset = receiverEnd,
                  length =
                    nodeEnd - receiverEnd,
                ),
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
