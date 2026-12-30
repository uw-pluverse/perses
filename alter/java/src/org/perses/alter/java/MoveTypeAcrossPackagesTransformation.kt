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
import com.google.common.collect.ImmutableMap
import org.eclipse.jdt.core.dom.ASTVisitor
import org.eclipse.jdt.core.dom.AbstractTypeDeclaration
import org.eclipse.jdt.core.dom.CompilationUnit
import org.eclipse.jdt.core.dom.ITypeBinding
import org.eclipse.jdt.core.dom.ImportDeclaration
import org.eclipse.jdt.core.dom.Modifier
import org.eclipse.jdt.core.dom.QualifiedName
import org.eclipse.jdt.core.dom.SimpleName
import org.perses.alter.CrossFileEdit
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation
import org.perses.program.AbstractReductionFile

/**
 * The **cross-package** counterpart of [MoveTypeToReferencingFileTransformation]: it collapses two
 * files in *different* packages into one by moving a `public` type into the single other file that
 * references it. The same-package pass deliberately handles only *non-public, same-package* types,
 * because same-package name resolution is location-independent and a public type's file name must
 * match it. But the common multi-file shape is exactly the opposite -- a `public` type referenced from
 * another package (so it *must* be public) -- which nothing else collapses. This is what lets, e.g.,
 * `class A { SessionFactory a; ... a.openSession() ... }` in one package and `public class
 * SessionFactory {...}` in another reduce toward a single file.
 *
 * The move is only sound when the type is referenced from **exactly one other file**: moving the type
 * changes its package, so any reference from a *third* file (in yet another package, or the old one)
 * would break. Within that guard the variant:
 * - appends the type's (re-serialized) text to the referencing file, **dropping its `public`
 *   modifier** (it is now a same-file, package-private type, so cross-package visibility is no longer
 *   needed and the public-class-per-file rule is not violated);
 * - **removes the referencing file's now-dead single-type import** of the moved type (after the move
 *   that import names a type its old package no longer contains -- a hard `package ... does not exist`
 *   error, not a mere warning, so it must go); and
 * - clears the source file so the file-deletion reducer drops it.
 *
 * Per the porting guidelines collection is liberal -- the moved text is re-serialized from the AST and
 * a type that still references other members of its old package may not compile after the move;
 * property testing filters such variants. Multi-type collapses (a target that references two such
 * types) are reached by applying the pass across fixpoint iterations: once the first type moves into
 * the target file, the second is left referenced by a single file and becomes movable in turn.
 */
class MoveTypeAcrossPackagesTransformation : AbstractCrossFileJdtTransformation() {
  override fun collectEdits(
    compilationUnits: Map<AbstractReductionFile<*, *>, CompilationUnit>,
  ): ImmutableList<CrossFileEdit> {
    // Source candidates: a file whose only top-level type is a public class/interface/enum (public
    // because it is meant to be referenced across packages; non-public same-package moves are
    // MoveTypeToReferencingFileTransformation's job).
    val singleTypeFiles = LinkedHashMap<AbstractReductionFile<*, *>, TypeSite>()
    compilationUnits.forEach { (file, compilationUnit) ->
      val only =
        compilationUnit.types().filterIsInstance<AbstractTypeDeclaration>().singleOrNull()
          ?: return@forEach
      val binding = only.resolveBinding() ?: return@forEach
      if (Modifier.isPublic(only.modifiers)) {
        singleTypeFiles[file] = TypeSite(file, only, binding, compilationUnit)
      }
    }
    if (singleTypeFiles.isEmpty()) {
      return ImmutableList.of()
    }

    // For each candidate type key, every file that references it (type references), in file order.
    val referencingFilesByKey = HashMap<String, LinkedHashSet<AbstractReductionFile<*, *>>>()
    val candidateKeys = singleTypeFiles.values.mapTo(HashSet()) { it.binding.typeDeclaration.key }
    compilationUnits.forEach { (file, compilationUnit) ->
      compilationUnit.accept(
        object : ASTVisitor() {
          override fun visit(node: SimpleName): Boolean {
            record(file, node.resolveBinding())
            return super.visit(node)
          }

          override fun visit(node: QualifiedName): Boolean {
            record(file, node.resolveBinding())
            return super.visit(node)
          }

          private fun record(
            file: AbstractReductionFile<*, *>,
            binding: Any?,
          ) {
            val key = (binding as? ITypeBinding)?.typeDeclaration?.key ?: return
            if (key in candidateKeys) {
              referencingFilesByKey.getOrPut(key) { LinkedHashSet() }.add(file)
            }
          }
        },
      )
    }

    val edits = ImmutableList.builder<CrossFileEdit>()
    for (source in singleTypeFiles.values) {
      // The move is sound only with a single referencing file other than the source itself, in a
      // different package (a same-package single referencer is the same-package pass's job).
      val target =
        (referencingFilesByKey[source.binding.typeDeclaration.key] ?: emptySet())
          .filter { it !== source.file }
          .singleOrNull()
          ?: continue
      if (samePackage(source.compilationUnit, compilationUnits.getValue(target))) {
        continue
      }
      edits.add(buildVariant(source, target, compilationUnits.getValue(target)))
    }
    return edits.build()
  }

