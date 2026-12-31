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
import org.eclipse.cdt.core.dom.ast.ASTVisitor
import org.eclipse.cdt.core.dom.ast.ExpansionOverlapsBoundaryException
import org.eclipse.cdt.core.dom.ast.IASTBinaryExpression
import org.eclipse.cdt.core.dom.ast.IASTCastExpression
import org.eclipse.cdt.core.dom.ast.IASTCompositeTypeSpecifier
import org.eclipse.cdt.core.dom.ast.IASTCompoundStatement
import org.eclipse.cdt.core.dom.ast.IASTConditionalExpression
import org.eclipse.cdt.core.dom.ast.IASTDeclSpecifier
import org.eclipse.cdt.core.dom.ast.IASTDeclaration
import org.eclipse.cdt.core.dom.ast.IASTDeclarationStatement
import org.eclipse.cdt.core.dom.ast.IASTDeclarator
import org.eclipse.cdt.core.dom.ast.IASTDoStatement
import org.eclipse.cdt.core.dom.ast.IASTEnumerationSpecifier
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTExpressionList
import org.eclipse.cdt.core.dom.ast.IASTExpressionStatement
import org.eclipse.cdt.core.dom.ast.IASTFileLocation
import org.eclipse.cdt.core.dom.ast.IASTForStatement
import org.eclipse.cdt.core.dom.ast.IASTFunctionCallExpression
import org.eclipse.cdt.core.dom.ast.IASTFunctionDeclarator
import org.eclipse.cdt.core.dom.ast.IASTFunctionDefinition
import org.eclipse.cdt.core.dom.ast.IASTIdExpression
import org.eclipse.cdt.core.dom.ast.IASTIfStatement
import org.eclipse.cdt.core.dom.ast.IASTLiteralExpression
import org.eclipse.cdt.core.dom.ast.IASTName
import org.eclipse.cdt.core.dom.ast.IASTNode
import org.eclipse.cdt.core.dom.ast.IASTParameterDeclaration
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclSpecifier
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTStandardFunctionDeclarator
import org.eclipse.cdt.core.dom.ast.IASTStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.eclipse.cdt.core.dom.ast.IASTWhileStatement
import org.eclipse.cdt.core.dom.ast.IBinding
import org.eclipse.cdt.core.dom.ast.ICompositeType
import org.eclipse.cdt.core.dom.ast.IField
import org.eclipse.cdt.core.dom.ast.IParameter
import org.eclipse.cdt.core.dom.ast.IQualifierType
import org.eclipse.cdt.core.dom.ast.IType
import org.eclipse.cdt.core.dom.ast.ITypedef
import org.eclipse.cdt.core.dom.ast.IVariable
import org.eclipse.cdt.core.dom.ast.cpp.ICPPASTRangeBasedForStatement
import org.eclipse.cdt.core.dom.ast.gnu.c.ICASTKnRFunctionDeclarator
import org.perses.alter.MultiTextReplacement
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/*
 * Shared traversal and rewriting helpers for the C/C++ transformations in this package (the //alter
 * analogue of CReduce's RewriteUtils). Every rewriting helper returns null rather than throwing when
 * a required source location is missing, so callers can skip the affected node and keep going.
 */

/** Visits every [IASTSimpleDeclaration] in this subtree, invoking [action] on each. */
internal inline fun IASTNode.forEachSimpleDeclaration(
  crossinline action: (IASTSimpleDeclaration) -> Unit,
) = forEachDeclaration { if (it is IASTSimpleDeclaration) action(it) }

/** Visits every [IASTDeclaration] in this subtree, invoking [action] on each. */
internal inline fun IASTNode.forEachDeclaration(crossinline action: (IASTDeclaration) -> Unit) {
  accept(
    object : ASTVisitor() {
      init {
        shouldVisitDeclarations = true
      }

      override fun visit(declaration: IASTDeclaration): Int {
        action(declaration)
        return PROCESS_CONTINUE
      }
    },
  )
}

