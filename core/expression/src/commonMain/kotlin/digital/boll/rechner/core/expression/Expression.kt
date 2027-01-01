/*
 * Unitto is a calculator for Android
 * Copyright (c) 2023-2025 Elshan Agaev
 * Copyright (c) 2027 Bolle (changes) - https://github.com/Bolle1987
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package digital.boll.rechner.core.expression

import digital.boll.rechner.core.common.KBigDecimal
import digital.boll.rechner.core.common.KBigDecimalMath
import digital.boll.rechner.core.common.KMathContext
import digital.boll.rechner.core.common.KRoundingMode
import digital.boll.rechner.core.common.MAX_SCALE
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.common.isEqualTo

sealed class ExpressionException(override val message: String) : Exception(message) {
  class DivideByZero : ExpressionException("Can't divide by zero")

  class FactorialCalculation :
    ExpressionException("Can calculate factorial of non-negative real numbers only")

  class BadExpression :
    ExpressionException("Invalid expression. Operator lacks argument or missing closing bracket")

  class TooBig : ExpressionException("Value is too big")
}

class Expression(
  input: String,
  private val radianMode: Boolean = true,
  private val roundingMode: KRoundingMode = KRoundingMode.HALF_EVEN,
  private val checkActive: () -> Unit = {},
) {
  private val scale = MAX_SCALE
  private val mathContext = KMathContext(TRIG_SCALE, roundingMode)
  private val tokens = input.tokenize(checkActive)
  private var cursorPosition = 0
  private var lastGroup: KBigDecimal? = null
  private var percentBase: KBigDecimal? = null

  fun calculate(): KBigDecimal {
    val result = parseExpression()
    if (cursorPosition != tokens.size) throw ExpressionException.BadExpression()
    return result
  }

  private fun peek() = tokens.getOrNull(cursorPosition) ?: ""

  private fun moveIfMatched(token: String): Boolean {
    if (peek() == token) {
      cursorPosition++
      return true
    }
    return false
  }

  private fun parseExpression(): KBigDecimal {
    if (tokens.isEmpty()) return KBigDecimal.ZERO.setScale(scale)

    var expression = parseTerm()

    while (peek() == Token.Operator.PLUS || peek() == Token.Operator.MINUS) {
      val operator = tokens[cursorPosition++]
      val outerBase = percentBase
      percentBase = lastGroup
      val term = parseTerm()
      percentBase = outerBase
      expression = if (operator == Token.Operator.PLUS) expression + term else expression - term
    }
    return expression
  }

  private fun parseTerm(): KBigDecimal {
    var expression = parseFactor()

    while (peek() == Token.Operator.MULTIPLY || peek() == Token.Operator.DIVIDE) {
      when {
        moveIfMatched(Token.Operator.MULTIPLY) -> {
          expression = expression.multiply(parseFactor())
        }

        moveIfMatched(Token.Operator.DIVIDE) -> {
          val divisor = parseFactor()
          if (divisor.isEqualTo(KBigDecimal.ZERO)) throw ExpressionException.DivideByZero()

          expression = expression.divide(divisor, scale, roundingMode)
        }
      }
    }
    return expression
  }

  private fun parseFactor(negative: Boolean = false): KBigDecimal {
    checkActive()
    var expr: KBigDecimal? = null

    fun parseGroup(): KBigDecimal {
      val value = parseExpression()
      if (!moveIfMatched(Token.Operator.RIGHT_BRACKET)) throw ExpressionException.BadExpression()
      lastGroup = value
      return value
    }

    fun parseFuncParentheses(): KBigDecimal =
      if (moveIfMatched(Token.Operator.LEFT_BRACKET)) parseGroup() else parseFactor()

    // Unary plus
    if (moveIfMatched(Token.Operator.PLUS)) {
      return parseFactor()
    }

    // Unary minus
    if (moveIfMatched(Token.Operator.MINUS)) {
      return -parseFactor(true)
    }

    if (moveIfMatched(Token.Operator.LEFT_BRACKET)) expr = parseGroup()
    if (moveIfMatched(PERCENT_BASE)) expr = percentBase ?: throw ExpressionException.BadExpression()

    // Numbers
    val possibleNumber = peek()
    // We know that if next token starts with a digit or dot, it can be converted into BigDecimal
    if (possibleNumber.isNotEmpty()) {
      if (Token.Digit.allWithDot.contains(possibleNumber.first().toString())) {
        expr = KBigDecimal(possibleNumber).setScale(scale, roundingMode)
        cursorPosition++
      }
    }

    // PI
    if (moveIfMatched(Token.Const.PI)) {
      expr = KBigDecimalMath.pi(mathContext)
    }

    // e
    if (moveIfMatched(Token.Const.E)) {
      expr = KBigDecimalMath.e(mathContext)
    }

    // sqrt
    if (moveIfMatched(Token.Operator.SQRT)) {
      expr = KBigDecimalMath.sqrt(parseFuncParentheses(), mathContext)
    }

    // sin
    if (moveIfMatched(Token.Func.SIN)) {
      expr = parseFuncParentheses().sin(radianMode, mathContext).rescaleTrig()
    }

    // cos
    if (moveIfMatched(Token.Func.COS)) {
      expr = parseFuncParentheses().cos(radianMode, mathContext).rescaleTrig()
    }

    // tan
    if (moveIfMatched(Token.Func.TAN)) {
      expr = parseFuncParentheses().tan(radianMode, mathContext).rescaleTrig()
    }

    // arsin
    if (moveIfMatched(Token.Func.ARSIN)) {
      expr = parseFuncParentheses().arsin(radianMode, mathContext).rescaleTrig()
    }

    // arcos
    if (moveIfMatched(Token.Func.ARCOS)) {
      expr = parseFuncParentheses().arcos(radianMode, mathContext).rescaleTrig()
    }

    // actan
    if (moveIfMatched(Token.Func.ACTAN)) {
      expr = parseFuncParentheses().artan(radianMode, mathContext).rescaleTrig()
    }

    // ln
    if (moveIfMatched(Token.Func.LN)) {
      expr = parseFuncParentheses().ln(mathContext)
    }

    // log
    if (moveIfMatched(Token.Func.LOG)) {
      expr = parseFuncParentheses().log(mathContext)
    }

    // exp
    if (moveIfMatched(Token.Func.EXP)) {
      expr = parseFuncParentheses().exp(mathContext)
    }

    // Power
    if (moveIfMatched(Token.Operator.POWER)) {
      val factor = parseFactor()
      if (expr == null) throw ExpressionException.BadExpression()
      if (expr.isEqualTo(KBigDecimal.ZERO) && factor.isEqualTo(KBigDecimal.ZERO)) {
        throw ExpressionException.BadExpression()
      }

      expr = KBigDecimalMath.pow(expr, factor, mathContext)
    }

    // Modulo
    if (moveIfMatched(Token.Operator.MODULO)) {
      if (expr == null) throw ExpressionException.BadExpression()
      expr = expr.remainder(parseFactor())
    }

    // Factorial
    if (moveIfMatched(Token.Operator.FACTORIAL)) {
      if (expr == null) throw ExpressionException.BadExpression()
      if (negative) throw ExpressionException.FactorialCalculation()
      expr = expr.factorial(checkActive)
    }

    if (expr == null) throw ExpressionException.BadExpression()
    return expr
  }

  // rescale to avoid precision loss when evaluating special cases in trigonometry
  private fun KBigDecimal.rescaleTrig(): KBigDecimal =
    this.setScale(mathContext.precision, KRoundingMode.HALF_EVEN)
}

private const val TRIG_SCALE = 100
