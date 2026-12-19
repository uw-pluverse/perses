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
package org.perses.grammar.rattle

import com.google.common.primitives.ImmutableIntArray
import org.antlr.v4.runtime.CharStream
import org.antlr.v4.runtime.CommonTokenStream
import org.perses.antlr.ParseTreeWithParser
import org.perses.grammar.AbstractParserFacade
import java.io.StringReader

class PnfRattleParserFacade :
  AbstractParserFacade(
    language = LanguageRattle,
    antlrGrammar =
      createSeparateAntlrGrammar(
        startRuleName = START_RULE_NAME,
        antlrParserGrammarFileName = "PnfRattleParser.g4",
        antlrLexerGrammarFileName = "RattleLexer.g4",
        classUnderSamePkg = PnfRattleParserFacade::class.java,
      ),
    identifierTokenTypes = ImmutableIntArray.of(RattleLexer.IDENTIFIER),
    includeAutoDetectedIdentifierTokenTypes = false,
    lexerClass = RattleLexer::class.java,
    parserClass = PnfRattleParser::class.java,
  ) {
  fun parseWithOrigParser(program: String): ParseTreeWithParser {
    StringReader(program).use { reader ->
      return parseReader(
        reader,
        { charStream: CharStream? -> RattleLexer(charStream) },
        { commonTokenStream: CommonTokenStream? -> RattleParser(commonTokenStream) },
      ) { obj: RattleParser -> obj.file() }
    }
  }

  companion object {
    const val START_RULE_NAME = "file"
  }
}
