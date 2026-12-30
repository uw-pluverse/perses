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
import org.eclipse.cdt.core.dom.ast.IASTDeclarator
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTFieldReference
import org.eclipse.cdt.core.dom.ast.IASTIdExpression
import org.eclipse.cdt.core.dom.ast.IASTInitializerClause
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.eclipse.cdt.core.dom.ast.IArrayType
import org.eclipse.cdt.core.dom.ast.IBasicType
import org.eclipse.cdt.core.dom.ast.ICompositeType
import org.eclipse.cdt.core.dom.ast.IEnumeration
import org.eclipse.cdt.core.dom.ast.IField
import org.eclipse.cdt.core.dom.ast.IFunctionType
import org.eclipse.cdt.core.dom.ast.IParameter
import org.eclipse.cdt.core.dom.ast.IPointerType
import org.eclipse.cdt.core.dom.ast.IProblemType
import org.eclipse.cdt.core.dom.ast.IType
import org.eclipse.cdt.core.dom.ast.IVariable
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * A translation of CReduce's `AggregateToScalar` (clang_delta) transformation.
 *
 * It replaces accesses to an aggregate member with a corresponding scalar variable. For a given
 * aggregate access (e.g. `s.x`, `a[1]`, or `p->y`) it creates a fresh scalar variable, initializes
 * it with a made-up constant, and substitutes every access to that same aggregate member with a
 * reference to the new scalar. `*a` and `a->f` are other ways to write `a[0]` and `a[0].f`, so they
 * count as the same member.
 *
 * Design note: the goal of this port is to produce a *conceptual superset* of the variants CReduce
 * produces, never to miss a transformation opportunity. Validity of the produced programs does not
 * matter (every variant is filtered downstream by property testing), so collection is deliberately
 * liberal and syntax-first: CReduce's semantic filters are applied only when the corresponding
 * information is actually available from CDT, and any analysis failure (unresolved type, binding,
 * field index, or declaration) degrades to a best-effort variant rather than dropping the
 * opportunity.
 */
class AggregateToScalarTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  /**
   * One component of an access path, e.g. the `0` in `a[0]` or the field of `s.f`. Each component
   * carries a stable [key] used for grouping and a [display] used to build the new variable name.
   * Two accesses are considered the same aggregate location iff their base name and the [key]s of
   * their components match.
   */
  private class PathComponent(
    val key: String,
    val display: String,
  )

  /** Groups accesses that refer to the same member of the same (syntactic) variable. */
  private data class AccessKey(
    val baseName: String,
    val componentKeys: List<String>,
  )

  private class AccessGroup {
    val accesses = ArrayList<IASTExpression>()
    val displays = ArrayList<String>()
    var variable: IVariable? = null
  }

  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val declaratorsByVariable = HashMap<IVariable, IASTDeclarator>()
    val declaratorsByName = HashMap<String, IASTDeclarator>()
    collectVariableDeclarators(translationUnit, declaratorsByVariable, declaratorsByName)

    // Preserve discovery order so the generated variants are deterministic.
    val groups = LinkedHashMap<AccessKey, AccessGroup>()
    translationUnit.forEachExpression { expression ->
      if (expression is IASTFieldReference ||
        expression is IASTArraySubscriptExpression ||
        isDereference(expression)
      ) {
        collectAccess(expression, groups)
      }
    }

    val transformations = ImmutableList.builder<Transformation>()
    // Deterministic, sequential default values (1, 2, 3, ...) for the introduced scalars.
    var nextDefaultValue = 1
    for ((key, group) in groups) {
      val transformation =
        buildTransformation(key, group, declaratorsByVariable, declaratorsByName, nextDefaultValue)
          ?: continue
      transformations.add(transformation)
      nextDefaultValue++
    }
    return transformations.build()
  }

  private fun collectAccess(
    access: IASTExpression,
    groups: LinkedHashMap<AccessKey, AccessGroup>,
  ) {
    // Soft scalar filter: CReduce only scalarizes scalar accesses. Skip when we can *confidently*
    // tell the access is a non-scalar aggregate (limits noise); collect when the type is unknown.
    val accessType = unwrapType(access.expressionType)
    if (isResolvedType(accessType) && !isScalarType(accessType)) {
      return
    }

    val components = ArrayList<PathComponent>()
    val base = computeBaseAndComponents(access, components)
    // CReduce requires the base to be a plain variable reference (DeclRefExpr); keep that
    // structural requirement, but read the name syntactically so an unresolved binding is fine.
    if (base !is IASTIdExpression) {
      return
    }
    val baseName = base.name.toString()
    if (baseName.isEmpty()) {
      return
    }

    val binding = base.name.resolveBinding() as? IVariable
    // Soft parameter filter: CReduce never scalarizes parameter accesses. Only skip when we are
    // *sure* the base is a parameter.
    if (binding is IParameter) {
      return
    }
    // Soft aggregate filter: CReduce only handles struct/union/array/pointer variables. Only skip
    // when the variable type is resolved and is confidently none of those.
    if (binding != null) {
      val variableType = unwrapType(binding.type)
      if (isResolvedType(variableType) &&
        variableType !is ICompositeType &&
        variableType !is IArrayType &&
        variableType !is IPointerType
      ) {
        return
      }
    }

    val accessKey = AccessKey(baseName, components.map { it.key })
    val group = groups.getOrPut(accessKey) { AccessGroup() }
    group.accesses.add(access)
    if (group.displays.isEmpty()) {
      group.displays.addAll(components.map { it.display })
    }
    if (group.variable == null && binding != null) {
      group.variable = binding
    }
  }

  /**
   * Walks an access expression from the outside in, recording a [PathComponent] for each
   * field/subscript/dereference level, and returns the innermost base expression. Mirrors CReduce's
   * `getBaseExprAndIdxs`, but never bails out on a resolution failure: an unresolved field falls
   * back to its source name.
   */
  private fun computeBaseAndComponents(
    start: IASTExpression,
    components: MutableList<PathComponent>,
  ): IASTExpression {
    var current: IASTExpression = start
    while (true) {
      val node = unwrapExpression(current)
      when {
        node is IASTFieldReference -> {
          components.add(fieldComponent(node))
          if (node.isPointerDereference) {
            components.add(indexComponent(0))
          }
          current = node.fieldOwner
        }
        node is IASTArraySubscriptExpression -> {
          components.add(indexComponent(evaluateSubscript(node.argument)))
          current = node.arrayExpression
        }
        node is IASTUnaryExpression && isDereference(node) -> {
          components.add(indexComponent(0))
          current = node.operand
        }
        else -> return node
      }
    }
  }

  private fun isDereference(expression: IASTExpression): Boolean =
    expression is IASTUnaryExpression && expression.operator == IASTUnaryExpression.op_star

  private fun indexComponent(index: Int): PathComponent =
    PathComponent(key = "i$index", display = index.toString())

  private fun fieldComponent(fieldReference: IASTFieldReference): PathComponent {
    val fieldName = fieldReference.fieldName.toString()
    val field = fieldReference.fieldName.resolveBinding() as? IField
    val index = field?.let { fieldIndex(it) }
    return if (index != null) {
      PathComponent(key = "f$index", display = index.toString())
    } else {
      // Resolution failed: fall back to the syntactic field name so the opportunity survives.
      PathComponent(key = "n$fieldName", display = fieldName)
    }
  }

  private fun buildTransformation(
    key: AccessKey,
    group: AccessGroup,
    declaratorsByVariable: Map<IVariable, IASTDeclarator>,
    declaratorsByName: Map<String, IASTDeclarator>,
    defaultValue: Int,
  ): Transformation? {
    if (group.accesses.isEmpty()) {
      return null
    }

    val newName =
      buildString {
        append(key.baseName)
        // The component path is built leaf-to-root, so reverse it to read root-to-leaf.
        for (display in group.displays.asReversed()) {
          append('_').append(display)
        }
      }

    val replacements = ImmutableList.builder<SingleTextReplacement>()

    // Best-effort declaration of the new scalar, inserted right after the aggregate's declaration.
    // If we cannot locate the declaration, fall back to a replacement-only variant.
    val declarator =
      group.variable?.let { declaratorsByVariable[it] } ?: declaratorsByName[key.baseName]
    if (declarator != null) {
      val insertion = buildDeclarationInsertion(group, declarator, newName, defaultValue)
      if (insertion != null) {
        replacements.add(insertion)
      }
    }

    for (access in group.accesses) {
      replaceNode(access, newName)?.let { replacements.add(it) }
    }

    return multiReplacementOrNull(replacements.build())
  }

  private fun buildDeclarationInsertion(
    group: AccessGroup,
    declarator: IASTDeclarator,
    newName: String,
    defaultValue: Int,
  ): SingleTextReplacement? {
    val simpleDeclaration = declarator.parent as? IASTSimpleDeclaration ?: return null
    val insertionNode = enclosingStatementOrDeclaration(simpleDeclaration)

    val accessType = unwrapType(group.accesses.first().expressionType)
    // The new scalar's type follows the access type when it is known; otherwise default to int so
    // a declaration is still emitted.
    val typeString =
      if (accessType != null && accessType !is IProblemType) {
        ASTTypeUtil.getType(accessType)
      } else {
        "int"
      }

    val declarationText =
      buildString {
        if (group.variable?.isStatic == true) {
          append("static ")
        }
        append(typeString)
          .append(' ')
          .append(newName)
          .append(" = ")
          .append(defaultInitializer(accessType, defaultValue))
          .append(';')
      }

    return insertAfterNode(insertionNode, " $declarationText")
  }

  private fun collectVariableDeclarators(
    translationUnit: IASTTranslationUnit,
    byVariable: MutableMap<IVariable, IASTDeclarator>,
    byName: MutableMap<String, IASTDeclarator>,
  ) {
    translationUnit.forEachSimpleDeclaration { declaration ->
      for (declarator in declaration.declarators) {
        val name = declarator.name.toString()
        if (name.isNotEmpty()) {
          byName.putIfAbsent(name, declarator)
        }
        val binding = declarator.name.resolveBinding()
        if (binding is IVariable && binding !is IField && binding !is IParameter) {
          byVariable[binding] = declarator
        }
      }
    }
  }

  private fun fieldIndex(field: IField): Int? {
    val owner = field.compositeTypeOwner ?: return null
    val fields = owner.fields
    val name = field.name
    for (i in fields.indices) {
      if (fields[i].name == name) {
        return i
      }
    }
    return null
  }

  private fun evaluateSubscript(subscript: IASTInitializerClause?): Int {
    // If the index cannot be evaluated to an integer constant, fall back to 0 (as CReduce does).
    return integerLiteralValue(subscript as? IASTExpression) ?: 0
  }

  private fun isResolvedType(type: IType?): Boolean = type != null && type !is IProblemType

  /**
   * A simple, deterministic, type-appropriate default initializer for the new scalar. [sequence] is
   * the 1-based position of the produced variant, used so successive numeric scalars get distinct
   * values (1, 2, 3, ...). The type analysis only needs to keep the literal assignable:
   *  - pointer types get the null constant `0` (a non-zero integer is not a valid pointer);
   *  - floating-point types get a floating literal (e.g. `1.0`);
   *  - enum types get one of their own enumerators (a bare integer is not assignable to an enum in
   *    C++), chosen deterministically;
   *  - everything else (integers, char, bool, or unknown) gets the integer [sequence].
   */
  private fun defaultInitializer(
    type: IType?,
    sequence: Int,
  ): String =
    when {
      type is IPointerType -> "0"
      type is IBasicType && isFloatingKind(type.kind) -> "$sequence.0"
      type is IEnumeration -> {
        val enumerators = type.enumerators
        if (enumerators.isNotEmpty()) {
          enumerators[(sequence - 1) % enumerators.size].name
        } else {
          sequence.toString()
        }
      }
      else -> sequence.toString()
    }

  private fun isFloatingKind(kind: IBasicType.Kind): Boolean =
    when (kind) {
      IBasicType.Kind.eFloat,
      IBasicType.Kind.eDouble,
      IBasicType.Kind.eFloat128,
      IBasicType.Kind.eDecimal32,
      IBasicType.Kind.eDecimal64,
      IBasicType.Kind.eDecimal128,
      -> true
      else -> false
    }

  private fun isScalarType(type: IType?): Boolean =
    when (type) {
      is IBasicType -> type.kind != IBasicType.Kind.eVoid
      is IPointerType -> true
      is IEnumeration -> true
      is ICompositeType -> false
      is IArrayType -> false
      is IFunctionType -> false
      // Unknown/unresolved shapes are treated as scalar so we err toward collecting.
      else -> true
    }
}
