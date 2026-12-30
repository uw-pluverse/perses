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
class MoveTypeToReferencingFileTransformationTest {
  private val tempDir: Path = FileSystemUtil.createTempDirForObject(this)
  private val transformation = MoveTypeToReferencingFileTransformation()

  @OptIn(ExperimentalPathApi::class)
  @After
  fun teardown() {
    tempDir.deleteRecursively()
  }

  @Test
  fun testMovesAReferencedTypeIntoTheUsingFileAndEmptiesTheSource() {
    // The cf3021 shape: Helper is referenced by a `new Helper<...>(){}` in the other file, not via
    // `extends`, so RemoveBaseClass does not apply -- this pass moves it to collapse the two files.
    val helper = sourceFile("Helper.java")
    val user = sourceFile("User.java")
    val variants =
      transformation.transform(
        contentsOf(
          helper to
            """
            package p;
            class Helper<B> {}
            """.trimIndent(),
          user to
            """
            package p;
            class User { <A> void m() { new Helper<A>() {}; } }
            """.trimIndent(),
        ),
      )

    assertThat(variants).hasSize(1)
    val variant = variants.single()
    // Helper's file is emptied (the deletion reducer drops it next)...
    assertThat(variant[helper]!!.trim()).isEmpty()
    // ...and Helper now lives in the user's file, which still references it.
    assertThat(variant[user]).contains("class Helper")
    assertThat(variant[user]).contains("new Helper<A>")
  }

  @Test
  fun testDoesNotMoveAcrossPackages() {
    val helper = sourceFile("Helper.java")
    val user = sourceFile("User.java")
    val variants =
      transformation.transform(
        contentsOf(
          helper to
            """
            package p;
            class Helper<B> {}
            """.trimIndent(),
          user to
            """
            package q;
            class User { p.Helper<String> h; }
            """.trimIndent(),
        ),
      )

    assertThat(variants).isEmpty()
  }

  @Test
  fun testDoesNotMoveAPublicType() {
    // A public type's file name must match it, so moving it would not compile -- left alone.
    val helper = sourceFile("Helper.java")
    val user = sourceFile("User.java")
    val variants =
      transformation.transform(
        contentsOf(
          helper to
            """
            package p;
            public class Helper<B> {}
            """.trimIndent(),
          user to
            """
            package p;
            class User { Helper<String> h; }
            """.trimIndent(),
        ),
      )

    assertThat(variants).isEmpty()
  }

  @Test
  fun testNoVariantWhenNoOtherFileReferencesTheType() {
    val helper = sourceFile("Helper.java")
    val unrelated = sourceFile("Unrelated.java")
    val variants =
      transformation.transform(
        contentsOf(
          helper to
            """
            package p;
            class Helper<B> {}
            """.trimIndent(),
          unrelated to
            """
            package p;
            class Unrelated {}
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
