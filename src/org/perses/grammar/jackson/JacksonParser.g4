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
parser grammar JacksonParser;

tokens {
    START_OBJECT,
    END_OBJECT,
    START_ARRAY,
    END_ARRAY,
    FIELD_NAME,
    VALUE_EMBEDDED_OBJECT,
    VALUE_STRING,
    VALUE_NUMBER_INT,
    VALUE_NUMBER_FLOAT,
    VALUE_TRUE,
    VALUE_FALSE,
    VALUE_NULL
}

start
    : value EOF
    ;

value
    : object
    | array
    | VALUE_EMBEDDED_OBJECT
    | VALUE_STRING
    | VALUE_NUMBER_INT
    | VALUE_NUMBER_FLOAT
    | VALUE_TRUE
    | VALUE_FALSE
    | VALUE_NULL
    ;

object
    : START_OBJECT (FIELD_NAME value)*  END_OBJECT
    ;

array
    : START_ARRAY value* END_ARRAY
    ;