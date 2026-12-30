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
class MoveTypeAcrossPackagesTransformationTest {
  private val tempDir: Path = FileSystemUtil.createTempDirForObject(this)
  private val transformation = MoveTypeAcrossPackagesTransformation()

  @OptIn(ExperimentalPathApi::class)
  @After
  fun teardown() {
    tempDir.deleteRecursively()
  }

  @Test
  fun testMovesAPublicTypeIntoItsSoleCrossPackageReferencerDroppingPublicAndTheDeadImport() {
    // The nullaway-176 shape: a public type in package q referenced (via a type import) from one file
    // in package p. MoveTypeToReferencingFile can't touch it (public, different package); this can.
    val helper = sourceFile("Helper.java")
    val user = sourceFile("User.java")
    val variants =
      transformation.transform(
        contentsOf(
          helper to
            """
            package q;
            public class Helper {}
            """.trimIndent(),
          user to
            """
            package p;
            import q.Helper;
            class User { Helper h; }
            """.trimIndent(),
        ),
      )

    assertThat(variants).hasSize(1)
    val variant = variants.single()
    // Helper's file is emptied (the deletion reducer drops it next)...
    assertThat(variant[helper]!!.trim()).isEmpty()
    // ...Helper now lives in User's file as a package-private type (public dropped)...
    assertThat(variant[user]).contains("class Helper")
    assertThat(variant[user]).doesNotContain("public class Helper")
    // ...and the now-dead `import q.Helper;` is removed.
    assertThat(variant[user]).doesNotContain("import q.Helper")
  }

  @Test
  fun testRepointsAStaticMemberImportToTheTypesNewPackage() {
    // The nullaway-347 shape: the referencer reaches the moved type only through a static member
    // import; moving the type must repoint that import to the type's new package.
    val util = sourceFile("Util.java")
    val caller = sourceFile("Caller.java")
    val variants =
      transformation.transform(
        contentsOf(
          util to
            """
            package q;
            public class Util { static boolean flag() { throw null; } }
            """.trimIndent(),
          caller to
            """
            package p;
            import static q.Util.flag;
            class Caller { { assert flag(); } }
            """.trimIndent(),
        ),
      )

    assertThat(variants).hasSize(1)
    val variant = variants.single()
    assertThat(variant[util]!!.trim()).isEmpty()
    assertThat(variant[caller]).contains("class Util")
    // The static import is repointed from package q to package p (the type's new home).
    assertThat(variant[caller]).contains("import static p.Util.flag")
    assertThat(variant[caller]).doesNotContain("import static q.Util.flag")
  }

  @Test
  fun testDoesNotMoveWithinTheSamePackage() {
    // A same-package move is MoveTypeToReferencingFileTransformation's job, not this one.
    val helper = sourceFile("Helper.java")
    val user = sourceFile("User.java")
    val variants =
      transformation.transform(
        contentsOf(
          helper to
            """
            package p;
            public class Helper {}
            """.trimIndent(),
          user to
            """
            package p;
            class User { Helper h; }
            """.trimIndent(),
        ),
      )

    assertThat(variants).isEmpty()
  }

  @Test
  fun testDoesNotMoveATypeReferencedByMoreThanOneOtherFile() {
    // Moving changes the type's package, breaking any second referencer -- so it must not move.
    val helper = sourceFile("Helper.java")
    val user1 = sourceFile("User1.java")
    val user2 = sourceFile("User2.java")
    val variants =
      transformation.transform(
        contentsOf(
          helper to
            """
            package q;
            public class Helper {}
            """.trimIndent(),
          user1 to
            """
            package p;
            import q.Helper;
            class User1 { Helper h; }
            """.trimIndent(),
          user2 to
            """
            package r;
            import q.Helper;
            class User2 { Helper h; }
            """.trimIndent(),
        ),
      )

    assertThat(variants).isEmpty()
  }

  @Test
  fun testDoesNotMoveANonPublicType() {
    // A non-public type cannot be referenced cross-package anyway; left to the same-package pass.
    val helper = sourceFile("Helper.java")
    val user = sourceFile("User.java")
    val variants =
      transformation.transform(
        contentsOf(
          helper to
            """
            package q;
            class Helper {}
            """.trimIndent(),
          user to
            """
            package p;
            import q.Helper;
            class User { Helper h; }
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