/** Visits every [IASTExpression] in this subtree, invoking [action] on each. */
internal inline fun IASTNode.forEachExpression(crossinline action: (IASTExpression) -> Unit) {
  accept(
    object : ASTVisitor() {
      init {
        shouldVisitExpressions = true
      }

      override fun visit(expression: IASTExpression): Int {
        action(expression)
        return PROCESS_CONTINUE
      }
    },
  )
}

/** Visits every [IASTStatement] in this subtree, invoking [action] on each. */
internal inline fun IASTNode.forEachStatement(crossinline action: (IASTStatement) -> Unit) {
  accept(
    object : ASTVisitor() {
      init {
        shouldVisitStatements = true
      }

      override fun visit(statement: IASTStatement): Int {
        action(statement)
        return PROCESS_CONTINUE
      }
    },
  )
}

/** The statement `x = e;` for a variable `x`, where [expression] is `x = e`. */
internal class VariableAssignment(
  val statement: IASTExpressionStatement,
  val expression: IASTBinaryExpression,
  val offset: Int,
)

/** All assignment statements in [node] whose target is a plain variable, in source order. */
internal fun collectVariableAssignments(node: IASTNode): Map<IVariable, List<VariableAssignment>> {
  val assignments = LinkedHashMap<IVariable, MutableList<VariableAssignment>>()
  node.forEachStatement { statement ->
    if (statement !is IASTExpressionStatement) {
      return@forEachStatement
    }
    val expression = statement.expression as? IASTBinaryExpression ?: return@forEachStatement
    if (expression.operator != IASTBinaryExpression.op_assign) {
      return@forEachStatement
    }
    val target = expression.operand1 as? IASTIdExpression ?: return@forEachStatement
    val variable = target.name.resolveBinding() as? IVariable ?: return@forEachStatement
    val offset = statement.fileLocation?.nodeOffset ?: return@forEachStatement
    assignments
      .getOrPut(variable) { ArrayList() }
      .add(VariableAssignment(statement, expression, offset))
  }
  return assignments
}

/** Visits every [IASTDeclSpecifier] in this subtree, invoking [action] on each. */
internal inline fun IASTNode.forEachDeclSpecifier(
  crossinline action: (IASTDeclSpecifier) -> Unit,
) {
  accept(
    object : ASTVisitor() {
      init {
        shouldVisitDeclSpecifiers = true
      }

      override fun visit(declSpec: IASTDeclSpecifier): Int {
        action(declSpec)
        return PROCESS_CONTINUE
      }
    },
  )
}

/** A deletion of the half-open range `[offset, offset + length)`; null when [length] is not positive. */
internal fun deletion(
  offset: Int,
  length: Int,
): SingleTextReplacement? {
  if (length <= 0) {
    return null
  }
  return SingleTextReplacement(offset = offset, length = length, replacement = "")
}

/** The declarator that holds the name: `*f` in `int (*f)(void)`. */
internal fun innermostDeclarator(declarator: IASTDeclarator): IASTDeclarator {
  var current = declarator
  while (current.nestedDeclarator != null) {
    current = current.nestedDeclarator
  }
  return current
}

/** The exclusive end offset of this source range (`nodeOffset + nodeLength`). */
internal val IASTFileLocation.nodeEnd: Int
  get() = nodeOffset + nodeLength

/** Deletes the last pointer operator (`*`) of [declarator], reducing its level by one; null if none. */
internal fun removeLastPointerOperator(declarator: IASTDeclarator): SingleTextReplacement? =
  declarator.pointerOperators.lastOrNull()?.let { deleteNode(it) }

/** Deletes [node]'s entire source range; null if it has no file location. */
internal fun deleteNode(node: IASTNode): SingleTextReplacement? {
  val location = node.fileLocation ?: return null
  return deletion(location.nodeOffset, location.nodeLength)
}

/** Replaces [node]'s source range with [replacement]; null if it has no file location. */
internal fun replaceNode(
  node: IASTNode,
  replacement: String,
): SingleTextReplacement? {
  val location = node.fileLocation ?: return null
  return SingleTextReplacement(
    offset = location.nodeOffset,
    length = location.nodeLength,
    replacement = replacement,
  )
}

