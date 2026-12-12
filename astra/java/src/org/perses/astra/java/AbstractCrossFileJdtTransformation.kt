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

import com.google.common.collect.ImmutableList
import com.google.common.collect.ImmutableMap
import org.eclipse.jdt.core.JavaCore
import org.eclipse.jdt.core.dom.AST
import org.eclipse.jdt.core.dom.ASTParser
import org.eclipse.jdt.core.dom.CompilationUnit
import org.eclipse.jdt.core.dom.FileASTRequestor
import org.perses.astra.AbstractCrossFileAstTransformation
import org.perses.astra.CrossFileEdit
import org.perses.program.AbstractReductionFile
import org.perses.util.FileSystemUtil
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.deleteRecursively

/**
 * The JDT-based (Java) base for *cross-file* astra transformations, the whole-set analogue of
 * [AbstractJdtTransformation]. It binds [AbstractCrossFileAstTransformation] to JDT's
 * [CompilationUnit] and parses the whole file set **together** via [ASTParser.createASTs], so name
 * and type bindings resolve **across** files: an override in one file links to the method it
 * overrides in another, a subclass to its superclass, etc. Subclasses implement [collectEdits] to do
 * the cross-file AST analysis and emit edits spanning several files.
 *
 * Bindings are requested with recovery enabled, so resolution degrades gracefully on the
 * dependency-incomplete, partially-broken inputs reduction produces (a transformation then sees
 * `null` bindings and, per the porting guidelines, skips rather than mis-edits).
 */
abstract class AbstractCrossFileJdtTransformation :
  AbstractCrossFileAstTransformation<CompilationUnit>() {
  // Re-declared only to give subclasses the conventional `compilationUnits` parameter name.
  @Suppress("PARAMETER_NAME_CHANGED_ON_OVERRIDE")
  protected abstract override fun collectEdits(
    compilationUnits: Map<AbstractReductionFile<*, *>, CompilationUnit>,
  ): ImmutableList<CrossFileEdit>

  @OptIn(ExperimentalPathApi::class)
  final override fun parseAll(
    fileContents: ImmutableMap<AbstractReductionFile<*, *>, String>,
  ): Map<AbstractReductionFile<*, *>, CompilationUnit> {
    // createASTs reads from file paths, so materialize the current candidate content into a fresh
    // temp directory and parse the whole set together. Each file keeps its base name (which, for
    // valid Java, matches its public type), so the directory doubles as the sourcepath that lets
    // cross-file references resolve.
    val tempDir = FileSystemUtil.createTempDirForObject(this)
    try {
      val fileByBaseName = HashMap<String, AbstractReductionFile<*, *>>()
      val sourcePaths = ArrayList<String>(fileContents.size)
      fileContents.forEach { (file, content) ->
        val path = FileSystemUtil.createDirsAndWriteText(tempDir.resolve(file.baseName), content)
        fileByBaseName[file.baseName] = file
        sourcePaths.add(path.toAbsolutePath().toString())
      }

      val options = JavaCore.getOptions()
      JavaCore.setComplianceOptions(JavaCore.latestSupportedJavaVersion(), options)
      val parser = ASTParser.newParser(AST.getJLSLatest())
      parser.setKind(ASTParser.K_COMPILATION_UNIT)
      parser.setCompilerOptions(options)
      parser.setResolveBindings(true)
      parser.setBindingsRecovery(true)
      parser.setStatementsRecovery(true)
      parser.setEnvironment(
        // classpathEntries =
        emptyArray(),
        // sourcepathEntries = the temp dir, so references across the set resolve.
        arrayOf(tempDir.toAbsolutePath().toString()),
        // encodings = (null => platform default for the single sourcepath entry)
        null,
        // includeRunningVMBootclasspath = (for java.lang.*, ... without a project model)
        true,
      )

      val result = LinkedHashMap<AbstractReductionFile<*, *>, CompilationUnit>()
      val requestor =
        object : FileASTRequestor() {
          override fun acceptAST(
            sourceFilePath: String,
            ast: CompilationUnit,
          ) {
            // Match back by base name: createASTs may hand back a normalized path string, but the
            // file name is stable and (for valid Java in one directory) unique.
            val baseName = sourceFilePath.substringAfterLast('/')
            val file = fileByBaseName[baseName] ?: return
            result[file] = ast
          }
        }
      parser.createASTs(
        // sourceFilePaths =
        sourcePaths.toTypedArray(),
        // encodings =
        null,
        // bindingKeys =
        emptyArray(),
        requestor,
        // monitor =
        null,
      )
      return result
    } finally {
      tempDir.deleteRecursively()
    }
  }
}
