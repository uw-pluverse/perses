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
import org.eclipse.jdt.core.dom.ArrayAccess
import org.eclipse.jdt.core.dom.Assignment
import org.eclipse.jdt.core.dom.BooleanLiteral
import org.eclipse.jdt.core.dom.CharacterLiteral
import org.eclipse.jdt.core.dom.CompilationUnit
import org.eclipse.jdt.core.dom.Expression
import org.eclipse.jdt.core.dom.FieldAccess
import org.eclipse.jdt.core.dom.IVariableBinding
import org.eclipse.jdt.core.dom.NullLiteral
import org.eclipse.jdt.core.dom.NumberLiteral
import org.eclipse.jdt.core.dom.PostfixExpression
import org.eclipse.jdt.core.dom.PrefixExpression
import org.eclipse.jdt.core.dom.QualifiedName
import org.eclipse.jdt.core.dom.SimpleName
import org.eclipse.jdt.core.dom.StringLiteral
import org.eclipse.jdt.core.dom.TypeLiteral
import org.eclipse.jdt.core.dom.VariableDeclarationFragment
import org.eclipse.jdt.core.dom.VariableDeclarationStatement
import org.perses.astra.SingleTextReplacement
import org.perses.astra.Transformation

/**
 * Inlines a local variable into its reads and drops the declaration -- the Java analogue of CReduce's
 * `copy-propagation` (clang_delta), of which `astra/cxx` already has a port. For `T v = init;` whose
 * reads are `... v ...`, every read is replaced with the initializer and the `T v = init;` statement
 * is removed, in one atomic edit (so the net change is a reduction rather than a size-neutral rewrite
 * the size-driven reducer would discard). A spar-tree pass cannot do this: substituting an
 * expression for a name is a rewrite, not a subtree deletion, and it alone cannot also delete the
 * declaration in the same step.
 *
 * Two variants per inlinable local are emitted: the raw initializer text, and a cast to the declared
 * type, `((T) init)`. The cast keeps the result well typed when the initializer is less specific than
 * the declaration -- crucially `null`, where the raw `null.foo()` would not compile but
 * `((T) null).foo()` does -- while the raw form is the smaller choice when no cast is needed. Property
 * testing keeps whichever compiles and stays interesting.
 *
 * Only "simple" initializers are inlined -- a name, field access, array access, or literal (including
 * `null` and `T.class`) -- matching CReduce's copy value set, so a side-effecting call is never
 * duplicated and precedence never changes. The variable must have exactly one declarator and must not
 * be reassigned (no assignment target, no `++`/`--`); a reassigned variable cannot be soundly inlined,
 * so it is skipped rather than producing noise. Per the porting guidelines collection is otherwise
 * liberal: the raw variant is emitted even where only the cast compiles, and property testing discards
 * the rest.
 */
class InlineLocalVariableTransformation : AbstractJdtTransformation() {
  override fun collectTransformations(
    compilationUnit: CompilationUnit,
  ): ImmutableList<Transformation> {
    val transformations = ImmutableList.builder<Transformation>()
    compilationUnit.accept(
      object : ASTVisitor() {
        override fun visit(node: VariableDeclarationStatement): Boolean {
          collect(node, compilationUnit, transformations)
          return super.visit(node)
        }
      },
    )
    return transformations.build()
  }

  private fun collect(
    node: VariableDeclarationStatement,
    compilationUnit: CompilationUnit,
    transformations: ImmutableList.Builder<Transformation>,
  ) {
    val fragment = node.fragments().singleOrNull() as? VariableDeclarationFragment ?: return
    val initializer = fragment.initializer ?: return
    if (!isInlinableValue(initializer)) {
      return
    }
    val binding = fragment.resolveBinding() ?: return
    val reads = collectReadsOrNullIfReassigned(compilationUnit, fragment, binding.key) ?: return
    if (reads.isEmpty()) {
      return
    }

    val declStart = node.startPosition
    val type = node.type
    val typeStart = type.startPosition
    val initStart = initializer.startPosition
    if (declStart < 0 || typeStart < 0 || initStart < 0) {
      return
    }
    val readRanges = reads.map { it.startPosition to it.length }
    if (readRanges.any { it.first < 0 }) {
      return
    }
    val geometry =
      Geometry(
        declStart,
        node.length,
        typeStart,
        type.length,
        initStart,
        initializer.length,
        readRanges,
      )
    transformations.add(buildVariant(geometry, useCast = false))
    transformations.add(buildVariant(geometry, useCast = true))
  }