/** Inserts [text] immediately after [node]'s source range; null if it has no file location. */
internal fun insertAfterNode(
  node: IASTNode,
  text: String,
): SingleTextReplacement? {
  val location = node.fileLocation ?: return null
  return SingleTextReplacement(
    offset = location.nodeEnd,
    length = 0,
    replacement = text,
  )
}

/** Inserts [text] immediately before [node]'s source range; null if it has no file location. */
internal fun insertBeforeNode(
  node: IASTNode,
  text: String,
): SingleTextReplacement? {
  val location = node.fileLocation ?: return null
  return SingleTextReplacement(offset = location.nodeOffset, length = 0, replacement = text)
}

/**
 * The nearest ancestor statement that is a direct child of a compound statement (a block), or null
 * when there is none (e.g. an expression at file scope). This is a valid insertion point for hoisting
 * a statement before [node]'s enclosing statement.
 */
internal fun enclosingBlockStatement(node: IASTNode): IASTStatement? {
  var current: IASTNode = node
  while (true) {
    val parent = current.parent ?: return null
    if (parent is IASTCompoundStatement && current is IASTStatement) {
      return current
    }
    current = parent
  }
}

/**
 * A point at which to insert a hoisted statement: [statement] is the statement to insert before, and
 * [needsBraces] is true when that statement is a braceless control-flow body that must be wrapped in
 * braces so the hoisted statement stays inside the branch. Returned by [enclosingStatementForInsertion].
 */
internal data class StatementInsertionPoint(
  val statement: IASTStatement,
  val needsBraces: Boolean,
)

/**
 * The [StatementInsertionPoint] before which a hoisted statement should be inserted: the nearest
 * ancestor statement of [node] that is either a direct child of a compound statement (no braces
 * needed) or the braceless body/branch of a control-flow statement (`if`/`for`/`while`/`do`; braces
 * needed). Returns null when there is no enclosing statement (e.g. a file-scope initializer). Used by
 * the hoisting passes (remove-nested-function, simple-inliner, simplify-if).
 */
internal fun enclosingStatementForInsertion(node: IASTNode): StatementInsertionPoint? {
  var current: IASTNode = node
  while (true) {
    val parent = current.parent ?: return null
    if (current is IASTStatement) {
      if (parent is IASTCompoundStatement) {
        return StatementInsertionPoint(current, needsBraces = false)
      }
      if (isControlFlowBody(parent, current)) {
        return StatementInsertionPoint(current, needsBraces = true)
      }
    }
    current = parent
  }
}

/** True when [child] is the (braceless) body/branch sub-statement of control statement [parent]. */
private fun isControlFlowBody(
  parent: IASTNode,
  child: IASTStatement,
): Boolean =
  when (parent) {
    is IASTIfStatement -> parent.thenClause === child || parent.elseClause === child
    is IASTForStatement -> parent.body === child
    is IASTWhileStatement -> parent.body === child
    is IASTDoStatement -> parent.body === child
    is ICPPASTRangeBasedForStatement -> parent.body === child
    else -> false
  }

/** The innermost ancestor of [node] (or [node] itself) whose parent is the translation unit. */
internal fun enclosingTopLevelDeclaration(node: IASTNode): IASTNode? {
  var current: IASTNode = node
  while (true) {
    val parent = current.parent ?: return null
    if (parent is IASTTranslationUnit) {
      return current
    }
    current = parent
  }
}

/**
 * A C-compatible spelling of a struct/union type: the `struct`/`union` keyword plus its tag name (in
 * C the bare tag name is not a type). Anonymous composites fall back to CDT's rendering.
 */
internal fun compositeTypeName(type: ICompositeType): String {
  val name = type.name
  if (name.isEmpty()) {
    return ASTTypeUtil.getType(type)
  }
  val keyword = if (type.key == ICompositeType.k_union) "union" else "struct"
  return "$keyword $name"
}

/**
 * The integer value of [expression] when it is (modulo parentheses/casts) an integer literal,
 * otherwise null. Handles decimal, hex (`0x`), and octal literals with `u`/`l` suffixes.
 */
