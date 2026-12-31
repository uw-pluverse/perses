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
import org.eclipse.cdt.core.dom.ast.IASTCompoundStatement
import org.eclipse.cdt.core.dom.ast.IASTDeclarator
import org.eclipse.cdt.core.dom.ast.IASTFunctionDefinition
import org.eclipse.cdt.core.dom.ast.IASTName
import org.eclipse.cdt.core.dom.ast.IASTNode
import org.eclipse.cdt.core.dom.ast.IASTReturnStatement
import org.eclipse.cdt.core.dom.ast.IASTSimpleDeclaration
import org.eclipse.cdt.core.dom.ast.IASTStatement
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.IFunction
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation

/**
 * Deletes `main` and renames another defined function `f` to `main`, so the program keeps one entry
 * point while losing a whole function. For example, in
 *
 * ```
 * V b() { return (V){b}; }
 * main() {}
 * ```
 *
 * the variant is `V main() { return (V){main}; }`. A compiler crash rarely depends on what `main`
 * does, only on the program still linking.
 *
 * For every function definition other than `main`, there is one variant that keeps the return type of
 * `f`, and a second one that makes it `int` (also dropping specifiers such as `static`) if it is
 * spelled differently. Both are needed: a program may depend on the type, as above, while many
 * property tests reject `void main`. When the type becomes `int`, each `return;` in the body of `f`
 * becomes `return 0;`. Variants are emitted only when `main` is defined.
 *
 * If `main` has statements, each of these gets a counterpart that keeps them:
 * `void f() { s } int main() { return 0; }` becomes `int main() { s return 0; }`. A statement of `main`
 * that uses `f` is dropped, and the ones before it go before the body of `f`, so
 * `main() { a; f(); b; }` becomes `main() { a; s b; }`. They are left out if the body of `f` ends in a
 * `return` and nothing goes before it, as they could not run.
 *
 * Every declaration of `main` is removed; every declaration and reference of `f` is renamed.
 * Remaining references to the old `main` are left as they are and now name `f`. The result is often
 * not standard C (`main` may get parameters it does not allow); property testing decides. CReduce
 * has no counterpart.
 */
