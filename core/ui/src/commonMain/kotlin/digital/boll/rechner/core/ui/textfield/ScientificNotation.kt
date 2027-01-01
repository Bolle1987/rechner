/*
 * Rechner
 * Copyright (c) 2027 Bolle - https://github.com/Bolle1987
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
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

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.forEachChangeReversed
import androidx.compose.runtime.Stable
import androidx.compose.ui.text.TextRange
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.common.expandScientificNumber

@Stable
data class ScientificNotation(
  private val decimalSeparators: String = Token.PERIOD + Token.COMMA,
  private val groupingSeparator: String = "",
  private val exponentLetters: String = "Ee",
  private val wholeNumbersOnly: Boolean = false,
) {
  private val number: Regex = run {
    val mantissa = "0-9" + (decimalSeparators + groupingSeparator).map { "\\$it" }.joinToString("")
    // Without the lookbehind and "++", a long number without an exponent takes quadratic time.
    Regex("(?<![$mantissa])([$mantissa]++)[$exponentLetters]([+\\-−–—]?)([0-9]+)")
  }

  private val exponentSuffix = Regex("[0-9.,]*[$exponentLetters]")

  internal fun continuesUnfinishedNumber(input: CharSequence, start: Int, inserted: String): Boolean {
    if (inserted.length < 3) return false
    val end = start + inserted.length
    if (end < input.length && exponentSuffix.matchesAt(input, end)) {
      val text = inserted.trimEnd().trimEnd('.', ',').trimEnd()
      if (number.findAll(text).lastOrNull()?.range?.last == text.lastIndex) return true
    }
    if (start == 0) return false
    var digitsStart = start
    while (digitsStart > 0 && input[digitsStart - 1] in '0'..'9') digitsStart--
    val afterExponent = digitsStart > 0 && input[digitsStart - 1] in exponentLetters
    val afterSign =
      digitsStart >= 2 && input[digitsStart - 1] in "+-−–—" && input[digitsStart - 2] in exponentLetters
    if (!afterExponent && !afterSign && input[start - 1] !in ".,") return false
    val text = inserted.trimStart()
    val offset = if (input[start - 1] in exponentLetters && text.isNotEmpty() && text.first() in "+-−–—") 1 else 0
    return number.matchesAt(text, offset)
  }

  fun expand(text: String): String? = expand(text, rejectUnderflow = false)

  private fun expand(text: String, rejectUnderflow: Boolean): String? = buildString {
    var copied = 0
    for (match in number.findAll(text)) {
      val (mantissa, sign, exponent) = match.destructured
      val plainMantissa = mantissa.toPlainMantissa() ?: continue
      val end = match.range.last + 1
      var following = end
      while (following < text.length && text[following].isWhitespace()) following++
      val next = text.getOrNull(following)
      val punctuation = next == '.' || next == ','
      if (punctuation && following != text.indexOfLast { !it.isWhitespace() }) return null
      if (next != null && next in exponentLetters && text.getOrNull(following + 1)?.isLetter() != true) return null
      var expanded = expandScientificNumber(plainMantissa, sign.isNotEmpty() && sign != "+", exponent) ?: return null
      if (rejectUnderflow && expanded == "0" && plainMantissa.any { it in '1'..'9' }) return null
      if (wholeNumbersOnly) {
        if (expanded.startsWith("0.")) return null
        expanded = expanded.substringBefore(Token.PERIOD)
      }
      append(text, copied, match.range.first)
      append(expanded.replace(Token.PERIOD, decimalSeparators.take(1)))
      copied = if (punctuation) following + 1 else end
    }
    append(text, copied, text.length)
  }

  fun expandNumber(text: String): String? {
    var plain = text.replace(groupingSpace, "")
    if (wholeNumbersOnly) plain = plain.replace(groupedThousands, "$1$2")
    val expanded = expand(plain.withPlainSeparators(), rejectUnderflow = true) ?: return null
    return if (wholeNumbersOnly) expanded.substringBefore(Token.PERIOD) else expanded
  }

  private fun String.toPlainMantissa(): String? {
    val plain =
      if (decimalSeparators.length > 1) withPlainSeparators()
      else replace(groupingSeparator, "").replace(decimalSeparators, Token.PERIOD)
    return plain.takeIf { it.any { char -> char in '0'..'9' } && it.count { char -> char == '.' } <= 1 }
  }

  internal companion object {
    const val GROUPING_SPACES = " \\u00A0\\u2009\\u202F'’"
    private val groupingSpace = Regex("(?<=[0-9])[$GROUPING_SPACES](?=[0-9]{3}(?![0-9]))")
    private val groupedThousands = Regex("(?<![0-9.,])([1-9][0-9]{0,2})[.,]([0-9]{3})(?![0-9Ee]|[.,][0-9])")
  }
}

private fun String.withPlainSeparators(): String {
  val separators = indices.filter { this[it] == '.' || this[it] == ',' }
  val beforeDigits = separators.filter { getOrNull(it + 1) in '0'..'9' && (it == 0 || !this[it - 1].isLetter()) }
  val decimal =
    if (beforeDigits.isEmpty()) separators.firstOrNull { length == 1 || getOrNull(it - 1) in '0'..'9' }
    else beforeDigits.last().takeIf { last -> beforeDigits.count { this[it] == this[last] } == 1 }
  return buildString {
    this@withPlainSeparators.forEachIndexed { index, char ->
      if (index == decimal) append('.') else if (char != '.' && char != ',') append(char)
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
fun TextFieldBuffer.insertedRanges(): List<TextRange> = buildList {
  changes.forEachChangeReversed { range, _ -> add(range) }
}

internal fun TextFieldBuffer.expandInsertedNumbers(notation: ScientificNotation): Boolean =
  insertedRanges().all { range ->
    val inserted = asCharSequence().substring(range.min, range.max)
    if (notation.continuesUnfinishedNumber(asCharSequence(), range.min, inserted)) return@all false
    val expanded = notation.expandNumber(inserted)
    if (expanded != null && expanded != inserted) replace(range.min, range.max, expanded)
    expanded != null
  }
