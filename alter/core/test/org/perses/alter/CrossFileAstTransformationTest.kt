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
package org.perses.alter

import com.google.common.collect.ImmutableList
import com.google.common.collect.ImmutableMap
import com.google.common.truth.Truth.assertThat
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import org.perses.grammar.c.LanguageC
import org.perses.program.AbstractReductionFile
import org.perses.program.SourceFile
import org.perses.util.FileSystemUtil
import java.nio.file.Path
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.deleteRecursively

@RunWith(JUnit4::class)
class CrossFileAstTransformationTest {
  private val tempDir: Path = FileSystemUtil.createTempDirForObject(this)
  private val fileA = sourceFile("a.c")
  private val fileB = sourceFile("b.c")
  private val fileC = sourceFile("c.c")

  @OptIn(ExperimentalPathApi::class)
  @After
  fun teardown() {
    tempDir.deleteRecursively()
  }

  @Test
  fun testCrossFileEditAppliesPerFileEditsAndCarriesUneditedFiles() {
    val edit =
      CrossFileEdit(
        ImmutableMap.of(fileA, SingleTextReplacement(offset = 0, length = 3, replacement = "X")),
      )
    val result = edit.applyOn(contentsOf(fileA to "foobar", fileB to "baz"))
    assertThat(result[fileA]).isEqualTo("Xbar")
    assertThat(result[fileB]).isEqualTo("baz")
  }

  @Test
  fun testTemplateParsesAllFilesAndEmitsOneCrossFileVariant() {
    val variants =
      RemoveFirstMarkerEverywhere().transform(
        contentsOf(fileA to "keep MARK end", fileB to "MARK only", fileC to "no marker"),
      )
    assertThat(variants).hasSize(1)
    // The single edit removes the first MARK from every file that has one; files without it are
    // carried through unchanged -- a genuine whole-set edit.
    val variant = variants.single()
    assertThat(variant[fileA]).isEqualTo("keep  end")
    assertThat(variant[fileB]).isEqualTo(" only")
    assertThat(variant[fileC]).isEqualTo("no marker")
  }

  private fun sourceFile(name: String): SourceFile =
    SourceFile(FileSystemUtil.createDirsAndWriteText(tempDir.resolve(name), "seed"), LanguageC)

  private fun contentsOf(
    vararg entries: Pair<AbstractReductionFile<*, *>, String>,
  ): ImmutableMap<AbstractReductionFile<*, *>, String> {
    val builder = ImmutableMap.builder<AbstractReductionFile<*, *>, String>()
    entries.forEach { (file, content) -> builder.put(file, content) }
    return builder.build()
  }

  /**
   * A trivial cross-file transformation whose "AST" is the raw source: it removes the first `MARK`
   * from every file that contains one, in a single whole-set edit.
   */
  private class RemoveFirstMarkerEverywhere : AbstractCrossFileAstTransformation<String>() {
    override fun parseAll(
      fileContents: ImmutableMap<AbstractReductionFile<*, *>, String>,
    ): Map<AbstractReductionFile<*, *>, String> = fileContents

    override fun collectEdits(
      treesByFile: Map<AbstractReductionFile<*, *>, String>,
    ): ImmutableList<CrossFileEdit> {
      val edits = ImmutableMap.builder<AbstractReductionFile<*, *>, Transformation>()
      treesByFile.forEach { (file, source) ->
        val index = source.indexOf("MARK")
        if (index >= 0) {
          edits.put(file, SingleTextReplacement(offset = index, length = "MARK".length))
        }
      }
      val built = edits.build()
      return if (built.isEmpty()) {
        ImmutableList.of()
      } else {
        ImmutableList.of(CrossFileEdit(built))
      }
    }
  }
}