internal fun integerLiteralValue(expression: IASTExpression?): Int? {
  val inner = expression?.let { unwrapExpression(it) } ?: return null
  if (inner !is IASTLiteralExpression ||
    inner.kind != IASTLiteralExpression.lk_integer_constant
  ) {
    return null
  }
  val text = String(inner.value).trim().trimEnd('u', 'U', 'l', 'L')
  if (text.isEmpty()) {
    return null
  }
  return try {
    when {
      text.startsWith("0x") || text.startsWith("0X") -> text.substring(2).toInt(16)
      text.length > 1 && text.startsWith("0") -> text.toInt(8)
      else -> text.toInt()
    }
  } catch (e: NumberFormatException) {
    null
  }
}

/** The number of tokens of [expression], or null when it covers only a part of a macro expansion. */
internal fun tokenCount(expression: IASTExpression): Int? =
  try {
    generateSequence(expression.syntax) { it.next }.count()
  } catch (_: ExpansionOverlapsBoundaryException) {
    null
  }

/** Strips enclosing parentheses and casts from [expression], returning the inner expression. */
internal fun unwrapExpression(expression: IASTExpression): IASTExpression {
  var current = expression
  while (true) {
    current =
      when {
        current is IASTUnaryExpression &&
          current.operator == IASTUnaryExpression.op_bracketedPrimary -> current.operand
        current is IASTCastExpression -> current.operand
        else -> return current
      }
  }
}

/** Whether [operand] needs parentheses as an operand of [operator], which is `&&` or `||`. */
internal fun needsParenthesesNextTo(
  operator: String,
  operand: IASTExpression,
): Boolean =
  when (operand) {
    is IASTConditionalExpression, is IASTExpressionList -> true
    is IASTBinaryExpression ->
      operand.operator in ASSIGNMENT_OPERATORS ||
        (operator == "&&" && operand.operator == IASTBinaryExpression.op_logicalOr)
    else -> false
  }

internal val ASSIGNMENT_OPERATORS =
  IASTBinaryExpression.op_assign..IASTBinaryExpression.op_binaryOrAssign

private val NEGATED_COMPARISONS =
  mapOf(
    IASTBinaryExpression.op_equals to "!=",
    IASTBinaryExpression.op_notequals to "==",
    IASTBinaryExpression.op_lessThan to ">=",
    IASTBinaryExpression.op_lessEqual to ">",
    IASTBinaryExpression.op_greaterThan to "<=",
    IASTBinaryExpression.op_greaterEqual to "<",
  )

/**
 * The text of the negated [condition]; a comparison is negated by its operator, `a < b` to `a >= b`.
 * Null if it needs the parentheses of `!(a && b)` and the rest of the edit removes fewer tokens
 * ([removedTokens]) than those add.
 */
internal fun negatedCondition(
  condition: IASTExpression,
  removedTokens: Int,
): String? {
  if (condition is IASTUnaryExpression && condition.operator == IASTUnaryExpression.op_not) {
    return condition.operand.rawSignature
  }
  if (condition is IASTBinaryExpression) {
    NEGATED_COMPARISONS[condition.operator]?.let {
      return "${condition.operand1.rawSignature} $it ${condition.operand2.rawSignature}"
    }
  }
  val needsParentheses =
    condition is IASTBinaryExpression ||
      condition is IASTConditionalExpression ||
      condition is IASTExpressionList
  val text = condition.rawSignature
  return when {
    !needsParentheses -> "!$text"
    removedTokens >= 3 -> "!($text)"
    else -> null
  }
}

/** The body of the loop [statement], or null if it is not a loop. */
internal fun getLoopBody(statement: IASTStatement): IASTStatement? =
  when (statement) {
    is IASTForStatement -> statement.body
    is IASTWhileStatement -> statement.body
    is IASTDoStatement -> statement.body
    is ICPPASTRangeBasedForStatement -> statement.body
    else -> null
  }

/** Like [unwrapExpression], but keeps casts. */
internal fun stripParentheses(expression: IASTExpression): IASTExpression {
  var current = expression
  while (current is IASTUnaryExpression &&
    current.operator == IASTUnaryExpression.op_bracketedPrimary
  ) {
    current = current.operand
  }
  return current
}

/** Strips typedef and cv-qualifier layers from [type], returning the underlying type (or null). */
internal fun unwrapType(type: IType?): IType? {
  var current = type
  while (true) {
    current =
      when (current) {
        is ITypedef -> current.type
        is IQualifierType -> current.type
        else -> return current
      }
  }
}

