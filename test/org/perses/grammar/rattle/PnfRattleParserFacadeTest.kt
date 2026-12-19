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

import com.google.common.truth.Truth.assertThat
import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.antlr.v4.runtime.Token
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import org.perses.TestUtility
import org.perses.grammar.AntlrFailureException
import org.perses.grammar.ParseErrorHandling

@RunWith(JUnit4::class)
class PnfRattleParserFacadeTest {
  private val facade = PnfRattleParserFacade()

  private fun assertParsersAgree(program: String): List<String> {
    val origTokens =
      TestUtility.extractTokenTexts(facade.parseWithOrigParser(program).tree)
    val pnfTokens =
      TestUtility.extractTokenTexts(
        facade.parseString(program, "test.rt", errorMode = ParseErrorHandling.STRICT).tree,
      )
    assertThat(pnfTokens).containsExactlyElementsIn(origTokens).inOrder()
    assertThat(pnfTokens).containsExactlyElementsIn(lex(program).map { it.text }).inOrder()
    return pnfTokens
  }

  private fun lex(program: String): List<Token> {
    val tokens = CommonTokenStream(RattleLexer(CharStreams.fromString(program)))
    tokens.fill()
    return tokens.tokens.filter { it.type != Token.EOF && it.channel == Token.DEFAULT_CHANNEL }
  }

  @Test
  fun testContractsAndGhostItems() {
    val tokens =
      assertParsersAgree(
        """
        #[total]
        pub fn at(&self, index: usize) -> &T
            requires { index < length self.now }
            ensures { specs.IsAt self.now index result.now }
        {
            unsafe { &*self.buffer.as_ptr().add(index) }
        }

        fn never() -> ! panics_only_if { ⊥ -- an unmatched } in a comment
        } { loop {} }

        struct Counter {
            count: u64,
            ghost seen: { List ℕ },
        }

        ghost Limit: { ℕ } = { {- a {- nested -} comment -} 10 };
        """.trimIndent(),
      )
    assertThat(
      tokens,
    ).containsAtLeast("requires", "{", "index", "<", "length", "self", ".", "now", "}")
      .inOrder()
    assertThat(tokens).containsAtLeast("panics_only_if", "{", "⊥", "}", "{", "loop").inOrder()
    assertThat(tokens).containsNoneOf("--", "an", "unmatched", "nested")
  }

  @Test
  fun testContractWordsAsVariables() {
    val tokens =
      assertParsersAgree(
        """
        fn words(spec: bool, always: u8) {
            if spec { prove! { capacity ≡ N }; }
            if !spec {}
            let total_if = |x| total_if { ⊤ } { x };
        }
        """.trimIndent(),
      )
    assertThat(tokens).containsAtLeast("prove", "!", "{", "capacity", "≡", "N", "}").inOrder()
    assertThat(tokens).containsAtLeast("total_if", "{", "⊤", "}").inOrder()
  }

  @Test
  fun testSplitOperators() {
    assertParsersAgree(
      """
      struct Tight<T: Into<u8>=u8>(Vec<Vec<T>>);

      fn shifts(mut x: u32) -> bool {
          x >>= 2;
          x <<= 1;
          if c {} - 1;
          x >> 1 >= x << 1
      }
      """.trimIndent(),
    )
  }

  @Test
  fun testEachTokenRelexesAlone() {
    val program =
      """
      fn f(xs: &[u8]) -> u8
          requires { «if» ≡ "a } b" ∧ +_assoc x' y'' (λ i. i) [] ⦃ inst ⦄ x//y 1.0 }
          ensures r { ∀ (n : ℕ) → r ≤? n } { xs[0] >> 1 }
      ghost Above = { λ excess base. excess.excess + base };
      """.trimIndent()
    val onDefaultChannel = lex(program)
    assertThat(onDefaultChannel.map { it.text }).containsAtLeast("«if»", "\"a } b\"", "+", "_assoc")
    for (token in onDefaultChannel) {
      assertThat(facade.transformLiteralIntoSingleToken(token.text).type).isEqualTo(token.type)
    }
    assertParsersAgree(program)
  }

  @Test
  fun testPermissiveInputs() {
    assertParsersAgree(
      """
      fn f(requires: u8, gen: u32) -> u8 {
          let ghost = r####"a "## b"####;
          let v = [#[cfg(unix)] 1, 2];
          e.requires().is_empty()
      }
      fn g() requires { (unbalanced ⊢ x } ensures { ) } {}
      """.trimIndent(),
    )
  }

  @Test
  fun testSyntaxError() {
    assertThrows(AntlrFailureException::class.java) {
      facade.parseString("struct Point { x u8 }", "error.rt", errorMode = ParseErrorHandling.STRICT)
    }
  }
}
