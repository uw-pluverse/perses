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
lexer grammar DyckTokens;

// The single definition of the Dyck token vocabulary. LineAwareDyckParser and
// PristineDyckParser both reference it via `options { tokenVocab = DyckTokens; }` instead
// of each repeating an identical tokens block, which also guarantees they share one token
// numbering (OPEN_BRACE=1 .. FABRICATED_NEWLINE=8).
//
// These rules exist ONLY to fix the token names and their order/numbering. The actual
// tokenization is done by the hand-written DyckLexer, not by this grammar, so the rule
// patterns below are never used to lex anything -- only the declaration order matters.
OPEN_BRACE: '{';
CLOSE_BRACE: '}';
OPEN_PARENTHESIS: '(';
CLOSE_PARENTHESIS: ')';
OPEN_BRACKET: '[';
CLOSE_BRACKET: ']';
OTHER: ~'\n';
FABRICATED_NEWLINE: '\n';