/**
 * Deletes the [index]-th element of a comma-separated list ([elements]) together with one adjacent
 * comma: the trailing comma for a non-last element (e.g. `a, ` in `int a, b;`), the leading comma
 * for the last element (e.g. `, b`). A sole element is deleted on its own. Returns null when a
 * required file location is missing.
 */
internal fun deleteListElementWithComma(
  elements: Array<out IASTNode>,
  index: Int,
): SingleTextReplacement? {
  val location = elements[index].fileLocation ?: return null
  if (elements.size == 1) {
    return deletion(location.nodeOffset, location.nodeLength)
  }
  return if (index < elements.size - 1) {
    val nextLocation = elements[index + 1].fileLocation ?: return null
    deletion(location.nodeOffset, nextLocation.nodeOffset - location.nodeOffset)
  } else {
    val previousLocation = elements[index - 1].fileLocation ?: return null
    val previousEnd = previousLocation.nodeEnd
    deletion(previousEnd, location.nodeEnd - previousEnd)
  }
}

/**
 * The enclosing declaration statement (for locals) or the simple declaration itself (for file-scope
 * declarations); both span the trailing semicolon, so deleting it or inserting right after behaves
 * correctly.
 */
internal fun enclosingStatementOrDeclaration(declaration: IASTSimpleDeclaration): IASTNode {
  val parent = declaration.parent
  return if (parent is IASTDeclarationStatement) parent else declaration
}

/** Deletes [declaration] with its `;`, except in the header of a `for` loop, which needs the `;`. */
internal fun deleteDeclaration(declaration: IASTSimpleDeclaration): SingleTextReplacement? {
  val node = enclosingStatementOrDeclaration(declaration)
  return if (node.parent is IASTForStatement) replaceNode(node, ";") else deleteNode(node)
}

/**
 * Removes the [index]-th declarator of [declaration]: when it is the sole declarator, the whole
 * declaration (its enclosing statement/declaration, which spans the trailing `;` or, for a struct
 * member, the member itself); otherwise just that declarator and an adjacent comma.
 */
internal fun removeDeclaratorAt(
  declaration: IASTSimpleDeclaration,
  index: Int,
): SingleTextReplacement? =
  if (declaration.declarators.size == 1) {
    deleteDeclaration(declaration)
  } else {
    deleteListElementWithComma(declaration.declarators, index)
  }

/** True when [binding] has no references (uses) anywhere in this translation unit. */
internal fun IASTTranslationUnit.hasNoReferences(binding: IBinding): Boolean =
  getReferences(binding).isEmpty()

/**
 * Shared driver for CReduce's param-to-local and param-to-global. For every function parameter it
 * emits one variant that removes that parameter from every declaration of the function, removes the
 * matching argument from every call, and inserts a replacement variable via [buildVariableInsertion]
 * (a local at the body's start for param-to-local, a global before the function for param-to-global),
 * given the parameter's declaration text such as `int x`; it returns null to add no variable. No
 * variable is added for an unnamed parameter or a function with no definition. One variant per
 * (function, parameter).
 *
 * An old-style definition `f(x) long x; { ... }` counts too: clang_delta sees its parameters as
 * ordinary ones. A parameter without a type is `int`, as in C89.
 */
