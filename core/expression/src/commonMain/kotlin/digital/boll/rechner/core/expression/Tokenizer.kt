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

import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.common.expandScientificNumber

internal sealed class TokenizerException(message: String) : Exception(message) {

  class TooManyFractionSymbols : TokenizerException("Number has multiple commas in it")

  class FailedToUnpackNumber : TokenizerException("Unexpected token before percentage")

  class UnknownSymbol : TokenizerException("Unknown symbol")
}

internal fun String.tokenize(checkActive: () -> Unit = {}): List<String> {
  var cursor = 0
  val tokens: MutableList<String> = mutableListOf()

  while (cursor != this.length) {
    checkActive()
    val nextToken = peekTokenAfter(this, cursor) ?: throw TokenizerException.UnknownSymbol()
    cursor += nextToken.length
    if (getOrNull(cursor) == 'E' && nextToken.isDigitToken() && nextToken != ".") {
      cursor++
      val sign = getOrNull(cursor)
      val negative = sign == '−' || sign == '-'
      if (negative || sign == '+') cursor++
      val digits = cursor
      while (cursor < length && this[cursor] in '0'..'9') cursor++
      if (cursor == digits || getOrNull(cursor) == '.') throw TokenizerException.UnknownSymbol()
      tokens.add(
        expandScientificNumber(nextToken, negative, substring(digits, cursor))
          ?: throw ExpressionException.TooBig()
      )
    } else {
      tokens.add(nextToken)
    }
  }

  return tokens.repairLexicon(checkActive)
}

private fun peekTokenAfter(streamOfTokens: String, cursor: Int): String? {
  if (streamOfTokens[cursor] in '0'..'9' || streamOfTokens[cursor] == '.') {
    var end = cursor
    var dots = 0
    while (end < streamOfTokens.length) {
      val char = streamOfTokens[end]
      if (char == '.') {
        if (++dots > 1) throw TokenizerException.TooManyFractionSymbols()
      } else if (char !in '0'..'9') break
      end++
    }
    return streamOfTokens.substring(cursor, end)
  }
  Token.expressionTokens.forEach { token ->
    if (streamOfTokens.startsWith(token, cursor)) return token
  }
  return null
}

private fun MutableList<String>.repairLexicon(checkActive: () -> Unit): List<String> {
  return this.missingClosingBrackets()
    .missingMultiply()
    .unpackAllPercents(checkActive)
    // Expanding adjacent percentages can put two parenthesized expressions next to each other.
    .missingMultiply()
}

private fun MutableList<String>.missingClosingBrackets(): MutableList<String> {
  val leftBracket = this.count { it == Token.Operator.LEFT_BRACKET }
  val rightBrackets = this.count { it == Token.Operator.RIGHT_BRACKET }
  val neededBrackets = leftBracket - rightBrackets

  if (neededBrackets <= 0) return this

  repeat(neededBrackets) { this.add(Token.Operator.RIGHT_BRACKET) }
  return this
}

private fun MutableList<String>.missingMultiply(): MutableList<String> {
  val iterator = this.listIterator()

  while (iterator.hasNext()) {
    val currentToken = iterator.next()

    if (!iterator.hasNext()) break

    // may need a multiplication after one of these
    val isDigit1 = currentToken.isDigitToken()
    val isConst1 = currentToken in Token.Const.all
    val isRightBracket1 = currentToken == Token.Operator.RIGHT_BRACKET
    val isFactorial1 = currentToken == Token.Operator.FACTORIAL
    val canBeFollowedByMultiplyToken = isDigit1 || isConst1 || isRightBracket1 || isFactorial1
    if (canBeFollowedByMultiplyToken) {
      val nextToken = this[iterator.nextIndex()]

      // needs a multiply symbol between tokens if one of these
      val isLeftBracket2 = nextToken == Token.Operator.LEFT_BRACKET
      val isFunction2 = nextToken in Token.Func.all
      val isConst2 = nextToken in Token.Const.all
      val isSqrt2 = nextToken == Token.Operator.SQRT
      val isDigit2 = nextToken.isDigitToken()

      val canHaveMultiplyBefore = isLeftBracket2 || isFunction2 || isConst2 || isSqrt2 || isDigit2
      if (canHaveMultiplyBefore) {
        iterator.add(Token.Operator.MULTIPLY)
      }
    }
  }

  return this
}

