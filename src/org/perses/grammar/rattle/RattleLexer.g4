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
/*
 * ANTLR 4 lexer for Rattle (https://github.com/anthropics/rattle).
 *
 * Follows the reference grammar in rattle/reference/mounts/syntax/src (Tokens.antt,
 * AnttText.antt). Contracts and other logic text (`requires { .. }`, `ghost x: { .. }`,
 * `prove! { .. }`, ...) are written in AnTT, not in Rattle, so the lexer reads them in the
 * ANTT mode. Whether a `{` opens AnTT text depends on the tokens before it, which
 * RattleLexerBase tracks (see isAnttStart).
 */
lexer grammar RattleLexer;

options {
    superClass = RattleLexerBase;
}

// ---------------------------------------------------------------------------------------------
// Keywords (Tokens.antt `keywords`)

AS       : 'as';
ASYNC    : 'async';
AWAIT    : 'await';
BREAK    : 'break';
CONST    : 'const';
CONTINUE : 'continue';
CRATE    : 'crate';
DO       : 'do';
DYN      : 'dyn';
ELSE     : 'else';
ENSURES  : 'ensures';
ENUM     : 'enum';
EXTERN   : 'extern';
FALSE    : 'false';
FINAL    : 'final';
FN       : 'fn';
FOR      : 'for';
GHOST    : 'ghost';
IF       : 'if';
IMPL     : 'impl';
IN       : 'in';
LET      : 'let';
LOOP     : 'loop';
MATCH    : 'match';
MOD      : 'mod';
MOVE     : 'move';
MUT      : 'mut';
PUB      : 'pub';
REF      : 'ref';
REQUIRES : 'requires';
RETURN   : 'return';
SELF_VALUE : 'self';
SELF_TYPE  : 'Self';
STATIC   : 'static';
STRUCT   : 'struct';
SUPER    : 'super';
TRAIT    : 'trait';
TRUE     : 'true';
TYPE     : 'type';
UNSAFE   : 'unsafe';
USE      : 'use';
WHERE    : 'where';
WHILE    : 'while';
UNDERSCORE : '_';

// Reserved for later use; no rule of the parser accepts them.
RESERVED
    : 'abstract' | 'become' | 'box' | 'gen' | 'macro' | 'override' | 'priv' | 'try' | 'typeof'
    | 'unsized' | 'virtual' | 'yield'
    ;

// Words that are keywords only in some places. The parser also accepts each as an identifier.
KW_ALWAYS         : 'always';
KW_ASM            : 'asm';
KW_CANCELED       : 'canceled';
KW_FINALLY        : 'finally';
KW_LEVEL          : 'level';
KW_LOGIC          : 'logic';
KW_MACRO_RULES    : 'macro_rules';
KW_PANICS_ONLY_IF : 'panics_only_if';
KW_PIN            : 'pin';
KW_PROVE          : 'prove';
KW_RAW            : 'raw';
KW_SAFE           : 'safe';
KW_SPEC           : 'spec';
KW_TOTAL_IF       : 'total_if';

// ---------------------------------------------------------------------------------------------
// Literals

// A raw name, such as `r#type`.
RAW_IDENTIFIER : 'r#' [a-zA-Z_] [a-zA-Z0-9_]* -> type(IDENTIFIER);

IDENTIFIER : [a-zA-Z_] [a-zA-Z0-9_]*;

// Digits, an optional fraction, an optional signed exponent, and then the rest of the word
// (Tokens.antt `number_len`). So `0x1F`, `1e10`, `2.5f32` and `1e-3` are each one token.
NUMBER
    : DEC_DIGITS ('.' [0-9] [0-9_]*)? ([eE] [+-])? [a-zA-Z0-9_]*
    ;

// The point of `1.`, but not that of `1..2` or of `1.max(2)`.
NUMBER_WITH_POINT : DEC_DIGITS '.' {this.isLastPoint()}? -> type(NUMBER);

CHAR_LITERAL      : '\'' CHAR_BODY '\'';
BYTE_LITERAL      : 'b\'' CHAR_BODY '\'';
LIFETIME          : '\'' [a-zA-Z0-9_]+;

STRING_LITERAL      : '"' STRING_BODY '"';
BYTE_STRING_LITERAL : 'b"' STRING_BODY '"';
C_STRING_LITERAL    : 'c"' STRING_BODY '"';

// `r".."`, `br#".."#`, `cr##".."##`: it ends at the first quote followed by as many hashes as
// follow the `r`.
RAW_STRING_LITERAL : [bc]? 'r' '#'* '"' .*? '"' '#'* {this.closesRawString()}?;