internal fun collectParameterToVariableVariants(
  translationUnit: IASTTranslationUnit,
  buildVariableInsertion: (
    definition: IASTFunctionDefinition,
    declarationText: String,
  ) -> SingleTextReplacement?,
): List<Transformation> {
  class FunctionInfo {
    val declarators = ArrayList<IASTStandardFunctionDeclarator>()
    var definition: IASTFunctionDefinition? = null
    var knrDefinition: IASTFunctionDefinition? = null
  }

  val functions = LinkedHashMap<IBinding, FunctionInfo>()
  translationUnit.forEachDeclaration { declaration ->
    when (declaration) {
      is IASTFunctionDefinition -> {
        val declarator = declaration.declarator
        val info =
          declarator.name.resolveBinding()?.let { functions.getOrPut(it) { FunctionInfo() } }
            ?: return@forEachDeclaration
        when (declarator) {
          is IASTStandardFunctionDeclarator -> {
            info.declarators.add(declarator)
            info.definition = declaration
          }
          is ICASTKnRFunctionDeclarator -> info.knrDefinition = declaration
        }
      }
      is IASTSimpleDeclaration ->
        for (declarator in declaration.declarators) {
          if (declarator is IASTStandardFunctionDeclarator) {
            declarator.name.resolveBinding()?.let {
              functions.getOrPut(it) { FunctionInfo() }.declarators.add(declarator)
            }
          }
        }
    }
  }

  val result = ArrayList<Transformation>()
  for ((binding, info) in functions) {
    val knrDefinition = info.knrDefinition
    if (knrDefinition != null) {
      result.addAll(
        collectKnRParameterVariants(
          translationUnit,
          binding,
          knrDefinition,
          info.declarators,
          buildVariableInsertion,
        ),
      )
      continue
    }
    val referenceDeclarator =
      info.definition?.declarator as? IASTStandardFunctionDeclarator
        ?: info.declarators.first()
    val parameters = referenceDeclarator.parameters
    // CReduce skips `foo(int, ...)`: the lone non-variadic parameter cannot be removed cleanly.
    if (referenceDeclarator.takesVarArgs() && parameters.size == 1) {
      continue
    }
    // `f(void)` is a no-parameter list; CDT models it as a single `void` parameter, so skip it.
    if (parameters.size == 1 && isVoidParameterPlaceholder(parameters[0])) {
      continue
    }
    for (index in parameters.indices) {
      val replacements = ArrayList<SingleTextReplacement>()
      for (declarator in info.declarators) {
        if (index < declarator.parameters.size) {
          deleteListElementWithComma(declarator.parameters, index)?.let { replacements.add(it) }
        }
      }
      for (removal in translationUnit.callArgumentRemovals(binding, index)) {
        replacements.add(removal)
      }
      val parameter = parameters[index]
      info.definition?.let { definition ->
        if (parameter.declarator.name
            .toString()
            .isNotEmpty()
        ) {
          buildVariableInsertion(definition, parameterDeclarationText(parameter))
            ?.let { replacements.add(it) }
        }
      }
      multiReplacementOrNull(toDisjointReplacements(replacements))?.let { result.add(it) }
    }
  }
  return result
}

// CDT reads `f(x) {}`, with no declaration list, as a prototype whose parameter `x` has no type.
internal fun parameterDeclarationText(parameter: IASTParameterDeclaration): String =
  if (parameter.declSpecifier.rawSignature.isBlank()) {
    "int ${parameter.rawSignature}"
  } else {
    parameter.rawSignature
  }

/** The declaration of the old-style parameter [name] and its declarator's index there, if it has one. */
private fun findKnRParameterDeclaration(
  function: ICASTKnRFunctionDeclarator,
  name: IASTName,
): Pair<IASTSimpleDeclaration, Int>? {
  val declarator = function.getDeclaratorForParameterName(name) ?: return null
  val declaration = declarator.parent as? IASTSimpleDeclaration ?: return null
  return declaration to declaration.declarators.indexOf(declarator)
}

/** As [parameterDeclarationText], for the parameter [name] of an old-style definition. */
internal fun knrParameterDeclarationText(
  function: ICASTKnRFunctionDeclarator,
  name: IASTName,
): String {
  val (declaration, position) = findKnRParameterDeclaration(function, name) ?: return "int $name"
  return "${declaration.declSpecifier.rawSignature} " +
    declaration.declarators[position].rawSignature
}