internal const val PERCENT_BASE = "base"

private val signs = setOf(Token.Operator.PLUS, Token.Operator.MINUS)

private val tokensBeforeSign =
  setOf(
    Token.Operator.PLUS,
    Token.Operator.MINUS,
    Token.Operator.LEFT_BRACKET,
    Token.Operator.MULTIPLY,
    Token.Operator.DIVIDE,
    Token.Operator.POWER,
    Token.Operator.MODULO,
  )

private fun List<String>.signsBefore(pos: Int): List<String> {
  var start = pos
  while (start > 0 && this[start - 1] in signs && (start == 1 || this[start - 2] in tokensBeforeSign)) start--
  return subList(start, pos)
}

private fun MutableList<String>.unpackAllPercents(checkActive: () -> Unit): MutableList<String> {
  var index = 0
  while (index < size) {
    if (this[index] != Token.Operator.PERCENT) {
      index++
      continue
    }
    checkActive()
    val start = index - getExpressionBefore(index - 1).size
    val operator = start - 1 - signsBefore(start).size
    val suffix = mutableListOf(Token.Operator.DIVIDE, "100")
    if (getOrNull(operator) in signs) {
      val base = getExpressionBefore(operator - 1)
      suffix.add(Token.Operator.MULTIPLY)
      suffix.add(Token.Operator.LEFT_BRACKET)
      suffix.addAll(signsBefore(operator - base.size))
      if (base.first() == Token.Operator.LEFT_BRACKET) {
        suffix.add(PERCENT_BASE)
        suffix.addAll(base.takeLastWhile { it == Token.Operator.FACTORIAL })
      } else {
        suffix.addAll(base)
      }
      suffix.add(Token.Operator.RIGHT_BRACKET)
    }
    suffix.add(Token.Operator.RIGHT_BRACKET)
    removeAt(index)
    add(start, Token.Operator.LEFT_BRACKET)
    addAll(index + 1, suffix)
    index += 1 + suffix.size
  }
  return this
}

/**
 * Extracts the number, bracketed expression, or factorial ending at [pos].
 *
 * Example ([pos] is indicated with '|'):
 * - 123456| -> 123456
 * - 132.5+(14)|% -> (14)
 * - 132.5+(15+4)|% -> (15+4)
 * - 132.5+(15+4)%| -> throws [TokenizerException.FailedToUnpackNumber]
 */
internal fun List<String>.getExpressionBefore(pos: Int): List<String> {
  val tokenInFront = this[pos]

  // Just number
  if (tokenInFront.isDigitToken()) return listOf(tokenInFront)

  val validTokenInFront =
    tokenInFront == Token.Operator.RIGHT_BRACKET || tokenInFront == Token.Operator.FACTORIAL
  if (!validTokenInFront) throw TokenizerException.FailedToUnpackNumber()

  var cursor = pos
  var leftBrackets = 0
  var rightBrackets = 0

  // Start walking left until we get balanced brackets
  while (cursor >= 0) {
    val currentToken = this[cursor]
    if (currentToken == Token.Operator.LEFT_BRACKET) leftBrackets++
    if (currentToken == Token.Operator.RIGHT_BRACKET) rightBrackets++
    if (leftBrackets == rightBrackets && currentToken != Token.Operator.FACTORIAL) break
    cursor--
  }

  // +1 because subList end is exclusive
  return this.subList(cursor.coerceAtLeast(0), pos + 1)
}

/**
 * Digit tokens can be found by checking first symbol.
 * - 123456 is a digit token
 * - 123.456 is a digit token
 * - .456 is a digit token
 */
private fun String.isDigitToken(): Boolean = first().toString() in Token.Digit.allWithDot
