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
import org.eclipse.cdt.core.dom.ast.ASTTypeUtil
import org.eclipse.cdt.core.dom.ast.IASTArraySubscriptExpression
import org.eclipse.cdt.core.dom.ast.IASTBinaryExpression
import org.eclipse.cdt.core.dom.ast.IASTCastExpression
import org.eclipse.cdt.core.dom.ast.IASTCompoundStatement
import org.eclipse.cdt.core.dom.ast.IASTConditionalExpression
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTFieldReference
import org.eclipse.cdt.core.dom.ast.IASTFunctionCallExpression
import org.eclipse.cdt.core.dom.ast.IASTFunctionDefinition
import org.eclipse.cdt.core.dom.ast.IASTIdExpression
import org.eclipse.cdt.core.dom.ast.IASTLiteralExpression
import org.eclipse.cdt.core.dom.ast.IASTNode
import org.eclipse.cdt.core.dom.ast.IASTReturnStatement
import org.eclipse.cdt.core.dom.ast.IASTStandardFunctionDeclarator
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTTypeIdExpression
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.eclipse.cdt.core.dom.ast.IBasicType
import org.eclipse.cdt.core.dom.ast.ICompositeType
import org.eclipse.cdt.core.dom.ast.IEnumerator
import org.eclipse.cdt.core.dom.ast.IFunction
import org.eclipse.cdt.core.dom.ast.IFunctionType
import org.eclipse.cdt.core.dom.ast.IProblemType
import org.eclipse.cdt.core.dom.ast.IType
import org.eclipse.cdt.core.dom.ast.gnu.c.ICASTKnRFunctionDeclarator
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * A translation of CReduce's `SimpleInliner` (clang_delta `simple-inliner`).
 *
 * It inlines a call `callee(args)` at its call site: a copy of the callee's body is inserted before
 * the enclosing statement (with each parameter declared as a local initialized to the matching
 * argument and each `return e;` rewritten to `tmp = e;`), and the call is replaced with the temporary
 * `tmp` holding the result (for a `void` callee no temporary is created and the call is dropped). For
 * example, with `int sq(int a) { return a * a; }`, `sink = sq(x);` becomes
 * `int tmp; { int a = (x); tmp = a * a; } sink = tmp;`.
 *
 * One variant per call to a qualifying callee. A callee qualifies when it has a (non-variadic)
 * definition (old-style ones such as `f(x) long x; { ... }` included, where a parameter without a type
 * is `int`), the call is not recursive (callee != caller), and every argument is a "simple" argument
 * expression (a literal, identifier, member access, parenthesized/cast/array-subscript thereof) —
 * mirroring CReduce's `isValidArgExpr` — or a constant such as `~100` or `sizeof(int) * 2`.
 *
 * As CReduce notes, this is source-level inlining and may be unsound; per the //alter prime directive
 * variants are filtered downstream and need not be valid. Intentional divergences (only the variant
 * count is checked, exact=False):
 * - **No size threshold.** CReduce only inlines functions under a statement-count cap (25 for a
 *   single call site, 10 otherwise); this port drops that heuristic cap, so it may inline larger
 *   functions and emit additional variants — never fewer.
 * - **No name-clash handling and no callee removal.** CReduce renames a parameter that clashes with
 *   its argument and deletes the callee body when it had a single call; this port does neither (the
 *   resulting variant may be invalid or larger, which is acceptable).
 * - The temporary's name (`__inl_tmp_<n>`) and type rendering come from CDT and differ from
 *   clang_delta's.
 */
class SimpleInlinerTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    // Each function's (first) definition, keyed by binding; variadic callees are excluded (CReduce
    // never inlines them).
    val definitions = LinkedHashMap<IFunction, IASTFunctionDefinition>()
    translationUnit.forEachDeclaration { declaration ->
      if (declaration is IASTFunctionDefinition) {
        val declarator = declaration.declarator
        if (declarator is ICASTKnRFunctionDeclarator ||
          (declarator is IASTStandardFunctionDeclarator && !declarator.takesVarArgs())
        ) {
          (declarator.name.resolveBinding() as? IFunction)?.let {
            definitions.putIfAbsent(it, declaration)
          }
        }
      }
    }

    val transformations = ImmutableList.builder<Transformation>()
    var sequence = 1
    translationUnit.forEachExpression { expression ->
      if (expression is IASTFunctionCallExpression) {
        val callee =
          (expression.functionNameExpression as? IASTIdExpression)
            ?.name
            ?.resolveBinding() as? IFunction
        val definition = callee?.let { definitions[it] }
        if (callee != null &&
          definition != null &&
          !isRecursiveCall(expression, callee) &&
          hasSimpleArguments(expression)
        ) {
          buildInlineVariant(expression, callee, definition, sequence)?.let {
            transformations.add(it)
            sequence++
          }
        }
      }
    }
    return transformations.build()
  }

  private fun buildInlineVariant(
    call: IASTFunctionCallExpression,
    callee: IFunction,
    definition: IASTFunctionDefinition,
    sequence: Int,
  ): Transformation? {
    val body = definition.body as? IASTCompoundStatement ?: return null
    val bodyLocation = body.fileLocation ?: return null
    val (statement, needsBraces) = enclosingStatementForInsertion(call) ?: return null

    val parameters = parameterDeclarationTexts(definition)
    val arguments = call.arguments
    val tmpName = "__inl_tmp_$sequence"
    val returnType = (callee.type as? IFunctionType)?.returnType
    val isVoid =
      returnType != null &&
        unwrapType(returnType).let {
          it is IBasicType && it.kind == IBasicType.Kind.eVoid
        }

    // Build the modified callee body: declare parameters at the top and rewrite `return`.
    val bodyText = body.rawSignature
    val splices = ArrayList<SingleTextReplacement>()
    val parameterDeclarations = buildParameterDeclarations(parameters, arguments)
    if (parameterDeclarations.isNotEmpty() && bodyText.startsWith("{")) {
      splices.add(
        SingleTextReplacement(offset = 1, length = 0, replacement = " $parameterDeclarations"),
      )
    }
    body.forEachStatement { inner ->
      if (inner is IASTReturnStatement) {
        val location = inner.fileLocation
        if (location != null) {
          val offset = location.nodeOffset - bodyLocation.nodeOffset
          if (offset >= 0 && bodyText.regionMatches(offset, "return", 0, RETURN_KEYWORD_LENGTH)) {
            val replacement = if (!isVoid && inner.returnValue != null) "$tmpName =" else ""
            splices.add(SingleTextReplacement(offset, RETURN_KEYWORD_LENGTH, replacement))
          }
        }
      }
    }
    val inlinedBody = applyTextSplices(bodyText, splices)

    val prefix = if (isVoid) "" else "${returnTypeString(returnType)} $tmpName; "
    val callReplacement = if (isVoid) "" else tmpName

    // The block is inserted at the enclosing statement's start; keep the insertion before the call
    // replacement in the list so that, when the call *is* the whole statement (a void call), the
    // zero-width insertion and the call replacement stay in a valid (non-overlapping) order.
    val replacements = ArrayList<SingleTextReplacement>()
    if (needsBraces) {
      insertBeforeNode(statement, "{ $prefix$inlinedBody ")?.let { replacements.add(it) }
      (replaceNode(call, callReplacement) ?: return null).let { replacements.add(it) }
      insertAfterNode(statement, " }")?.let { replacements.add(it) }
    } else {
      insertBeforeNode(statement, "$prefix$inlinedBody ")?.let { replacements.add(it) }
      (replaceNode(call, callReplacement) ?: return null).let { replacements.add(it) }
    }
    return multiReplacementOrNull(replacements)
  }

  private fun parameterDeclarationTexts(definition: IASTFunctionDefinition): List<String> =
    when (val declarator = definition.declarator) {
      is IASTStandardFunctionDeclarator ->
        declarator.parameters
          .filterNot { isVoidParameterPlaceholder(it) }
          .map { parameterDeclarationText(it) }
      is ICASTKnRFunctionDeclarator ->
        declarator.parameterNames.map { knrParameterDeclarationText(declarator, it) }
      else -> emptyList()
    }

  /** Declares each parameter as a local initialized to its argument, e.g. `int p = (arg);`. */
  private fun buildParameterDeclarations(
    parameters: List<String>,
    arguments: Array<out IASTNode>,
  ): String =
    parameters
      .mapIndexed { index, parameter ->
        val argument = arguments.getOrNull(index)
        if (argument == null) "$parameter;" else "$parameter = (${argument.rawSignature});"
      }.joinToString(" ")

  /** True when [call]'s callee is the same function as the one that lexically contains the call. */
  private fun isRecursiveCall(
    call: IASTFunctionCallExpression,
    callee: IFunction,
  ): Boolean {
    val caller = enclosingFunctionName(call) ?: return false
    return caller == callee.name
  }

  private fun enclosingFunctionName(node: IASTNode): String? {
    var current: IASTNode? = node.parent
    while (current != null) {
      if (current is IASTFunctionDefinition) {
        return current.declarator.name.toString()
      }
      current = current.parent
    }
    return null
  }

  /** Mirrors CReduce's `hasValidArgExprs`: every argument must be a simple argument expression. */
  private fun hasSimpleArguments(call: IASTFunctionCallExpression): Boolean =
    call.arguments.all { (it as? IASTExpression)?.let(::isSimpleArgument) ?: false }

  /**
   * Mirrors CReduce's `isValidArgExpr`: literal / identifier / member / cast / paren / subscript.
   * Constants are allowed too. Otherwise folding the simple `(short)0xBCD1` into `-17199` would keep
   * the call from being inlined.
   */
  private fun isSimpleArgument(expression: IASTExpression): Boolean =
    when (expression) {
      is IASTLiteralExpression -> true
      is IASTIdExpression -> true
      is IASTFieldReference -> true
      is IASTCastExpression -> isSimpleArgument(expression.operand)
      is IASTUnaryExpression ->
        if (expression.operator == IASTUnaryExpression.op_bracketedPrimary) {
          isSimpleArgument(expression.operand)
        } else {
          isConstant(expression)
        }
      is IASTArraySubscriptExpression ->
        (expression.argument as? IASTExpression)?.let(::isSimpleArgument) ?: false
      else -> isConstant(expression)
    }

  /** Whether [expression] has only literals, enum members and `sizeof` as operands. */
  private fun isConstant(expression: IASTExpression?): Boolean =
    when (expression) {
      is IASTLiteralExpression, is IASTTypeIdExpression -> true
      is IASTIdExpression -> expression.name.resolveBinding() is IEnumerator
      is IASTCastExpression -> isConstant(expression.operand)
      is IASTUnaryExpression ->
        expression.operator == IASTUnaryExpression.op_sizeof || isConstant(expression.operand)
      is IASTBinaryExpression -> isConstant(expression.operand1) && isConstant(expression.operand2)
      is IASTConditionalExpression ->
        isConstant(expression.logicalConditionExpression) &&
          isConstant(expression.positiveResultExpression) &&
          isConstant(expression.negativeResultExpression)
      else -> false
    }

  /** The return type as a C type string, defaulting to `int` when it cannot be resolved. */
  private fun returnTypeString(returnType: IType?): String =
    when {
      returnType == null || returnType is IProblemType -> "int"
      returnType is ICompositeType -> compositeTypeName(returnType)
      else -> ASTTypeUtil.getType(returnType)
    }

  private companion object {
    private const val RETURN_KEYWORD_LENGTH = 6
  }
}
