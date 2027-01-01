/*
 * Unitto is a calculator for Android
 * Copyright (c) 2024-2025 Elshan Agaev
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

package digital.boll.rechner.core.ui.textfield

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.delete
import androidx.compose.runtime.Stable
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.common.KBigDecimal
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.common.trimZeros

/**
 * - Removes formatter symbol (for the expression evaluator)
 * - Replaces alternative spellings with tokens (for the expression evaluator)
 * - Allows only legal tokens
 * - Fixes cursor position
 */
@Stable
data class ExpressionInputTransformation(private val formatterSymbols: FormatterSymbols) :
  InputTransformationWithReplacement {
  private val notation =
    ScientificNotation(
      decimalSeparators = formatterSymbols.decimalSeparator,
      groupingSeparator = formatterSymbols.groupingSeparator,
      exponentLetters = "E",
    )

  private val exponentLetters = Regex("E+")

  override fun TextFieldBuffer.transformInput() =
    transformInputWithReplacements(legalTokens, replacementMap) { text, start ->
      if (notation.continuesUnfinishedNumber(asCharSequence(), start, text)) return@transformInputWithReplacements null
      notation.expand(text)?.let { expanded ->
        exponentLetters.replace(expanded) { match ->
          val before = expanded.getOrNull(match.range.first - 1)
          val after = expanded.getOrNull(match.range.last + 1)
          if (before?.isLetter() == true || after?.isLetter() == true) "" else match.value
        }
      }
    }

  override val legalTokens =
    listOf(
      Token.Func.ARCOS_BRACKET,
      Token.Func.ARSIN_BRACKET,
      Token.Func.ACTAN_BRACKET,
      Token.Func.SIN_BRACKET,
      Token.Func.COS_BRACKET,
      Token.Func.TAN_BRACKET,
      Token.Func.LOG_BRACKET,
      Token.Func.EXP_BRACKET,
      Token.Func.LN_BRACKET,
      Token.Digit.DOT,
      Token.Digit.DIGIT_0,
      Token.Digit.DIGIT_1,
      Token.Digit.DIGIT_2,
      Token.Digit.DIGIT_3,
      Token.Digit.DIGIT_4,
      Token.Digit.DIGIT_5,
      Token.Digit.DIGIT_6,
      Token.Digit.DIGIT_7,
      Token.Digit.DIGIT_8,
      Token.Digit.DIGIT_9,
      Token.Operator.MINUS,
      Token.Operator.DIVIDE,
      Token.Operator.MULTIPLY,
      Token.Operator.PLUS,
      Token.Operator.LEFT_BRACKET,
      Token.Operator.RIGHT_BRACKET,
      Token.Operator.POWER,
      Token.Operator.FACTORIAL,
      Token.Operator.MODULO,
      Token.Operator.PERCENT,
      Token.Operator.SQRT,
      Token.Const.PI,
      Token.Const.E,
      "E",
    )

  override val replacementMap =
    mapOf(
      formatterSymbols.groupingSeparator to "",
      "arcos(" to Token.Func.ARCOS_BRACKET,
      "arsin(" to Token.Func.ARSIN_BRACKET,
      "actan(" to Token.Func.ACTAN_BRACKET,
      formatterSymbols.decimalSeparator to Token.Digit.DOT,
      "-" to Token.Operator.MINUS,
      "–" to Token.Operator.MINUS,
      "—" to Token.Operator.MINUS,
      "/" to Token.Operator.DIVIDE,
      "*" to Token.Operator.MULTIPLY,
      "•" to Token.Operator.MULTIPLY,
      "·" to Token.Operator.MULTIPLY,
      "⋅" to Token.Operator.MULTIPLY,
    )
}

/**
 * - Allow only [Token.Digit.all] and the letters A to F. No fractional symbols
 * - Replaces lowercase letters with uppercase
 *
 * @see TextFieldBuffer.transformInputWithReplacements
 */
@Stable
data object NumberBaseInputTransformation : InputTransformationWithReplacement {
  private val notation = ScientificNotation(wholeNumbersOnly = true)
  private val singleNumber = Regex("\\s*[+\\-−–—]?[0-9.,${ScientificNotation.GROUPING_SPACES}]+([Ee][+\\-−–—][0-9]+[.,]?)?\\s*")

  override fun TextFieldBuffer.transformInput() =
    transformInputWithReplacements(legalTokens, replacementMap) { text, _ ->
      if (singleNumber.matches(text)) notation.expandNumber(text) else text
    }

  override val legalTokens =
    listOf(
      Token.Digit.DIGIT_0,
      Token.Digit.DIGIT_1,
      Token.Digit.DIGIT_2,
      Token.Digit.DIGIT_3,
      Token.Digit.DIGIT_4,
      Token.Digit.DIGIT_5,
      Token.Digit.DIGIT_6,
      Token.Digit.DIGIT_7,
      Token.Digit.DIGIT_8,
      Token.Digit.DIGIT_9,
      Token.Letter.LETTER_A,
      Token.Letter.LETTER_B,
      Token.Letter.LETTER_C,
      Token.Letter.LETTER_D,
      Token.Letter.LETTER_E,
      Token.Letter.LETTER_F,
    )