fragment DEC_DIGITS : [0-9] [0-9_]*;
fragment CHAR_BODY  : ~['\\\r\n] | '\\' . (~['\\\r\n] | '\\' .)*;
fragment STRING_BODY : (~["\\] | '\\' .)*;

// ---------------------------------------------------------------------------------------------
// Punctuation (Tokens.antt `punctuation`)
//
// `>=`, `>>`, `>>=`, `<<` and `<<=` are not tokens: the parser reads each as a `<` or `>` and
// what follows it, so that the `>>` of `Vec<Vec<u8>>` closes two lists of arguments, and the
// `>=` of `T: Into<u8>=u8` closes one before an `=`.

DOTDOTEQ : '..=';
DOTDOT   : '..';
DOT      : '.';
LE       : '<=';
EQEQ     : '==';
NE       : '!=';
ANDAND   : '&&';
OROR     : '||';
PATHSEP  : '::';
ARROW    : '->';
FATARROW : '=>';
PLUSEQ   : '+=';
MINUSEQ  : '-=';
STAREQ   : '*=';
SLASHEQ  : '/=';
PERCENTEQ: '%=';
ANDEQ    : '&=';
OREQ     : '|=';
CARETEQ  : '^=';
PLUS     : '+';
MINUS    : '-';
STAR     : '*';
SLASH    : '/';
PERCENT  : '%';
AND      : '&';
OR       : '|';
CARET    : '^';
LT       : '<';
GT       : '>';
EQ       : '=';
NOT      : '!';
LPAREN   : '(';
RPAREN   : ')';
LBRACKET : '[';
RBRACKET : ']';

// The `{` that starts AnTT text, as in `requires {`, `ghost {` or `prove! {`.
ANTT_BLOCK_START : '{' {this.isAnttStart()}? -> type(LBRACE), pushMode(ANTT);
LBRACE   : '{';
RBRACE   : '}';
COMMA    : ',';
COLON    : ':';
SEMI     : ';';
QUESTION : '?';
POUND    : '#';
AT       : '@';
// Only in macro definitions, as in `$x:expr`.
DOLLAR   : '$';

// ---------------------------------------------------------------------------------------------
// Trivia

BYTE_ORDER_MARK : '\uFEFF' -> channel(HIDDEN);
// `#!/usr/bin/env ..` on the first line, but not the `#![` of an inner attribute.
SHEBANG         : '#!' ~[[\r\n] ~[\r\n]* {this.atFileStart()}? -> channel(HIDDEN);
WHITESPACE    : [ \t\r\n]+ -> channel(HIDDEN);
LINE_COMMENT  : '//' ~[\r\n]* -> channel(HIDDEN);
BLOCK_COMMENT : '/*' (BLOCK_COMMENT | .)*? '*/' -> channel(HIDDEN);

// An AnTT name in guillemets, such as `«if»`. Outside AnTT text it is an error, as any other
// character beyond ASCII is; it is a token here so that the one in AnTT text lexes the same alone.
ESCAPED_NAME : '«' ~[»\r\n]* '»';

// Anything else, such as a character beyond ASCII outside a string. Only a macro's tokens may
// hold one.
UNKNOWN : .;

// ---------------------------------------------------------------------------------------------
// AnTT text, up to the brace that closes it (AnttText.antt). Braces inside AnTT's comments,
// strings, bytes and escaped names don't count.
//
// Each token of AnTT text has the type that its text has when it is lexed alone in the default
// mode, as Perses does when it rewrites a token: `{` is an LBRACE, `x` an IDENTIFIER, `≡` an
// UNKNOWN. The rules ANTT_STRING to ANTT_WORD below never reach a parser: RattleLexerBase splits
// each into the tokens that its text lexes into alone, as `+_assoc` into PLUS and IDENTIFIER.

fragment ANTT_LINE_COMMENT_TEXT  : '--' ~[\r\n]*;
fragment ANTT_BLOCK_COMMENT_TEXT : '{-' (ANTT_BLOCK_COMMENT_TEXT | .)*? '-}';

mode ANTT;

ANTT_OPEN          : '{' -> type(LBRACE), pushMode(ANTT);
ANTT_CLOSE         : '}' -> type(RBRACE), popMode;
ANTT_LINE_COMMENT  : ANTT_LINE_COMMENT_TEXT -> channel(HIDDEN);
ANTT_BLOCK_COMMENT : ANTT_BLOCK_COMMENT_TEXT -> channel(HIDDEN);
ANTT_WHITESPACE    : [ \t\r\n]+ -> channel(HIDDEN);
ANTT_LPAREN        : '(' -> type(LPAREN);
ANTT_RPAREN        : ')' -> type(RPAREN);
ANTT_DOT           : '.' -> type(DOT);
ANTT_SEMI          : ';' -> type(SEMI);
ANTT_COMMA         : ',' -> type(COMMA);
ANTT_AT            : '@' -> type(AT);
ANTT_INSTANCE_BRACE: [⦃⦄] -> type(UNKNOWN);
// A string ends at its quote, or else at the end of its line.
ANTT_STRING        : '"' ('\\' ~[\n] | ~["\\\n])* '"'?;
ANTT_ESCAPED_NAME  : '«' ~[»\n]* '»'?;
ANTT_BYTE          : 'b\'' ('\\' [\\"'nrt0] | ~['\\\r\n]) '\'';
ANTT_WORD          : ~[ \t\r\n(){}.;,@"«⦃⦄]+;
