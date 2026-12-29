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

import org.eclipse.cdt.core.dom.ast.IASTBinaryExpression
import org.eclipse.cdt.core.dom.ast.IASTCastExpression
import org.eclipse.cdt.core.dom.ast.IASTExpression
import org.eclipse.cdt.core.dom.ast.IASTLiteralExpression
import org.eclipse.cdt.core.dom.ast.IASTUnaryExpression
import org.eclipse.cdt.core.dom.ast.IBasicType
import org.eclipse.cdt.core.dom.ast.IType
import java.math.BigInteger

/**
 * The value of a C integer expression, and its type after integer promotion. Sizes are those of
 * x86-64 Linux (LP64), the target the benchmarks run on; `long long` counts as `long`.
 *
 * Undefined operations get a value too: signed overflow wraps around, a division by zero is 0, and a
 * shift by a negative or too large distance shifts everything out.
 */
internal class IntegerConstant private constructor(
  private val value: BigInteger,
  private val type: Type,
) {
  private enum class Type(
    val bits: Int,
    val isSigned: Boolean,
    val suffix: String,
  ) {
    INT(32, true, ""),
    UNSIGNED(32, false, "U"),
    LONG(64, true, "L"),
    UNSIGNED_LONG(64, false, "UL"),
  }

  /** Null if it does not fit, as for a large `unsigned long`. */
  fun toLongOrNull(): Long? = value.takeIf { it.bitLength() < Long.SIZE_BITS }?.toLong()

  val isNegative: Boolean
    get() = value.signum() < 0

  /** For the smallest `int` and `long` this has a larger type, as `2147483648` is a `long`. */
  fun toLiteral(): String = "$value${type.suffix}"

  private fun convertTo(target: Type): IntegerConstant =
    IntegerConstant(wrap(value, target.bits, target.isSigned), target)

  companion object {
    /** Null unless [expression] is made of integer literals only. */
    fun evaluate(expression: IASTExpression): IntegerConstant? =
      when (expression) {
        is IASTLiteralExpression -> evaluateLiteral(expression)
        is IASTCastExpression ->
          evaluate(expression.operand)?.let { cast(it, expression.expressionType) }
        is IASTUnaryExpression ->
          evaluate(expression.operand)?.let { unary(expression.operator, it) }
        is IASTBinaryExpression -> {
          val left = evaluate(expression.operand1)
          val right = left?.let { evaluate(expression.operand2) }
          right?.let { binary(expression.operator, left, it) }
        }
        else -> null
      }

    private fun evaluateLiteral(literal: IASTLiteralExpression): IntegerConstant? {
      val text = String(literal.value)
      return when (literal.kind) {
        IASTLiteralExpression.lk_integer_constant -> parseInteger(text.lowercase())
        // Only `'a'`: escapes and multi-character constants are rare.
        IASTLiteralExpression.lk_char_constant ->
          text
            .takeIf { it.length == 3 && it[1].code in 32..126 }
            ?.let { IntegerConstant(it[1].code.toBigInteger(), Type.INT) }
        else -> null
      }
    }

    private fun parseInteger(text: String): IntegerConstant? {
      val digits = text.trimEnd('u', 'l')
      val suffix = text.substring(digits.length)
      val (radix, prefixLength) =
        when {
          digits.startsWith("0x") -> 16 to 2
          digits.startsWith("0b") -> 2 to 2
          digits.length > 1 && digits.startsWith("0") -> 8 to 1
          else -> 10 to 0
        }
      val value = digits.substring(prefixLength).toBigIntegerOrNull(radix) ?: return null
      // An unsuffixed decimal literal never gets an unsigned type.
      val type =
        Type.entries.firstOrNull { type ->
          (type.bits == 64 || 'l' !in suffix) &&
            (if ('u' in suffix) !type.isSigned else type.isSigned || radix != 10) &&
            wrap(value, type.bits, type.isSigned) == value
        }
      return type?.let { IntegerConstant(value, it) }
    }

    private fun cast(
      operand: IntegerConstant,
      target: IType?,
    ): IntegerConstant? {
      val type = unwrapType(target) as? IBasicType ?: return null
      return when (type.kind) {
        IBasicType.Kind.eBoolean -> ofBoolean(operand.value.signum() != 0)
        IBasicType.Kind.eChar -> operand.narrowTo(bits = 8, isSigned = !type.isUnsigned)
        IBasicType.Kind.eInt, IBasicType.Kind.eUnspecified ->
          when {
            type.isShort -> operand.narrowTo(bits = 16, isSigned = !type.isUnsigned)
            type.isLong || type.isLongLong ->
              operand.convertTo(if (type.isUnsigned) Type.UNSIGNED_LONG else Type.LONG)
            else -> operand.convertTo(if (type.isUnsigned) Type.UNSIGNED else Type.INT)
          }
        else -> null
      }
    }

    /** Converts to a type smaller than `int`, which is then promoted to `int`. */
    private fun IntegerConstant.narrowTo(
      bits: Int,
      isSigned: Boolean,
    ) = IntegerConstant(wrap(value, bits, isSigned), Type.INT)

    private fun unary(
      operator: Int,
      operand: IntegerConstant,
    ): IntegerConstant? =
      when (operator) {
        IASTUnaryExpression.op_bracketedPrimary, IASTUnaryExpression.op_plus -> operand
        IASTUnaryExpression.op_minus -> arithmetic(operand.value.negate(), operand.type)
        IASTUnaryExpression.op_tilde -> arithmetic(operand.value.not(), operand.type)
        IASTUnaryExpression.op_not -> ofBoolean(operand.value.signum() == 0)
        else -> null
      }

    private fun binary(
      operator: Int,
      left: IntegerConstant,
      right: IntegerConstant,
    ): IntegerConstant? {
      when (operator) {
        IASTBinaryExpression.op_logicalAnd ->
          return ofBoolean(left.value.signum() != 0 && right.value.signum() != 0)
        IASTBinaryExpression.op_logicalOr ->
          return ofBoolean(left.value.signum() != 0 || right.value.signum() != 0)
        IASTBinaryExpression.op_shiftLeft, IASTBinaryExpression.op_shiftRight ->
          return shift(operator, left, right)
      }
      val type = maxOf(left.type, right.type)
      val a = left.convertTo(type).value
      val b = right.convertTo(type).value
      return when (operator) {
        IASTBinaryExpression.op_plus -> arithmetic(a + b, type)
        IASTBinaryExpression.op_minus -> arithmetic(a - b, type)
        IASTBinaryExpression.op_multiply -> arithmetic(a * b, type)
        IASTBinaryExpression.op_divide ->
          arithmetic(if (b.signum() == 0) BigInteger.ZERO else a / b, type)
        IASTBinaryExpression.op_modulo ->
          arithmetic(if (b.signum() == 0) BigInteger.ZERO else a.rem(b), type)
        IASTBinaryExpression.op_binaryAnd -> arithmetic(a.and(b), type)
        IASTBinaryExpression.op_binaryOr -> arithmetic(a.or(b), type)
        IASTBinaryExpression.op_binaryXor -> arithmetic(a.xor(b), type)
        IASTBinaryExpression.op_equals -> ofBoolean(a == b)
        IASTBinaryExpression.op_notequals -> ofBoolean(a != b)
        IASTBinaryExpression.op_lessThan -> ofBoolean(a < b)
        IASTBinaryExpression.op_lessEqual -> ofBoolean(a <= b)
        IASTBinaryExpression.op_greaterThan -> ofBoolean(a > b)
        IASTBinaryExpression.op_greaterEqual -> ofBoolean(a >= b)
        else -> null
      }
    }

    private fun shift(
      operator: Int,
      left: IntegerConstant,
      right: IntegerConstant,
    ): IntegerConstant {
      val bits = left.type.bits.toBigInteger()
      val distance = (if (right.isNegative) bits else right.value.min(bits)).toInt()
      return arithmetic(
        if (operator == IASTBinaryExpression.op_shiftRight) {
          left.value.shiftRight(distance)
        } else {
          left.value.shiftLeft(distance)
        },
        left.type,
      )
    }

    private fun arithmetic(
      value: BigInteger,
      type: Type,
    ) = IntegerConstant(wrap(value, type.bits, type.isSigned), type)

    private fun ofBoolean(value: Boolean) =
      IntegerConstant(if (value) BigInteger.ONE else BigInteger.ZERO, Type.INT)

    private fun wrap(
      value: BigInteger,
      bits: Int,
      isSigned: Boolean,
    ): BigInteger {
      val modulus = BigInteger.ONE.shiftLeft(bits)
      val unsigned = value.mod(modulus)
      return if (isSigned && unsigned.testBit(bits - 1)) unsigned - modulus else unsigned
    }
  }
}
