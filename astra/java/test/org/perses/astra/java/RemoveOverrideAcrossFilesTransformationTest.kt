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
class RemoveOverrideAcrossFilesTransformationTest {
  private val tempDir: Path = FileSystemUtil.createTempDirForObject(this)
  private val transformation = RemoveOverrideAcrossFilesTransformation()

  @OptIn(ExperimentalPathApi::class)
  @After
  fun teardown() {
    tempDir.deleteRecursively()
  }

  @Test
  fun testRemovesABaseMethodAndItsOverrideAcrossFiles() {
    val base = sourceFile("Base.java")
    val derived = sourceFile("Derived.java")
    val variants =
      transformation.transform(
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
              @Override
              void foo() {}
            }
            """.trimIndent(),
        ),
      )

    assertThat(variants).hasSize(1)
    val variant = variants.single()
    // The whole override family is gone in one edit -- both files change together.
    assertThat(variant[base]).doesNotContain("foo")
    assertThat(variant[derived]).doesNotContain("foo")
  }

  @Test
  fun testRemovesAnOverrideFamilySpanningMultipleSubclasses() {
    val base = sourceFile("Base.java")
    val first = sourceFile("First.java")
    val second = sourceFile("Second.java")
    val variants =
      transformation.transform(
        contentsOf(
          base to
            """
            public class Base {
              void foo() {}
            }
            """.trimIndent(),
          first to
            """
            public class First extends Base {
              @Override
              void foo() {}
            }
            """.trimIndent(),
          second to
            """
            public class Second extends Base {
              @Override
              void foo() {}
            }
            """.trimIndent(),
        ),
      )

    // Base + both overrides are one connected family, so one variant removes all three at once.
    assertThat(variants).hasSize(1)
    val variant = variants.single()
    assertThat(variant[base]).doesNotContain("foo")
    assertThat(variant[first]).doesNotContain("foo")
    assertThat(variant[second]).doesNotContain("foo")
  }

  @Test
  fun testLeavesUnrelatedSameNamedMethodsAlone() {
    val a = sourceFile("A.java")
    val b = sourceFile("B.java")
    val variants =
      transformation.transform(
        contentsOf(
          // Same method name, but no inheritance between A and B -- not an override relationship.
          a to
            """
            public class A {
              void foo() {}
            }
            """.trimIndent(),
          b to
            """
            public class B {
              void foo() {}
            }
            """.trimIndent(),
        ),
      )

    assertThat(variants).isEmpty()
  }

  @Test
  fun testLeavesOverridesOfMethodsOutsideTheSetAlone() {
    val a = sourceFile("A.java")
    val variants =
      transformation.transform(
        contentsOf(
          // toString overrides Object.toString, which is not part of the set, so it stays.
          a to
            """
            public class A {
              @Override
              public String toString() { return "x"; }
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