class PromoteFunctionToMainTransformation(
  dialect: CdtDialect = CdtDialect.C,
) : AbstractCdtTransformation(dialect) {
  override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation> {
    val definitions = LinkedHashMap<IFunction, IASTFunctionDefinition>()
    for (declaration in translationUnit.declarations) {
      if (declaration is IASTFunctionDefinition) {
        (innermostDeclarator(declaration.declarator).name.resolveBinding() as? IFunction)
          ?.let { definitions.putIfAbsent(it, declaration) }
      }
    }
    val main = definitions.keys.firstOrNull { it.name == MAIN } ?: return ImmutableList.of()
    val mainRemovals = mainRemovals(translationUnit, main) ?: return ImmutableList.of()

    val transformations = ImmutableList.builder<Transformation>()
    for ((function, definition) in definitions) {
      if (function == main || function.name.isEmpty()) {
        continue
      }
      val declarations = translationUnit.getDeclarationsInAST(function).asList()
      val references = translationUnit.getReferences(function).asList()
      val referenceRenames = references.mapNotNull { replaceNode(it, MAIN) }
      val statementsOfMain =
        moveStatementsOfMain(definitions.getValue(main), definition, references)
      val sameType = declarations.mapNotNull { replaceNode(it, MAIN) }
      val changesType = declarations.any { replaceTypeAndNameWithIntMain(it) != null }
      val intType =
        declarations.mapNotNull { replaceTypeAndNameWithIntMain(it) ?: replaceNode(it, MAIN) } +
          returnZero(definition)

      for (declarationRewrites in if (changesType) {
        listOf(
          sameType,
          intType,
        )
      } else {
        listOf(sameType)
      }) {
        val outsideMain =
          (declarationRewrites + referenceRenames).filter { rename ->
            mainRemovals.none { it.overlaps(rename) }
          }
        for (kept in listOf(emptyList(), statementsOfMain).distinct()) {
          multiReplacementOrNull(toDisjointReplacements(mainRemovals + outsideMain + kept))?.let {
            transformations.add(it)
          }
        }
      }
    }
    return transformations.build()
  }

  /** Copies the statements of [main] that do not use the function of [definition] into its body. */
  private fun moveStatementsOfMain(
    main: IASTFunctionDefinition,
    definition: IASTFunctionDefinition,
    references: List<IASTNode>,
  ): List<SingleTextReplacement> {
    val body = definition.body as? IASTCompoundStatement ?: return emptyList()
    val bodyLocation = body.fileLocation ?: return emptyList()
    val statements = (main.body as? IASTCompoundStatement)?.statements?.asList().orEmpty()
    val usesFunction = { statement: IASTStatement ->
      references.any { reference ->
        generateSequence(reference) { it.parent }.any { it === statement }
      }
    }
    val firstUse = statements.indexOfFirst(usesFunction).coerceAtLeast(0)
    val before = statements.take(firstUse)
    val after =
      if (body.statements.lastOrNull() is IASTReturnStatement) {
        emptyList()
      } else {
        statements.drop(firstUse).filterNot(usesFunction)
      }
    return listOf(
      before to bodyLocation.nodeOffset + 1,
      after to bodyLocation.nodeEnd - 1,
    ).filter { it.first.isNotEmpty() }
      .map { (moved, offset) ->
        SingleTextReplacement(
          offset = offset,
          length = 0,
          replacement = moved.joinToString(" ", prefix = " ", postfix = " ") { it.rawSignature },
        )
      }
  }

  /**
   * Replaces the return type and the [name] of a declared function with `int main`. Returns null if
   * the type is `int` already, or if it cannot be replaced on its own: another declarator shares it,
   * or a part of it follows the name, as in `int (*f(void))(int)`.
   */
  private fun replaceTypeAndNameWithIntMain(name: IASTName): SingleTextReplacement? {
    val declarator = name.parent as? IASTDeclarator ?: return null
    val owner = declarator.parent
    val specifier =
      when {
        owner is IASTFunctionDefinition -> owner.declSpecifier
        owner is IASTSimpleDeclaration && owner.declarators.size == 1 -> owner.declSpecifier
        else -> return null
      }
    if (declarator.pointerOperators.isEmpty() && specifier.rawSignature.trim() in INT_SPELLINGS) {
      return null
    }
    val start = owner.fileLocation?.nodeOffset ?: return null
    val end = name.fileLocation?.nodeEnd ?: return null
    return SingleTextReplacement(
      offset = start,
      length = end - start,
      replacement = "int $MAIN",
    )
  }

  private fun returnZero(definition: IASTFunctionDefinition): List<SingleTextReplacement> {
    val replacements = ArrayList<SingleTextReplacement>()
    definition.body?.forEachStatement {
      if (it is IASTReturnStatement && it.returnValue == null) {
        replaceNode(it, "return 0;")?.let(replacements::add)
      }
    }
    return replacements
  }

  /** Deletions of every declaration of [main], or null if one of them cannot be located. */
  private fun mainRemovals(
    translationUnit: IASTTranslationUnit,
    main: IFunction,
  ): List<SingleTextReplacement>? {
    val removals = ArrayList<SingleTextReplacement>()
    for (name in translationUnit.getDeclarationsInAST(main)) {
      val removal =
        when (val owner = declarationOwner(name)) {
          is IASTFunctionDefinition -> deleteNode(owner)
          is IASTSimpleDeclaration -> {
            val index = owner.declarators.indexOfFirst { innermostDeclarator(it).name == name }
            if (index < 0) null else removeDeclaratorAt(owner, index)
          }
          else -> null
        } ?: return null
      removals.add(removal)
    }
    return removals
  }

  private fun declarationOwner(node: IASTNode): IASTNode? {
    var current: IASTNode? = node.parent
    while (
      current != null && current !is IASTFunctionDefinition && current !is IASTSimpleDeclaration
    ) {
      current = current.parent
    }
    return current
  }

  private fun SingleTextReplacement.overlaps(other: SingleTextReplacement): Boolean =
    offset < other.offset + other.length && other.offset < offset + length

  companion object {
    private const val MAIN = "main"

    /** The empty spelling is C's implicit `int`. */
    private val INT_SPELLINGS = setOf("", "int")
  }
}
