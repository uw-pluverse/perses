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
parser grammar LineAwareDyckParser;

options {
    tokenVocab = DyckTokens;
}

start
    : lines EOF
    ;

// Represents a sequence of lines.
lines
    : line*
    ;

// Represents a single logical line that ends with a newline.
// By greedily consuming nodes, tokens and blocks occurring on the
// same line (e.g., `int f() { ... }`) are grouped together into a single line unit.
line
    : node+ FABRICATED_NEWLINE?
    | FABRICATED_NEWLINE
    ;

// Represents a component on a line: either a flat sequence of text
// or a bracketed block that recursively contains more lines.
node
    : text
    | OPEN_BRACE lines CLOSE_BRACE
    | OPEN_PARENTHESIS lines CLOSE_PARENTHESIS
    | OPEN_BRACKET lines CLOSE_BRACKET
    ;

// Represents a flat sequence of non-newline, non-bracket tokens.
text
    : OTHER+
    ;
