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
import org.eclipse.jdt.core.dom.Modifier
import org.eclipse.jdt.core.dom.QualifiedName
import org.eclipse.jdt.core.dom.SimpleName
import org.perses.alter.CrossFileEdit
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation
import org.perses.program.AbstractReductionFile

/**
 * Collapses two files into one by **moving a file's sole top-level type into another file that
 * references it**, emptying the source file so the file-deletion reducer can drop it. This is the
 * non-inheritance counterpart of [RemoveBaseClassAcrossFilesTransformation]: there the dependency is
 * `extends`; here it is any reference (a `new T<...>()`, a field/parameter of type `T`, a `T.foo`
 * access, ...), which the base-class pass does not handle. It is what lets, e.g., a `class A { ... new
 * Helper<...>() {} ... }` in one file and a `class Helper<...> {}` in another reduce to a single file.
 *
 * For a source file whose **only** top-level type `T` is referenced by at least one other file in the
 * same package, one variant inserts `T`'s declaration at the end of the first such referencing file
 * and clears the source file entirely. Because `T` is that file's only type, clearing it removes its
 * package declaration and imports too, so the variant is a net reduction (and leaves an empty file the
 * deletion reducer then removes). Same-package resolution does not depend on which file holds `T`, so
 * any remaining references in still-other files keep resolving.
 *
 * Constraints kept deliberately tight to avoid certainly-broken variants (the move is whole-type and
 * verbatim, so a too-liberal move would just churn): only a single-top-level-type source file, only a
 * same-package target, and not a `public` type (whose file name must match it). Within those, per the
 * porting guidelines collection is liberal -- the moved text is re-serialized from the AST and lost
 * imports may make the result uncompilable; property testing filters such variants. `T`'s text is
 * appended to the target as a new top-level type, so it does not need to be the target's only type.
 */
class MoveTypeToReferencingFileTransformation : AbstractCrossFileJdtTransformation() {
  override fun collectEdits(
    compilationUnits: Map<AbstractReductionFile<*, *>, CompilationUnit>,
  ): ImmutableList<CrossFileEdit> {
    // Source candidates: a file whose only top-level type is a non-public class/interface.
    val singleTypeFiles = LinkedHashMap<AbstractReductionFile<*, *>, TypeSite>()
    compilationUnits.forEach { (file, compilationUnit) ->
      val topLevel = compilationUnit.types().filterIsInstance<AbstractTypeDeclaration>()
      val only = topLevel.singleOrNull() ?: return@forEach
      val binding = only.resolveBinding() ?: return@forEach
      if (!Modifier.isPublic(only.modifiers)) {
        singleTypeFiles[file] = TypeSite(file, only, binding, compilationUnit)
      }
    }
    if (singleTypeFiles.isEmpty()) {
      return ImmutableList.of()
    }

    // For each candidate type key, the other files that reference it, in file order.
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
      val target =
        referencingFilesByKey[source.binding.typeDeclaration.key]
          ?.firstOrNull {
            it !== source.file &&
              samePackage(source.compilationUnit, compilationUnits.getValue(it))
          }
          ?: continue
      edits.add(buildVariant(source, target))
    }
    return edits.build()
  }

  /**
   * Moves [source]'s type into [target]: appends the type's (re-serialized) text as a new top-level
   * declaration at the end of the target file, and clears the source file. Both offsets (the target's
   * end, the source's full extent) are resolved against each file's source at apply time.
   */
  private fun buildVariant(
    source: TypeSite,
    target: AbstractReductionFile<*, *>,
  ): CrossFileEdit {
    val typeText = source.node.toString().trimEnd()
    val editsByFile = ImmutableMap.builder<AbstractReductionFile<*, *>, Transformation>()
    editsByFile.put(
      target,
      SourceComputedEdit { src ->
        listOf(
          SingleTextReplacement(offset = src.length, length = 0, replacement = "\n$typeText\n"),
        )
      },
    )
    editsByFile.put(
      source.file,
      SourceComputedEdit { src -> listOf(SingleTextReplacement(offset = 0, length = src.length)) },
    )
    return CrossFileEdit(editsByFile.build())
  }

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
