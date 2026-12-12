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
package org.perses.astra.java

import com.google.common.collect.ImmutableMap
import com.google.common.truth.Truth.assertThat
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import org.perses.grammar.java.LanguageJava
import org.perses.program.AbstractReductionFile
import org.perses.program.SourceFile
import org.perses.util.FileSystemUtil
import java.nio.file.Path
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.deleteRecursively

@RunWith(JUnit4::class)
class RemoveTypeParameterAcrossFilesTransformationTest {
  private val tempDir: Path = FileSystemUtil.createTempDirForObject(this)
  private val transformation = RemoveTypeParameterAcrossFilesTransformation()

  @OptIn(ExperimentalPathApi::class)
  @After
  fun teardown() {
    tempDir.deleteRecursively()
  }

  @Test
  fun testDropsTypeParameterAndArgumentWhenDeclarationAndUseAreInDifferentFiles() {
    // The cf3021 shape: Box is declared in one file but only instantiated from another. The per-file
    // pass cannot coordinate the declaration's `<...>` with the cross-file use's `<...>`; this must.
    val box = sourceFile("Box.java")
    val use = sourceFile("Use.java")
    val variants =
      transformation.transform(
        contentsOf(
          box to
            """
            class Box<A, B> {}
            """.trimIndent(),
          use to
            """
            class Use { { new Box<Use, Use>() {}; } }
            """.trimIndent(),
        ),
      )

    // One variant per type parameter (2), each dropping the declaration parameter and the matching
    // type argument across both files together.
    assertThat(variants).hasSize(2)

    // The variant for the first parameter drops `A`/the 1st type argument from both files at once.
    val droppingFirst =
      variants.single {
        it[box]!!.contains("class Box<B>") && it[use]!!.contains("new Box<Use>")
      }
    assertThat(droppingFirst[box]).doesNotContain("Box<A, B>")
    assertThat(droppingFirst[use]).doesNotContain("Box<Use, Use>")
  }

  @Test
  fun testLeavesPurelySingleFileCasesToThePerFilePass() {
    // Declaration and the only use are in the same file -- nothing for the cross-file pass.
    val a = sourceFile("A.java")
    val variants =
      transformation.transform(
        contentsOf(
          a to
            """
            class A { Box<A> b; }
            class Box<T> {}
            """.trimIndent(),
        ),
      )

    assertThat(variants).isEmpty()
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
}
