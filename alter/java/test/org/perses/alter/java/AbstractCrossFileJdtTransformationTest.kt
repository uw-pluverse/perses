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
import com.google.common.truth.Truth.assertThat
import org.eclipse.jdt.core.dom.ASTVisitor
import org.eclipse.jdt.core.dom.CompilationUnit
import org.eclipse.jdt.core.dom.IMethodBinding
import org.eclipse.jdt.core.dom.MethodDeclaration
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import org.perses.alter.CrossFileEdit
import org.perses.alter.SingleTextReplacement
import org.perses.alter.Transformation
import org.perses.grammar.java.LanguageJava
import org.perses.program.AbstractReductionFile
import org.perses.program.SourceFile
import org.perses.util.FileSystemUtil
import java.nio.file.Path
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.deleteRecursively

@RunWith(JUnit4::class)
class AbstractCrossFileJdtTransformationTest {
  private val tempDir: Path = FileSystemUtil.createTempDirForObject(this)
  private val base = sourceFile("Base.java")
  private val derived = sourceFile("Derived.java")

  @OptIn(ExperimentalPathApi::class)
  @After
  fun teardown() {
    tempDir.deleteRecursively()
  }

  @Test
  fun testParsesWholeSetTogetherAndResolvesOverridesAcrossFiles() {
    val variants =
      RemoveCrossFileOverridesProbe.transform(
        contentsOf(
          base to
            """
            public class Base {
              void foo() {}
            }
            """.trimIndent(),
          derived to
            """
            public class Derived extends Base {
              void foo() {}
            }
            """.trimIndent(),
        ),
      )

    // The probe removes a method only when binding resolution links it to a method it overrides in
    // *another* file. So a non-empty edit here proves createASTs resolved `Derived`'s superclass to
    // `Base` across files (otherwise the superclass would be Object and nothing would be removed).
    assertThat(variants).hasSize(1)
    val variant = variants.single()
    // The override is gone from Derived; the base declaration in the other file is untouched.
    assertThat(variant[derived]).doesNotContain("void foo")
    assertThat(variant[base]).contains("void foo")
  }

  private fun sourceFile(name: String): SourceFile =
    SourceFile(FileSystemUtil.createDirsAndWriteText(tempDir.resolve(name), "seed"), LanguageJava)

  private fun contentsOf(
    vararg entries: Pair<AbstractReductionFile<*, *>, String>,
  ): ImmutableMap<AbstractReductionFile<*, *>, String> {
    val builder = ImmutableMap.builder<AbstractReductionFile<*, *>, String>()
    entries.forEach { (file, content) -> builder.put(file, content) }
    return builder.build()
  }

  /**
   * Removes every method that, by resolved bindings, overrides a method declared in a superclass
   * found elsewhere in the set -- a probe that only fires when cross-file resolution works.
   */
  private object RemoveCrossFileOverridesProbe : AbstractCrossFileJdtTransformation() {
    override fun collectEdits(
      compilationUnits: Map<AbstractReductionFile<*, *>, CompilationUnit>,
    ): ImmutableList<CrossFileEdit> {
      val edits = ImmutableMap.builder<AbstractReductionFile<*, *>, Transformation>()
      compilationUnits.forEach { (file, compilationUnit) ->
        val replacement = firstOverrideRemoval(compilationUnit)
        if (replacement != null) {
          edits.put(file, replacement)
        }
      }
      val built = edits.build()
      return if (built.isEmpty()) ImmutableList.of() else ImmutableList.of(CrossFileEdit(built))
    }

    private fun firstOverrideRemoval(compilationUnit: CompilationUnit): Transformation? {
      var removal: SingleTextReplacement? = null
      compilationUnit.accept(
        object : ASTVisitor() {
          override fun visit(node: MethodDeclaration): Boolean {
            val binding = node.resolveBinding()
            if (removal == null && binding != null && overridesAcrossSet(binding)) {
              removal = SingleTextReplacement(offset = node.startPosition, length = node.length)
            }
            return super.visit(node)
          }
        },
      )
      return removal
    }

    private fun overridesAcrossSet(method: IMethodBinding): Boolean {
      var superClass = method.declaringClass?.superclass
      while (superClass != null) {
        if (superClass.declaredMethods.any { method.overrides(it) }) {
          return true
        }
        superClass = superClass.superclass
      }
      return false
    }
  }
}
