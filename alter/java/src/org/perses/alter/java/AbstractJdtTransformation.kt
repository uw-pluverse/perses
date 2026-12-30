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
import org.eclipse.jdt.core.JavaCore
import org.eclipse.jdt.core.dom.AST
import org.eclipse.jdt.core.dom.ASTParser
import org.eclipse.jdt.core.dom.CompilationUnit
import org.perses.alter.AbstractAstTransformation
import org.perses.alter.Transformation

/**
 * The JDT-based (Java) base for alter transformations, the analogue of
 * [org.perses.alter.cxx.AbstractCdtTransformation]. It binds the shared [AbstractAstTransformation]
 * template to Eclipse JDT's [CompilationUnit], implementing [parse] with the JDT front end;
 * subclasses implement [collectTransformations] to perform the AST analysis.
 *
 * Bindings are requested (with recovery enabled) so binding-dependent ports — the reason JDT was
 * chosen over the javac API — can resolve names/types even on dependency-incomplete inputs. Parsing
 * still succeeds when bindings cannot be fully resolved; in that case a transformation simply sees
 * `null` bindings and, per the porting guidelines, skips rather than mis-edits.
 */
abstract class AbstractJdtTransformation : AbstractAstTransformation<CompilationUnit>() {
  // Re-declared only to give subclasses the conventional `compilationUnit` parameter name (the
  // generic base names it `tree`); no behavior change.
  @Suppress("PARAMETER_NAME_CHANGED_ON_OVERRIDE")
  protected abstract override fun collectTransformations(
    compilationUnit: CompilationUnit,
  ): ImmutableList<Transformation>

  /**
   * Parses Java source code into a JDT [CompilationUnit].
   */
  override fun parse(code: String): CompilationUnit {
    val options = JavaCore.getOptions()
    JavaCore.setComplianceOptions(JavaCore.latestSupportedJavaVersion(), options)

    val parser = ASTParser.newParser(AST.getJLSLatest())
    parser.setKind(ASTParser.K_COMPILATION_UNIT)
    parser.setCompilerOptions(options)
    parser.setSource(code.toCharArray())
    // Enable name/type resolution, with best-effort recovery so it degrades gracefully when the
    // classpath is incomplete (the common case during reduction).
    parser.setResolveBindings(true)
    parser.setBindingsRecovery(true)
    parser.setStatementsRecovery(true)
    // A unit name is required when resolving bindings; the running VM's bootclasspath gives access
    // to the JDK types (java.lang, ...) without a project model.
    parser.setUnitName("Reduced.java")
    parser.setEnvironment(
      // classpathEntries =
      emptyArray(),
      // sourcepathEntries =
      emptyArray(),
      // encodings =
      emptyArray(),
      // includeRunningVMBootclasspath =
      true,
    )

    return parser.createAST(null) as CompilationUnit
  }
}
