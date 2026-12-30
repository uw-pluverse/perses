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
import org.eclipse.cdt.core.dom.ast.IASTDeclarator
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTFieldReference
import org.eclipse.cdt.core.dom.ast.IASTIdExpression
import org.eclipse.cdt.core.dom.ast.IASTName
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.eclipse.cdt.core.dom.ast.IArrayType
import org.eclipse.cdt.core.dom.ast.IBinding
import org.eclipse.cdt.core.dom.ast.IField
import org.eclipse.cdt.core.dom.ast.IParameter
import org.eclipse.cdt.core.dom.ast.IPointerType
import org.eclipse.cdt.core.dom.ast.IType
import org.eclipse.cdt.core.dom.ast.IVariable
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * A translation of CReduce's `ReducePointerLevel` (clang_delta `reduce-pointer-level`).
 *
 * It removes one level of indirection from a pointer variable or struct/union field and rewrites its
 * uses to stay (mostly) consistent: `int **p` becomes `int *p`, a dereference `*p` drops a `*`, a
 * plain read `p` gains an `&`, and an arrow access `p->f` becomes `p.f`. One variant per qualifying
 * pointer variable/field.
 *
 * As CReduce notes, this is an unsound, best-effort rewrite; per the //alter prime directive variants
 * are filtered downstream and need not be valid. This port is deliberately a **superset** focused on
 * matching the set of *opportunities* (the differential check compares variant counts, exact=False):
 *
 * - **No indirect-level sort / address-taken / "complex assignment" filtering.** CReduce sorts
 *   candidates by indirection level and excludes a below-top-level pointer that is address-taken or
 *   assigned a non-trivial right-hand side. This port emits a variant for *every* pointer
 *   variable/field (it also keeps void pointers, incomplete pointees, and self-referential record
 *   pointers that CReduce drops), so it may produce additional variants — never fewer.
 * - **Best-effort, non-reconstructed initializers.** CReduce rewrites a reduced variable's
 *   initializer through a large case analysis (global vs. local, `&x` -> `x`, init-list peeling, …);
 *   this port leaves the initializer text unchanged, so the produced variant may be invalid.
 * - Per-use edits are applied only for the direct (un-parenthesized) dereference/arrow forms;
 *   otherwise the use gets an `&`, which is what CReduce does for a plain read.
 *
 * The declaration's `*` is removed via [removeLastPointerOperator]; a candidate whose pointer comes
 * solely through a typedef (no `*` token to remove) and that has no uses yields no edit and is skipped.
 */
class ReducePointerLevelTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    // One candidate per pointer variable/field binding, keyed in discovery order for determinism.
    val candidates = LinkedHashMap<IBinding, IASTDeclarator>()
    translationUnit.forEachSimpleDeclaration { declaration ->
      for (declarator in declaration.declarators) {
        val binding = declarator.name.resolveBinding() ?: continue
        if (isReduciblePointer(binding)) {
          candidates.putIfAbsent(binding, declarator)
        }
      }
    }

    val transformations = ImmutableList.builder<Transformation>()
    for ((binding, declarator) in candidates) {
      buildReduction(translationUnit, binding, declarator)?.let { transformations.add(it) }
    }
    return transformations.build()
  }

  /** True when [binding] is a variable or field whose type (after peeling arrays) is a pointer. */
  private fun isReduciblePointer(binding: IBinding): Boolean =
    when (binding) {
      is IParameter -> false
      is IField -> isPointerAfterArrays(binding.type)
      is IVariable -> isPointerAfterArrays(binding.type)
      else -> false
    }

  private fun isPointerAfterArrays(type: IType?): Boolean {
    var current = unwrapType(type)
    while (current is IArrayType) {
      current = unwrapType(current.type)
    }
    return current is IPointerType
  }

  private fun buildReduction(
    translationUnit: IASTTranslationUnit,
    binding: IBinding,
    declarator: IASTDeclarator,
  ): Transformation? {
    val isField = binding is IField
    val replacements = ArrayList<SingleTextReplacement>()
    removeLastPointerOperator(declarator)?.let { replacements.add(it) }
    val references =
      translationUnit
        .getReferences(binding)
        .sortedBy { it.fileLocation?.nodeOffset ?: Int.MAX_VALUE }
    for (reference in references) {
      useEdit(reference, isField)?.let { replacements.add(it) }
    }
    return multiReplacementOrNull(toDisjointReplacements(replacements))
  }

  /**
   * The edit for one use of the reduced declaration: drop the `*` of a direct dereference, turn a
   * direct `->` into `.`, or otherwise insert `&` before the use (mirroring CReduce's plain-read
   * rewrite). For a field, the use expression is the member access; for a variable, the identifier.
   */
  private fun useEdit(
    reference: IASTName,
    isField: Boolean,
  ): SingleTextReplacement? {
    val useExpression: IASTExpression =
      if (isField) {
        reference.parent as? IASTFieldReference ?: return null
      } else {
        reference.parent as? IASTIdExpression ?: return null
      }
    val useLocation = useExpression.fileLocation ?: return null
    val parent = useExpression.parent

    if (parent is IASTUnaryExpression &&
      parent.operator == IASTUnaryExpression.op_star &&
      parent.operand === useExpression
    ) {
      // Direct dereference `*use`: remove the leading `*` (and any spaces before the operand).
      val parentLocation = parent.fileLocation ?: return null
      return deletion(parentLocation.nodeOffset, useLocation.nodeOffset - parentLocation.nodeOffset)
    }

    if (parent is IASTFieldReference &&
      parent.isPointerDereference &&
      parent.fieldOwner === useExpression
    ) {
      // Direct arrow access `use->field`: replace the `->` (and surrounding spaces) with `.`.
      val ownerEnd = useLocation.nodeEnd
      val fieldNameLocation = parent.fieldName.fileLocation ?: return null
      val length = fieldNameLocation.nodeOffset - ownerEnd
      if (length <= 0) {
        return null
      }
      return SingleTextReplacement(ownerEnd, length, ".")
    }

    // Plain read (or any other context): insert `&` before the use.
    return SingleTextReplacement(useLocation.nodeOffset, 0, "&")
  }
}