private fun collectKnRParameterVariants(
  translationUnit: IASTTranslationUnit,
  binding: IBinding,
  definition: IASTFunctionDefinition,
  prototypes: List<IASTStandardFunctionDeclarator>,
  buildVariableInsertion: (IASTFunctionDefinition, String) -> SingleTextReplacement?,
): List<Transformation> {
  val declarator = definition.declarator as ICASTKnRFunctionDeclarator
  val names = declarator.parameterNames
  val result = ArrayList<Transformation>()
  for (index in names.indices) {
    val replacements = ArrayList<SingleTextReplacement>()
    deleteListElementWithComma(names, index)?.let { replacements.add(it) }
    findKnRParameterDeclaration(declarator, names[index])?.let { (declaration, position) ->
      removeDeclaratorAt(declaration, position)?.let { replacements.add(it) }
    }
    val declarationText = knrParameterDeclarationText(declarator, names[index])
    for (prototype in prototypes) {
      if (index < prototype.parameters.size) {
        deleteListElementWithComma(prototype.parameters, index)?.let { replacements.add(it) }
      }
    }
    replacements.addAll(translationUnit.callArgumentRemovals(binding, index))
    buildVariableInsertion(definition, declarationText)?.let { replacements.add(it) }
    multiReplacementOrNull(toDisjointReplacements(replacements))?.let { result.add(it) }
  }
  return result
}

/**
 * Applies pairwise-disjoint [splices] to [text] and returns the resulting string. Each splice's
 * [SingleTextReplacement.offset] is interpreted *relative to [text]* (not the whole file), with
 * `length = 0` denoting an insertion; splices are applied left to right and any that overlaps an
 * earlier one or falls outside [text] is skipped. Used to build a replacement string from a node's
 * source text with sub-ranges substituted (e.g. parameter references in a return expression, or
 * `return` keywords in an inlined body). Unlike [MultiTextReplacement] this tolerates an empty list
 * and degrades on overlap rather than throwing.
 */
internal fun applyTextSplices(
  text: String,
  splices: List<SingleTextReplacement>,
): String {
  if (splices.isEmpty()) {
    return text
  }
  val builder = StringBuilder()
  var cursor = 0
  for (splice in splices.sortedBy { it.offset }) {
    if (splice.offset < cursor ||
      splice.offset < 0 ||
      splice.offset + splice.length > text.length
    ) {
      continue
    }
    builder.append(text, cursor, splice.offset)
    builder.append(splice.replacement)
    cursor = splice.offset + splice.length
  }
  builder.append(text, cursor, text.length)
  return builder.toString()
}

/** True only when the return type is *confidently* `void`. */
internal fun returnsVoid(
  declSpecifier: IASTDeclSpecifier,
  declarator: IASTFunctionDeclarator,
): Boolean =
  declSpecifier is IASTSimpleDeclSpecifier &&
    declSpecifier.type == IASTSimpleDeclSpecifier.t_void &&
    declarator.pointerOperators.isEmpty()

/** True for the `void` token in a `(void)` parameter list (which denotes no parameters). */
internal fun isVoidParameterPlaceholder(parameter: IASTParameterDeclaration): Boolean {
  val specifier = parameter.declSpecifier
  return specifier is IASTSimpleDeclSpecifier &&
    specifier.type == IASTSimpleDeclSpecifier.t_void &&
    parameter.declarator.name
      .toString()
      .isEmpty() &&
    parameter.declarator.pointerOperators.isEmpty()
}

/** Removals of the [index]-th argument of every call to [function] in this translation unit. */
private fun IASTTranslationUnit.callArgumentRemovals(
  function: IBinding,
  index: Int,
): List<SingleTextReplacement> {
  val removals = ArrayList<SingleTextReplacement>()
  for (reference in getReferences(function)) {
    val idExpression = reference.parent as? IASTIdExpression ?: continue
    val call = idExpression.parent as? IASTFunctionCallExpression ?: continue
    if (call.functionNameExpression !== idExpression) {
      continue
    }
    val arguments = call.arguments
    if (index < arguments.size) {
      deleteListElementWithComma(arguments, index)?.let { removals.add(it) }
    }
  }
  return removals
}

/**
 * Builds a single transformation that renames each binding in [bindingToName] to its new name,
 * rewriting every declaration name and reference of that binding. Returns null when nothing is
 * renamed. Used by the rename-{var,fun,param} ports.
 */
