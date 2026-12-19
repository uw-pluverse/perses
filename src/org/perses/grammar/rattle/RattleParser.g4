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
 * ANTLR 4 parser for Rattle (https://github.com/anthropics/rattle).
 *
 * Follows the reference grammar in rattle/reference/mounts/syntax/src/Grammar (Items, Types,
 * Patterns, Expressions and Words). The rule `file` reads a source file, `.rt` or `.rs`.
 *
 * The grammar is for program reduction, so it is permissive and accepts more than the compiler
 * does. Later passes refuse, for example, a modifier or an attribute that may not stand where it
 * is. Contract words and reserved words are also names, as in `.rs` files, an expression may have
 * attributes, and AnTT text may be any tokens in balanced braces. Some ambiguities that the reference
 * resolves with a test are left to ANTLR's adaptive prediction, which takes the first alternative
 * that reads the input:
 *
 *  - In the head of `if`, `while`, `match` and `for`, `S { .. }` is not read as a struct literal
 *    when the braces may be the block.
 *  - A statement that starts with a block-like expression, such as `if c {} -1`, ends after it.
 *  - `a < b < c`, `a..b..c` and `x as T.f()` are accepted, although the compiler refuses them.
 *  - The operators `>=`, `>>`, `>>=`, `<<` and `<<=` are read as two or three tokens, so they
 *    are also accepted with spaces inside them, as in `a > = b`.
 */
parser grammar RattleParser;

options {
    tokenVocab = RattleLexer;
}

// =============================================================================================
// Files and items

file
    : item* EOF
    ;

item
    : innerAttribute
    | macroItem
    | outerAttribute* visibility? modifiers declaration
    ;

// `name! { .. }`, `name!( .. );` and `name![ .. ];`
macroItem
    : outerAttribute* pathInExpression NOT macroGroup
    ;

macroGroup
    : LBRACE tokenTree* RBRACE
    | LPAREN tokenTree* RPAREN SEMI
    | LBRACKET tokenTree* RBRACKET SEMI
    ;

// Later passes check which modifiers each item may have.
modifiers
    : FINAL? CONST? ASYNC? UNSAFE? (KW_SAFE | KW_ASM)?
    ;

declaration
    : FN function
    | structDeclaration
    | enumDeclaration
    | traitDeclaration
    | implDeclaration
    | typeAlias
    | constItem
    | staticItem
    | moduleItem
    | ghostUse
    | ghostItem
    | useDeclaration
    | externCrate
    | EXTERN abi FN function
    | EXTERN abi memberBlock
    | macroRules
    ;

function
    : identifier genericParams? LPAREN parameterList? RPAREN (ARROW type)? whereClause? clause*
      (SEMI | block)
    ;

parameterList
    : outerAttribute* parameter (COMMA outerAttribute* parameter)* COMMA?
    ;

parameter
    : AND LIFETIME? borrowAccess SELF_VALUE                      // &self, &'a mut self, &pin mut self
    | AND MUT? patternNoTop (COLON type)?                       // &x: &T
    | patternNoTop (COLON type)?                                // x: T, self, mut self: Box<Self>
    ;

structDeclaration
    : STRUCT identifier genericParams? tupleFields whereClause? SEMI
    | STRUCT identifier genericParams? whereClause? (namedFields | SEMI)
    ;

namedFields
    : LBRACE (namedField (COMMA namedField)* COMMA?)? RBRACE
    ;

namedField
    : outerAttribute* visibility? GHOST identifier COLON anttBlock
    | outerAttribute* visibility? KW_PIN? identifier COLON type
    ;

tupleFields
    : LPAREN (tupleField (COMMA tupleField)* COMMA?)? RPAREN
    ;

tupleField
    : outerAttribute* visibility? KW_PIN? type
    ;

enumDeclaration
    : ENUM identifier genericParams? whereClause? LBRACE (variant (COMMA variant)* COMMA?)? RBRACE
    ;

variant
    : outerAttribute* identifier (namedFields | tupleFields)? (EQ expression)?
    ;

traitDeclaration
    : TRAIT identifier genericParams? (COLON bounds?)? whereClause? memberBlock
    ;

// `impl<T> Trait for Type as Name where .. { .. }`
implDeclaration
    : IMPL genericParams? (NOT | QUESTION)?
      ( typePath NOT delimTokenTree
      | typePath FOR type
      | type
      )
      (AS identifier)? whereClause? memberBlock
    ;

typeAlias
    : TYPE identifier genericParams? (COLON bounds?)? whereClause? (EQ type)? whereClause? SEMI
    ;

constItem
    : CONST (identifier | UNDERSCORE) COLON type (EQ expression)? SEMI
    ;

staticItem
    : STATIC MUT? (identifier | UNDERSCORE) COLON type (EQ expression)? SEMI
    ;

moduleItem
    : MOD identifier (SEMI | memberBlock)
    ;

// `ghost { use .. };`
ghostUse
    : GHOST anttBlock SEMI
    ;

// `ghost Name: { Type } = { value };`
ghostItem
    : GHOST identifier (COLON anttBlock)? (EQ anttBlock)? SEMI
    ;

useDeclaration
    : USE useTree SEMI
    ;

useTree
    : STAR
    | LBRACE (useTree (COMMA useTree)* COMMA?)? RBRACE
    | PATHSEP useTree
    | pathName (PATHSEP useTree | AS (identifier | UNDERSCORE))?
    ;

externCrate
    : EXTERN CRATE pathName (AS (identifier | UNDERSCORE))? SEMI
    ;

macroRules
    : KW_MACRO_RULES NOT identifier macroGroup
    ;

memberBlock
    : LBRACE item* RBRACE
    ;

abi
    : STRING_LITERAL
    | RAW_STRING_LITERAL
    ;

visibility
    : PUB (LPAREN (CRATE | SELF_VALUE | SUPER | IN pathInExpression) RPAREN)?
    ;

// =============================================================================================
// Attributes and token trees

// After another attribute, an inner one belongs to the item too, as in `#[total] #![x] fn f();`.
outerAttribute
    : POUND NOT? LBRACKET attributeBody RBRACKET
    ;

innerAttribute
    : POUND NOT LBRACKET attributeBody RBRACKET
    ;

// `#[total]`, `#[derive(Clone)]`, `#[doc = ".."]`, `#[unsafe(no_mangle)]`, `#[rattlefmt::skip]`
attributeBody
    : (UNSAFE | simplePath) (EQ expression | delimTokenTree)?
    ;

simplePath
    : PATHSEP? pathName (PATHSEP pathName)*
    ;

delimTokenTree
    : LPAREN tokenTree* RPAREN
    | LBRACKET tokenTree* RBRACKET
    | LBRACE tokenTree* RBRACE
    ;

tokenTree
    : delimTokenTree
    | ~(LPAREN | RPAREN | LBRACKET | RBRACKET | LBRACE | RBRACE)
    ;

// =============================================================================================
// Contracts and AnTT text
//
// The lexer reads AnTT text in a mode of its own, but gives its tokens Rattle's types (see
// RattleLexer.g4). This grammar reads it as any tokens, in braces that the lexer balances, so
// no AnTT text is refused.

// `requires { .. }`, `ensures result { .. }`, `requires* name { .. }`, `ghost x: { .. }`,
// `for "x86-64-v3" { .. }`, `panics_only_if { .. }`, ...
clause
    : GHOST identifier COLON anttBlock
    | FOR (STRING_LITERAL | RAW_STRING_LITERAL) anttBlock
    | (REQUIRES | ENSURES) STAR? identifier? anttBlock
    | (KW_ALWAYS | KW_CANCELED | KW_PANICS_ONLY_IF | KW_SPEC | KW_TOTAL_IF) identifier? anttBlock
    ;

anttBlock
    : LBRACE anttTree* RBRACE
    ;

anttTree
    : anttBlock
    | ~(LBRACE | RBRACE)
    ;

// =============================================================================================
// Generics, bounds and `where`

genericParams
    : LT (genericParam (COMMA genericParam)* COMMA?)? GT
    ;

genericParam
    : outerAttribute* LIFETIME (COLON bounds?)?
    | outerAttribute* CONST identifier COLON type (EQ genericArg)?
    | outerAttribute* KW_LEVEL identifier
    | outerAttribute* identifier (COLON bounds?)? (EQ type)?
    ;

// A `logic L` predicate may stand without a `where`.
whereClause
    : WHERE (wherePredicate (COMMA? wherePredicate)* COMMA?)?
    | logicPredicate (COMMA? wherePredicate)* COMMA?
    ;

wherePredicate
    : logicPredicate
    | identifier GT EQ expression                               // L >= 1
    | forLifetimes? (LIFETIME | type) COLON bounds?
    ;

logicPredicate
    : KW_LOGIC identifier
    ;

forLifetimes
    : FOR LT (outerAttribute* LIFETIME (COMMA outerAttribute* LIFETIME)* COMMA?)? GT
    ;

bounds
    : bound (PLUS bound)* PLUS?
    ;

bound
    : LIFETIME
    | USE LT (useCapture (COMMA useCapture)* COMMA?)? GT
    | LPAREN traitBound RPAREN
    | traitBound
    ;

useCapture
    : LIFETIME
    | pathName
    ;

traitBound
    : QUESTION? forLifetimes? typePath
    ;

genericArgs
    : LT (genericArg (COMMA genericArg)* COMMA?)? GT
    ;

genericArg
    : LIFETIME
    | literal
    | MINUS NUMBER
    | block
    | type (EQ type | COLON bounds?)?                           // T, Item = T, Item: Clone
    ;

// =============================================================================================
// Types

type
    : typePath (NOT delimTokenTree)?                            // a named type, or a macro's
    | AND LIFETIME? borrowAccess type                           // &'a T, &mut T, &pin mut T
    | ANDAND LIFETIME? borrowAccess type                        // &&T
    | STAR (CONST | MUT) type
    | LPAREN RPAREN
    | LPAREN type RPAREN
    | LPAREN type COMMA (type (COMMA type)* COMMA?)? RPAREN
    | LBRACKET type (SEMI expression)? RBRACKET
    | DYN bounds
    | forLifetimes? UNSAFE? (EXTERN abi)? FN genericArgs?
      LPAREN (fnInput (COMMA fnInput)* COMMA?)? RPAREN (ARROW type)?
    | NOT
    | UNDERSCORE
    | IMPL bounds
    ;

fnInput
    : ((identifier | UNDERSCORE) COLON)? type
    ;

// In a type, a segment's arguments need no `::`. `Fn(A) -> B` and `Name<L>(A) -> B` are segments.
typePath
    : qualifiedPrefix typeSegment (PATHSEP typeSegment)*
    | PATHSEP? typeSegment (PATHSEP typeSegment)*
    ;

typeSegment
    : pathName
      ( LPAREN (type (COMMA type)* COMMA?)? RPAREN (ARROW type)?
      | PATHSEP? genericArgs (LPAREN (type (COMMA type)* COMMA?)? RPAREN (ARROW type)?)?
      )?
    ;

// `<T as Trait>::`
qualifiedPrefix
    : LT type (AS typePath)? GT PATHSEP
    ;

// After a `&`, `pin` needs `const` or `mut`.
borrowAccess
    : KW_PIN (CONST | MUT)
    | MUT?
    ;

// Of a binding: `mut x`, `pin mut x`, `pin x`.
bindingAccess
    : KW_PIN (CONST | MUT)?
    | MUT?
    ;

// =============================================================================================
// Paths in expressions and patterns

// Outside a type, arguments follow a `::`, as in `Vec::<u8>::new`.
pathInExpression
    : qualifiedPrefix pathExprSegment (PATHSEP pathExprSegment)*
    | PATHSEP? pathExprSegment (PATHSEP pathExprSegment)*
    ;

pathExprSegment
    : pathName (PATHSEP genericArgs)?
    ;

pathName
    : identifier
    | SELF_VALUE
    | SELF_TYPE
    | CRATE
    | SUPER
    ;

identifier
    : IDENTIFIER
    | KW_ALWAYS
    | KW_ASM
    | KW_CANCELED
    | KW_FINALLY
    | KW_LEVEL
    | KW_LOGIC
    | KW_MACRO_RULES
    | KW_PANICS_ONLY_IF
    | KW_PIN
    | KW_PROVE
    | KW_RAW
    | KW_SAFE
    | KW_SPEC
    | KW_TOTAL_IF
    | REQUIRES                                                  // as in `.rs` files
    | ENSURES
    | GHOST
    | RESERVED                                                  // `gen`, `box`, `try`, ...
    ;

// =============================================================================================
// Patterns

pattern
    : OR? patternNoTop (OR patternNoTop)*
    ;

patternNoTop
    : (REF bindingAccess | KW_PIN (CONST | MUT)? | MUT) pathName (AT patternNoTop)?  // ref x, mut x
    | identifier AT patternNoTop                                // x @ Some(_)
    | pathInExpression LPAREN (pattern (COMMA pattern)* COMMA?)? RPAREN
    | pathInExpression LBRACE fieldPatterns RBRACE
    | pathInExpression NOT delimTokenTree
    | pathInExpression (rangeOperator rangePatternEnd?)?
    | UNDERSCORE
    | DOTDOT                                                    // the rest, in (a, ..)
    | rangeOperator rangePatternEnd                             // ..=9
    | LPAREN (pattern (COMMA pattern)* COMMA?)? RPAREN
    | LBRACKET (pattern (COMMA pattern)* COMMA?)? RBRACKET
    | AND MUT? patternNoTop
    | ANDAND MUT? patternNoTop
    | literalPattern (rangeOperator rangePatternEnd?)?
    ;

literalPattern
    : MINUS? literal
    ;

rangeOperator
    : DOTDOT
    | DOTDOTEQ
    ;

rangePatternEnd
    : pathInExpression
    | literalPattern
    ;

fieldPatterns
    : (fieldPattern (COMMA fieldPattern)* COMMA?)? DOTDOT?
    ;

fieldPattern
    : outerAttribute* (identifier | NUMBER) COLON pattern
    | outerAttribute* REF? bindingAccess pathName
    ;

// =============================================================================================
// Statements and blocks

block
    : LBRACE statement* (outerAttribute* expression)? RBRACE
    ;

statement
    : SEMI
    | outerAttribute* LET pattern (COLON type)? (EQ expression)? (ELSE block)? SEMI
    | outerAttribute* blockLikeExpression SEMI?
    | outerAttribute* KW_PROVE NOT anttBlock SEMI?
    | outerAttribute* pathInExpression NOT LBRACE tokenTree* RBRACE SEMI?
    | outerAttribute* expression SEMI
    | item
    ;

blockLikeExpression
    : block
    | UNSAFE block
    | CONST block
    | DO block KW_FINALLY block
    | ifExpression
    | MATCH expression LBRACE matchArm* lastMatchArm? RBRACE
    | label? LOOP block
    | label? WHILE expression block
    | label? FOR pattern IN expression block
    | label block
    ;

ifExpression
    : IF expression block (ELSE (block | ifExpression))?
    ;

label
    : LIFETIME COLON
    ;

// An arm's expression ends with a `,`, unless it is block-like or the last.
matchArm
    : outerAttribute* pattern (IF expression)? FATARROW (blockLikeExpression COMMA? | expression COMMA)
    ;

lastMatchArm
    : outerAttribute* pattern (IF expression)? FATARROW expression
    ;

// =============================================================================================
// Expressions, from the tightest to the loosest (Operators.antt)

expression
    : expression DOT AWAIT                                                   # awaitExpression
    | expression DOT pathExprSegment LPAREN callArguments? RPAREN            # methodCallExpression
    | expression DOT (identifier | NUMBER)                                   # fieldExpression
    | expression LPAREN callArguments? RPAREN                                # callExpression
    | expression LBRACKET expression RBRACKET                                # indexExpression
    | expression QUESTION                                                    # tryExpression
    | outerAttribute+ expression                                             # attributedExpression
    | (MINUS | NOT | STAR) expression                                        # unaryExpression
    | (AND | ANDAND) (KW_RAW (CONST | MUT) | borrowAccess) expression        # borrowExpression
    | expression AS type                                                     # castExpression
    | expression (STAR | SLASH | PERCENT) expression                         # multiplicativeExpression
    | expression (PLUS | MINUS) expression                                   # additiveExpression
    | expression (LT LT | GT GT) expression                                  # shiftExpression
    | expression AND expression                                              # bitAndExpression
    | expression CARET expression                                            # bitXorExpression
    | expression OR expression                                               # bitOrExpression
    | expression (EQEQ | NE | LT | LE | GT | GT EQ) expression               # comparisonExpression
    | LET pattern EQ expression                                              # letExpression
    | expression ANDAND expression                                           # andExpression
    | expression OROR expression                                             # orExpression
    | expression rangeOperator expression?                                   # rangeExpression
    | rangeOperator expression?                                              # prefixRangeExpression
    | <assoc = right> expression assignmentOperator expression               # assignmentExpression
    | primary                                                                # primaryExpression
    ;

assignmentOperator
    : EQ
    | PLUSEQ
    | MINUSEQ
    | STAREQ
    | SLASHEQ
    | PERCENTEQ
    | ANDEQ
    | OREQ
    | CARETEQ
    | LT LE                                                     // <<=
    | GT GT EQ                                                  // >>=
    ;

callArguments
    : expression (COMMA expression)* COMMA?
    ;

primary
    : literal
    | KW_PROVE NOT anttBlock
    | pathInExpression NOT delimTokenTree                       // a macro call
    | pathInExpression structBody
    | pathInExpression
    | UNDERSCORE
    | LPAREN RPAREN
    | LPAREN expression RPAREN
    | LPAREN expression COMMA (expression (COMMA expression)* COMMA?)? RPAREN
    | LBRACKET RBRACKET
    | LBRACKET expression SEMI expression RBRACKET
    | LBRACKET expression (COMMA expression)* COMMA? RBRACKET
    | blockLikeExpression
    | outerAttribute* closure
    | ASYNC closure
    | ASYNC MOVE? clause* block
    | CONTINUE LIFETIME?
    | BREAK LIFETIME? expression?
    | RETURN expression?
    ;

structBody
    : LBRACE (structField (COMMA structField)* COMMA?)? (DOTDOT expression?)? RBRACE
    ;

structField
    : outerAttribute* (identifier | NUMBER) COLON expression
    | outerAttribute* identifier
    ;

// With a return type or a clause, the body is a block.
closure
    : MOVE? closureParameters (ARROW type clause* block | clause+ block | expression)
    ;

closureParameters
    : OROR
    | OR (closureParameter (COMMA closureParameter)* COMMA?)? OR
    ;

closureParameter
    : outerAttribute* patternNoTop (COLON type)?
    ;

literal
    : NUMBER
    | STRING_LITERAL
    | BYTE_STRING_LITERAL
    | C_STRING_LITERAL
    | RAW_STRING_LITERAL
    | CHAR_LITERAL
    | BYTE_LITERAL
    | TRUE
    | FALSE
    ;