  /** Captured source offsets for one inlinable local; the replacement text is read at apply time. */
  private class Geometry(
    val declStart: Int,
    val declLength: Int,
    val typeStart: Int,
    val typeLength: Int,
    val initStart: Int,
    val initLength: Int,
    val readRanges: List<Pair<Int, Int>>,
  )

  /**
   * The reads of the variable [key] declared by [fragment], or `null` if the variable is reassigned
   * anywhere (an assignment target or `++`/`--` operand), in which case it cannot be soundly inlined.
   */
  private fun collectReadsOrNullIfReassigned(
    compilationUnit: CompilationUnit,
    fragment: VariableDeclarationFragment,
    key: String,
  ): List<SimpleName>? {
    val reads = ArrayList<SimpleName>()
    var reassigned = false
    compilationUnit.accept(
      object : ASTVisitor() {
        override fun visit(name: SimpleName): Boolean {
          if (name === fragment.name) {
            return false
          }
          val variable = name.resolveBinding() as? IVariableBinding
          if (variable != null && variable.key == key) {
            if (isWrite(name)) {
              reassigned = true
            } else {
              reads.add(name)
            }
          }
          return true
        }
      },
    )
    return if (reassigned) null else reads
  }

  private fun buildVariant(
    geometry: Geometry,
    useCast: Boolean,
  ): Transformation =
    SourceComputedEdit { source ->
      val declEnd = geometry.declStart + geometry.declLength
      val typeEnd = geometry.typeStart + geometry.typeLength
      val initEnd = geometry.initStart + geometry.initLength
      if (declEnd > source.length || typeEnd > source.length || initEnd > source.length) {
        emptyList()
      } else {
        val initText = source.substring(geometry.initStart, initEnd)
        val replacementText =
          if (useCast) {
            "((${source.substring(
              geometry.typeStart,
              typeEnd,
            )}) $initText)"
          } else {
            initText
          }
        val replacements = ArrayList<SingleTextReplacement>(geometry.readRanges.size + 1)
        replacements.add(
          SingleTextReplacement(offset = geometry.declStart, length = geometry.declLength),
        )
        for ((start, length) in geometry.readRanges) {
          replacements.add(
            SingleTextReplacement(offset = start, length = length, replacement = replacementText),
          )
        }
        JdtEdits.toDisjoint(replacements)
      }
    }

  /** True when [name] is the target of an assignment or a `++`/`--`, i.e. a write rather than a read. */
  private fun isWrite(name: SimpleName): Boolean {
    val parent = name.parent
    return when {
      parent is Assignment && parent.leftHandSide === name -> true
      parent is PostfixExpression -> true
      parent is PrefixExpression &&
        (
          parent.operator == PrefixExpression.Operator.INCREMENT ||
            parent.operator == PrefixExpression.Operator.DECREMENT
        ) -> true
      else -> false
    }
  }

  /** A value CReduce treats as a propagatable copy: a name, field/array access, or literal. */
  private fun isInlinableValue(expression: Expression): Boolean =
    when (expression) {
      is SimpleName, is QualifiedName, is FieldAccess, is ArrayAccess,
      is NumberLiteral, is StringLiteral, is CharacterLiteral, is BooleanLiteral,
      is NullLiteral, is TypeLiteral,
      -> true
      else -> false
    }
}