internal fun IASTTranslationUnit.renameBindings(
  bindingToName: Map<out IBinding, String>,
): Transformation? {
  val replacements = ArrayList<SingleTextReplacement>()
  for ((binding, newName) in bindingToName) {
    // Skip a binding already spelled with its target name, like CReduce, so the rename never emits a
    // pure no-op variant (identical to the input).
    if (binding.name == newName) {
      continue
    }
    for (declarationName in getDeclarationsInAST(binding)) {
      replaceNode(declarationName, newName)?.let { replacements.add(it) }
    }
    for (referenceName in getReferences(binding)) {
      replaceNode(referenceName, newName)?.let { replacements.add(it) }
    }
  }
  return multiReplacementOrNull(toDisjointReplacements(replacements))
}

/**
 * Bundles [replacements] into a single [MultiTextReplacement], or returns null when the list is
 * empty. Used by transformations that group several rewrite sites into one instance and must skip the
 * instance when no site survived collection.
 */
internal fun multiReplacementOrNull(replacements: List<SingleTextReplacement>): Transformation? =
  if (replacements.isEmpty()) null else MultiTextReplacement(ImmutableList.copyOf(replacements))

/**
 * Combines same-type variable declarations from one scope (CReduce's combine-{global,local}-var).
 * [declarations] must be in source order. They are grouped by the type of their first declarator;
 * for each group, one variant per declaration after the first appends that declaration's declarators
 * to the first declaration and removes the declaration's node (given by [removalNodeOf]). For example
 * `int a; int b;` yields a variant `int a, b;` with the second declaration removed.
 */
internal fun combineSameTypeVarDeclarations(
  declarations: List<IASTSimpleDeclaration>,
  removalNodeOf: (IASTSimpleDeclaration) -> IASTNode,
): List<Transformation> {
  val groups = LinkedHashMap<String, MutableList<IASTSimpleDeclaration>>()
  for (declaration in declarations) {
    val key = combinableTypeKey(declaration) ?: continue
    groups.getOrPut(key) { ArrayList() }.add(declaration)
  }

  val result = ArrayList<Transformation>()
  for (group in groups.values) {
    if (group.size < 2) {
      continue
    }
    val anchor = group[0].declarators.last().fileLocation ?: continue
    val insertOffset = anchor.nodeEnd
    for (i in 1 until group.size) {
      val other = group[i]
      val declaratorsText = other.declarators.joinToString(", ") { it.rawSignature }
      val insertion = SingleTextReplacement(insertOffset, 0, ", $declaratorsText")
      val removal = deleteNode(removalNodeOf(other)) ?: continue
      result.add(MultiTextReplacement(ImmutableList.of(insertion, removal)))
    }
  }
  return result
}

/**
 * The grouping key for [combineSameTypeVarDeclarations]: the (typedef-stripped) type of the first
 * declarator, or null when the declaration is not a plain multi-combinable variable declaration (it
 * defines a struct/union/enum body, has no declarator, or its first declarator is not a variable).
 */
private fun combinableTypeKey(declaration: IASTSimpleDeclaration): String? {
  val specifier = declaration.declSpecifier
  if (specifier is IASTCompositeTypeSpecifier || specifier is IASTEnumerationSpecifier) {
    return null
  }
  val declarators = declaration.declarators
  if (declarators.isEmpty()) {
    return null
  }
  val binding = declarators[0].name.resolveBinding()
  if (binding !is IVariable || binding is IField || binding is IParameter) {
    return null
  }
  val type = binding.type ?: return null
  return ASTTypeUtil.getType(unwrapType(type) ?: type)
}

/**
 * Greedily keeps a pairwise-disjoint subset of [replacements], dropping any that would overlap one
 * already kept. Useful when grouped rewrite sites can nest (e.g. a struct definition that contains a
 * use of its own tag, or a subscript nested in another subscript of the same array): the outer,
 * earlier replacement is kept and the contained one dropped, so [MultiTextReplacement] never sees an
 * overlap.
 */
internal fun toDisjointReplacements(
  replacements: List<SingleTextReplacement>,
): List<SingleTextReplacement> {
  val sorted = replacements.sortedWith(compareBy({ it.offset }, { -it.length }))
  val kept = ArrayList<SingleTextReplacement>()
  var coveredUpTo = -1
  for (replacement in sorted) {
    if (replacement.offset >= coveredUpTo) {
      kept.add(replacement)
      coveredUpTo = replacement.offset + replacement.length
    }
  }
  return kept
}