  /**
   * Moves [source]'s type into [target]: appends the type's text (re-serialized, with its `public`
   * modifier dropped) at the end of the target, fixes the target's imports of the moved type (delete a
   * now-dead single-type import; repoint a static member import to the type's new package), and clears
   * the source file.
   */
  private fun buildVariant(
    source: TypeSite,
    target: AbstractReductionFile<*, *>,
    targetUnit: CompilationUnit,
  ): CrossFileEdit {
    val typeText = dropPublicModifier(source.node.toString().trimEnd())
    val importEdits =
      importEdits(
        targetUnit,
        source.binding.qualifiedName,
        packageName(source.compilationUnit),
        packageName(targetUnit),
      )

    val editsByFile = ImmutableMap.builder<AbstractReductionFile<*, *>, Transformation>()
    editsByFile.put(
      target,
      SourceComputedEdit { src ->
        val replacements = ArrayList(importEdits)
        replacements.add(
          SingleTextReplacement(offset = src.length, length = 0, replacement = "\n$typeText\n"),
        )
        JdtEdits.toDisjoint(replacements)
      },
    )
    editsByFile.put(
      source.file,
      SourceComputedEdit { src -> listOf(SingleTextReplacement(offset = 0, length = src.length)) },
    )
    return CrossFileEdit(editsByFile.build())
  }

  /**
   * Edits to [targetUnit]'s imports that reference the moved type [qualifiedTypeName] (`P.T`), which is
   * moving from package [sourcePackage] (`P`) into [targetPackage] (`Q`):
   * - a **non-static single-type** import of `P.T` is **deleted** (the type is now in the same file);
   * - a **static** member/on-demand import whose name is `P.T` or `P.T.member` is **repointed** by
   *   rewriting its `P.` package prefix to `Q.` (the member now lives in `Q.T`).
   *
   * A static rewrite is skipped when either package is the default (unnamed) package, since an import
   * cannot name it.
   */
  private fun importEdits(
    targetUnit: CompilationUnit,
    qualifiedTypeName: String,
    sourcePackage: String,
    targetPackage: String,
  ): List<SingleTextReplacement> {
    val edits = ArrayList<SingleTextReplacement>()
    for (import in targetUnit.imports().filterIsInstance<ImportDeclaration>()) {
      if (import.startPosition < 0) {
        continue
      }
      val name = import.name.fullyQualifiedName
      val referencesMovedType = name == qualifiedTypeName || name.startsWith("$qualifiedTypeName.")
      if (!referencesMovedType) {
        continue
      }
      if (!import.isStatic && !import.isOnDemand && name == qualifiedTypeName) {
        // Dead single-type import: the type now lives in this file.
        edits.add(SingleTextReplacement(offset = import.startPosition, length = import.length))
      } else if (import.isStatic && sourcePackage.isNotEmpty() && targetPackage.isNotEmpty()) {
        // Repoint a static import (`import static P.T.member;`) to the type's new package `Q`.
        val newName = targetPackage + name.removePrefix(sourcePackage)
        edits.add(
          SingleTextReplacement(
            offset = import.name.startPosition,
            length = import.name.length,
            replacement = newName,
          ),
        )
      }
    }
    return edits
  }

  /** Drops a leading `public` modifier (after any annotations) from a serialized type declaration. */
  private fun dropPublicModifier(typeText: String): String =
    typeText.replaceFirst(Regex("^((?:@\\w+\\s+)*)public\\s+"), "$1")

  private fun samePackage(
    a: CompilationUnit,
    b: CompilationUnit,
  ): Boolean = packageName(a) == packageName(b)

  private fun packageName(compilationUnit: CompilationUnit): String =
    compilationUnit.getPackage()?.name?.fullyQualifiedName ?: ""

  /** The sole top-level type of a file, with its binding and enclosing compilation unit. */
  private class TypeSite(
    val file: AbstractReductionFile<*, *>,
    val node: AbstractTypeDeclaration,
    val binding: ITypeBinding,
    val compilationUnit: CompilationUnit,
  )
}
