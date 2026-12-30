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
class RemoveMethodParameterAcrossFilesTransformationTest {
  private val tempDir: Path = FileSystemUtil.createTempDirForObject(this)
  private val transformation = RemoveMethodParameterAcrossFilesTransformation()

  @OptIn(ExperimentalPathApi::class)
  @After
  fun teardown() {
    tempDir.deleteRecursively()
  }

  @Test
  fun testDropsParameterAndArgumentWhenDeclarationAndCallAreInDifferentFiles() {
    // This is the cf3022 shape: wrapList is declared in the base file but only ever called from the
    // subclass file. The per-file pass cannot coordinate them; the cross-file pass must.
    val base = sourceFile("Base.java")
    val sub = sourceFile("Sub.java")
    val variants =
      transformation.transform(
        contentsOf(
          base to
            """
            class Base {
              void wrapList(Base a, Base b, Base c) {}
            }
            """.trimIndent(),
          sub to
            """
            class Sub extends Base {
              { wrapList(null, null, null); }
            }
            """.trimIndent(),
        ),
      )

    // One variant per parameter (3), each dropping the declaration parameter and the matching
    // argument across both files together.
    assertThat(variants).hasSize(3)

    // The variant for the last parameter drops `c`/the 3rd argument from both files at once.
    val droppingLast =
      variants.single {
        it[base]!!.contains("Base a, Base b)") && it[sub]!!.contains("wrapList(null, null)")
      }
    assertThat(droppingLast[base]).doesNotContain("Base c")
    assertThat(droppingLast[sub]).doesNotContain("null, null, null")
  }

  @Test
  fun testDropsParameterAcrossAnOverrideFamilySpanningFiles() {
    val base = sourceFile("Base.java")
    val sub = sourceFile("Sub.java")
    val caller = sourceFile("Caller.java")
    val variants =
      transformation.transform(
        contentsOf(
          base to
            """
            class Base {
              void foo(Base a) {}
            }
            """.trimIndent(),
          sub to
            """
            class Sub extends Base {
              @Override
              void foo(Base a) {}
            }
            """.trimIndent(),
          caller to
            """
            class Caller {
              void run(Sub s) { s.foo(null); }
            }
            """.trimIndent(),
        ),
      )

    // foo + its override are one family; dropping the only parameter removes it from both
    // declarations and the cross-file call site in one edit.
    assertThat(variants).hasSize(1)
    val variant = variants.single()
    assertThat(variant[base]).contains("foo()")
    assertThat(variant[sub]).contains("foo()")
    assertThat(variant[caller]).contains("s.foo()")
  }

  @Test
  fun testLeavesPurelySingleFileCasesToThePerFilePass() {
    // Declaration and the only call site are in the same file -- nothing for the cross-file pass.
    val a = sourceFile("A.java")
    val variants =
      transformation.transform(
        contentsOf(
          a to
            """
            class A {
              void foo(A x) {}
              { foo(null); }
            }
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