  override val replacementMap =
    mapOf(
      "a" to Token.Letter.LETTER_A,
      "b" to Token.Letter.LETTER_B,
      "c" to Token.Letter.LETTER_C,
      "d" to Token.Letter.LETTER_D,
      "e" to Token.Letter.LETTER_E,
      "f" to Token.Letter.LETTER_F,
    )
}

/**
 * - Allow any digit
 * - Allow using any fractional symbol as input ([Token.COMMA] and [Token.PERIOD]), but only if
 *   [allowFraction] is True
 * - Limit using [maxValue]
 */
@Stable
data class UnexpectedDigitsInputTransformation(
  private val maxValue: Double,
  private val allowFraction: Boolean,
) : InputTransformation {
  private val notation = ScientificNotation(wholeNumbersOnly = !allowFraction)

  override fun TextFieldBuffer.transformInput() {
    if (length == 0) return
    if (!expandInsertedNumbers(notation)) {
      revertAllChanges()
      return
    }
    if (keepExponent(Token.PERIOD)) return
    var cursor = 0
    while (cursor < length) {
      val char = charAt(cursor).toString()

      val legalToken =
        when (char) {
          in Token.Digit.all -> true
          Token.PERIOD -> allowFraction
          Token.COMMA -> {
            if (allowFraction) {
              replace(cursor, cursor + Token.PERIOD.length, Token.PERIOD)
            }
            allowFraction
          }
          else -> false
        }

      if (legalToken) {
        cursor++
      } else {
        delete(cursor, cursor + 1)
      }
    }

    val value = this.toString().toDoubleOrNull() ?: return
    if (value > maxValue) {
      val maxValueBD = KBigDecimal(maxValue)
      replace(0, length, maxValueBD.trimZeros().toPlainString())
    }
  }
}

@Stable
data class TimestampInputTransformation(private val maxLength: Int) : InputTransformation {
  private val notation = ScientificNotation(wholeNumbersOnly = true)

  override fun TextFieldBuffer.transformInput() {
    if (length == 0) return
    if (!expandInsertedNumbers(notation)) {
      revertAllChanges()
      return
    }
    if (keepExponent(Token.PERIOD, maxLength, signed = true)) return
    var cursor = 0
    while (cursor < length) {
      when (charAt(cursor)) {
        in '0'..'9', '-' -> cursor++
        '−', '–', '—' -> {
          replace(cursor, cursor + 1, "-")
          cursor++
        }
        else -> delete(cursor, cursor + 1)
      }
    }
    if (length > maxLength) revertAllChanges()
  }
}

private fun TextFieldBuffer.transformInputWithReplacements(
  legalTokens: List<String>,
  replacementMap: Map<String, String>,
  expandNumbers: (String, Int) -> String?,
) {
  if (length == 0) return

  val isTextChanged = this.toString() != originalText.toString()
  if (isTextChanged) {
    for (range in insertedRanges()) {
      val textAfter = length - range.max
      val inserted = asCharSequence().substring(range.min, range.max)
      val expanded = expandNumbers(inserted, range.min)
      if (expanded == null) {
        revertAllChanges()
        return
      }
      if (expanded != inserted) replace(range.min, range.max, expanded)
      replaceTokens(range.min, textAfter, replacementMap)
    }

    var cursor = 0

    while (cursor < length) {
      val matched = matchLegalToken(cursor, length - cursor, legalTokens)

      if (matched == null) {
        // illegal token
        delete(cursor, cursor + 1)
      } else {
        cursor += matched.length
      }
    }
  }

  val fixedSelection = this.fixTextRange()
  selection = fixedSelection
}

private fun TextFieldBuffer.replaceTokens(
  start: Int,
  textAfter: Int,
  replacementMap: Map<String, String>,
) {
  var cursor = start
  while (cursor < length - textAfter) {
    val replaced = matchAndReplaceToken(cursor, length - textAfter - cursor, replacementMap)
    cursor += replaced?.length ?: 1
  }
}

private fun TextFieldBuffer.matchLegalToken(
  cursor: Int,
  charsLeft: Int,
  legalTokens: List<String>,
): String? {
  for (legalToken in legalTokens) {
    if (legalToken.length > charsLeft) continue
    val charsInFront = getCharsInFront(cursor, legalToken.length)
    if (charsInFront == legalToken) {
      // matched, move on
      return legalToken
    }
  }
  return null
}

private fun TextFieldBuffer.matchAndReplaceToken(
  cursor: Int,
  charsLeft: Int,
  replacementMap: Map<String, String>,
): String? {
  for ((alternative, replacement) in replacementMap) {
    if (alternative.length > charsLeft) continue
    val charsInFront = getCharsInFront(cursor, alternative.length)
    if (charsInFront == alternative) {
      replace(cursor, cursor + alternative.length, replacement)
      return replacement
    }
  }
  return null
}

private fun TextFieldBuffer.getCharsInFront(cursor: Int, count: Int): String {
  var charsInFront = ""
  repeat(count) { charsInFront += charAt(cursor + it) }
  return charsInFront
}

private interface InputTransformationWithReplacement : InputTransformation {
  /** Allowed tokens. Order matters, longest first. */
  val legalTokens: List<String>
  /** Order matters, longest first. */
  val replacementMap: Map<String, String>
}
