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
package org.perses.astra.cxx

import com.google.common.collect.ImmutableList
import org.eclipse.cdt.core.dom.ast.IASTTranslationUnit
import org.eclipse.cdt.core.dom.ast.gnu.c.GCCLanguage
import org.eclipse.cdt.core.dom.ast.gnu.cpp.GPPLanguage
import org.eclipse.cdt.core.index.IIndex
import org.eclipse.cdt.core.parser.DefaultLogService
import org.eclipse.cdt.core.parser.FileContent
import org.eclipse.cdt.core.parser.IParserLogService
import org.eclipse.cdt.core.parser.IncludeFileContentProvider
import org.eclipse.cdt.core.parser.ScannerInfo
import org.perses.astra.AbstractAstTransformation
import org.perses.astra.Transformation
import java.util.HashMap

/**
 * The CDT-based (C/C++) base for astra transformations. It binds the shared
 * [AbstractAstTransformation] template to Eclipse CDT's [IASTTranslationUnit], implementing [parse]
 * with the CDT front end; subclasses implement [collectTransformations] to perform the AST analysis.
 */
abstract class AbstractCdtTransformation(
  private val dialect: CdtDialect,
) : AbstractAstTransformation<IASTTranslationUnit>() {
  // Re-declared only to give subclasses the conventional `translationUnit` parameter name (the
  // generic base names it `tree`); no behavior change.
  @Suppress("PARAMETER_NAME_CHANGED_ON_OVERRIDE")
  protected abstract override fun collectTransformations(
    translationUnit: IASTTranslationUnit,
  ): ImmutableList<Transformation>

  /**
   * Parses C/C++ source code into a CDT AST Translation Unit.
   */
  override fun parse(code: String): IASTTranslationUnit {
    val fileContent = FileContent.create("", code.toCharArray())
    val macroDefinitions = HashMap<String, String>()
    val includeSearchPaths = arrayOf<String>()

    val scannerInfo = ScannerInfo(macroDefinitions, includeSearchPaths)
    val includeProvider = IncludeFileContentProvider.getEmptyFilesProvider()
    val index: IIndex? = null
    val options = 0 // OPTION_IS_SOURCE_UNIT is deprecated and has no effect
    val logService: IParserLogService = DefaultLogService()

    val language =
      when (dialect) {
        CdtDialect.C -> GCCLanguage.getDefault()
        CdtDialect.CPP -> GPPLanguage.getDefault()
      }
    return language.getASTTranslationUnit(
      fileContent,
      scannerInfo,
      includeProvider,
      index,
      options,
      logService,
    )
  }
}
