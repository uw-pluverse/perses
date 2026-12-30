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
package org.perses.alter.cxx

import com.google.common.collect.ImmutableList
import org.eclipse.cdt.core.dom.ast.IASTArrayDeclarator
import org.eclipse.cdt.core.dom.ast.IASTArraySubscriptExpression
import org.eclipse.cdt.core.dom.ast.IASTBinaryExpression
import org.eclipse.cdt.core.dom.ast.IASTCompositeTypeSpecifier
import org.eclipse.cdt.core.dom.ast.IASTDeclSpecifier
import org.eclipse.cdt.core.dom.ast.IASTEnumerationSpecifier
import org.eclipse.cdt.core.dom.ast.IASTEqualsInitializer
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTFieldDeclarator
import org.eclipse.cdt.core.dom.ast.IASTFieldReference
import org.eclipse.cdt.core.dom.ast.IASTFunctionDeclarator
import org.eclipse.cdt.core.dom.ast.IASTIdExpression
import org.eclipse.cdt.core.dom.ast.IASTInitializerList
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.eclipse.cdt.core.dom.ast.IVariable
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * Replaces the reads of a variable initialized with an initializer list, `T v = {...};`, with the
 * compound literal `(T){...}`, so that [RemoveUnusedVarTransformation] can then delete `v`. For
 * example `V a = {d}; return a;` becomes `V a = {d}; return (V){d};`.
 *
 * This is the case [CopyPropagationTransformation] leaves out: CReduce's copy propagation only
 * propagates scalar copies, and an initializer list is not an expression on its own. One variant per
 * variable, rewriting every read after its declaration; writes (assignments, `++`, `--`, also
 * through a member or element) keep the variable. CReduce has no counterpart.
 *
 * Only plain declarators are handled, since the declaration specifier alone then spells the type.
 * A declaration that also defines a struct, union or enum body is skipped, because repeating the
 * body in the literal would define the type a second time.
 */
class CompoundLiteralPropagationTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  private class Initialization(
    val typeText: String,
    val initializerText: String,
    val declarationEnd: Int,
  )

  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val initializations = LinkedHashMap<IVariable, Initialization>()
    translationUnit.forEachSimpleDeclaration { declaration ->
      val specifier = declaration.declSpecifier
      if (specifier is IASTCompositeTypeSpecifier || specifier is IASTEnumerationSpecifier) {
        return@forEachSimpleDeclaration
      }
      val location = declaration.fileLocation ?: return@forEachSimpleDeclaration
      for (declarator in declaration.declarators) {
        if (declarator is IASTArrayDeclarator ||
          declarator is IASTFunctionDeclarator ||
          declarator is IASTFieldDeclarator ||
          declarator.pointerOperators.isNotEmpty() ||
          declarator.nestedDeclarator != null
        ) {
          continue
        }
        val list =
          (declarator.initializer as? IASTEqualsInitializer)?.initializerClause
            as? IASTInitializerList ?: continue
        val variable = declarator.name.resolveBinding() as? IVariable ?: continue
        initializations.putIfAbsent(
          variable,
          Initialization(
            typeText = typeText(specifier),
            initializerText = list.rawSignature,
            declarationEnd = location.nodeOffset + location.nodeLength,
          ),
        )
      }
    }

    val readsByVariable = LinkedHashMap<IVariable, MutableList<SingleTextReplacement>>()
    translationUnit.forEachExpression { expression ->
      if (expression !is IASTIdExpression || isWritten(expression)) {
        return@forEachExpression
      }
      val variable = expression.name.resolveBinding() as? IVariable ?: return@forEachExpression
      val initialization = initializations[variable] ?: return@forEachExpression
      val location = expression.fileLocation ?: return@forEachExpression
      if (location.nodeOffset < initialization.declarationEnd) {
        return@forEachExpression
      }
      val literal = "(${initialization.typeText})${initialization.initializerText}"
      replaceNode(expression, literal)?.let {
        readsByVariable.getOrPut(variable) { ArrayList() }.add(it)
      }
    }

    val transformations = ImmutableList.builder<Transformation>()
    for (reads in readsByVariable.values) {
      multiReplacementOrNull(reads)?.let { transformations.add(it) }
    }
    return transformations.build()
  }

  /** The specifier's text without storage classes, which a compound literal cannot carry. */
  private fun typeText(specifier: IASTDeclSpecifier): String =
    specifier.rawSignature
      .replace(STORAGE_CLASS, "")
      .trim()
      .replace(WHITESPACE, " ")

  /** True when [expression] is written, directly or through a member or element, as in `v.x++`. */
  private fun isWritten(expression: IASTIdExpression): Boolean {
    var target: IASTExpression = expression
    while (true) {
      val parent = target.parent
      target =
        when {
          parent is IASTFieldReference && parent.fieldOwner === target -> parent
          parent is IASTArraySubscriptExpression && parent.arrayExpression === target -> parent
          else -> break
        }
    }
    return when (val parent = target.parent) {
      is IASTBinaryExpression -> parent.operand1 === target && parent.operator in ASSIGNMENTS
      is IASTUnaryExpression -> parent.operator in INCREMENTS
      else -> false
    }
  }

  companion object {
    private val STORAGE_CLASS =
      Regex("""\b(static|extern|register|auto|_Thread_local|__thread)\b""")

    private val WHITESPACE = Regex("""\s+""")

    private val ASSIGNMENTS =
      setOf(
        IASTBinaryExpression.op_assign,
        IASTBinaryExpression.op_multiplyAssign,
        IASTBinaryExpression.op_divideAssign,
        IASTBinaryExpression.op_moduloAssign,
        IASTBinaryExpression.op_plusAssign,
        IASTBinaryExpression.op_minusAssign,
        IASTBinaryExpression.op_shiftLeftAssign,
        IASTBinaryExpression.op_shiftRightAssign,
        IASTBinaryExpression.op_binaryAndAssign,
        IASTBinaryExpression.op_binaryXorAssign,
        IASTBinaryExpression.op_binaryOrAssign,
      )

    private val INCREMENTS =
      setOf(
        IASTUnaryExpression.op_prefixIncr,
        IASTUnaryExpression.op_prefixDecr,
        IASTUnaryExpression.op_postFixIncr,
        IASTUnaryExpression.op_postFixDecr,
      )
  }
}
