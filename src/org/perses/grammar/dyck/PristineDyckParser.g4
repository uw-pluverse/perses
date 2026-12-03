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
parser grammar PristineDyckParser;

// A pure Dyck grammar: tokens nest by balanced delimiters only, with no notion of
// source lines -- the line-oblivious counterpart of LineAwareDyckParser. Both grammars
// draw their vocabulary from the shared DyckTokens lexer grammar, so they get identical
// token numbering -- which is what lets the two parsers reuse the same hand-written
// DyckLexer. PristineDyckParserFacadeTest guards that alignment from drifting.
options {
    tokenVocab = DyckTokens;
}

start
    : node* EOF
    ;

node
    : text
    | OPEN_BRACE node* CLOSE_BRACE
    | OPEN_PARENTHESIS node* CLOSE_PARENTHESIS
    | OPEN_BRACKET node* CLOSE_BRACKET
    ;

// FABRICATED_NEWLINE is absorbed into the text run rather than delimiting it, so a
// run of content tokens spanning several source lines collapses into one text node
// -- this is precisely how the grammar stays line-oblivious. The fabricated token
// carries a negative start/stop index, so SparTreeBuilder drops it from the tree
// (see AbstractParserFacade.isFabricatedToken), leaving only the OTHER leaves.
text
    : (OTHER | FABRICATED_NEWLINE)+
    ;
