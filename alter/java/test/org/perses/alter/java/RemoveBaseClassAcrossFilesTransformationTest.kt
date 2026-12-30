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
class RemoveBaseClassAcrossFilesTransformationTest {
  private val tempDir: Path = FileSystemUtil.createTempDirForObject(this)
  private val transformation = RemoveBaseClassAcrossFilesTransformation()

  @OptIn(ExperimentalPathApi::class)
  @After
  fun teardown() {
    tempDir.deleteRecursively()
  }

  @Test
  fun testAbsorbsBaseIntoSubclassAndRemovesBaseAcrossFiles() {
    // The cf3022 shape: a method declared in the base file but used from the subclass file. Flattening
    // it makes the subclass self-contained so the base (and its file) can later be dropped.
    val base = sourceFile("Base.java")
    val sub = sourceFile("Sub.java")
    val variants =
      transformation.transform(
        contentsOf(
          base to
            """
            class Base {
              void wrapList(Base c) {}
            }
            """.trimIndent(),
          sub to
            """
            class Sub extends Base {
              { wrapList(null); }
            }
            """.trimIndent(),
        ),
      )

    assertThat(variants).hasSize(1)
    val variant = variants.single()
    // The base declaration is gone from its file...
    assertThat(variant[base]).doesNotContain("class Base")
    // ...the subclass no longer extends it...
    assertThat(variant[sub]).doesNotContain("extends Base")
    // ...and it absorbed the base's member, so its own call still resolves locally.
    assertThat(variant[sub]).contains("wrapList(Base c)")
    assertThat(variant[sub]).contains("wrapList(null)")
  }

  @Test
  fun testFlattensEverySubclassOfTheBase() {
    val base = sourceFile("Base.java")
    val first = sourceFile("First.java")
    val second = sourceFile("Second.java")
    val variants =
      transformation.transform(
        contentsOf(
          base to
            """
            class Base {
              int field;
            }
            """.trimIndent(),
          first to
            """
            class First extends Base {}
            """.trimIndent(),
          second to
            """
            class Second extends Base {}
            """.trimIndent(),
        ),
      )

    // One variant absorbs the base into both subclasses and removes it.
    assertThat(variants).hasSize(1)
    val variant = variants.single()
    assertThat(variant[base]).doesNotContain("class Base")
    assertThat(variant[first]).doesNotContain("extends Base")
    assertThat(variant[first]).contains("int field")
    assertThat(variant[second]).doesNotContain("extends Base")
    assertThat(variant[second]).contains("int field")
  }

  @Test
  fun testNoVariantWhenNoBaseIsDeclaredInTheSet() {
    // Sub extends a class that is not part of the set -> nothing to absorb or remove.
    val a = sourceFile("A.java")
    val variants =
      transformation.transform(
        contentsOf(
          a to
            """
            class A extends java.util.ArrayList {}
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
