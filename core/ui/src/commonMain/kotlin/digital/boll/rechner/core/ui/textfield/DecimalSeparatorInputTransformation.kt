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

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.delete
import androidx.compose.runtime.Stable
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.common.expandScientificNumber

private const val DEFAULT_MAX_LENGTH = 20

@Stable
data class DecimalSeparatorInputTransformation(
  private val decimalSeparator: String,
  private val maxLength: Int = DEFAULT_MAX_LENGTH,
) : InputTransformation {
  private val notation = ScientificNotation()

  override fun TextFieldBuffer.transformInput() {
    if (length == 0) return
    if (!expandInsertedNumbers(notation)) {
      revertAllChanges()
      return
    }
    if (keepExponent(decimalSeparator, maxLength)) return
    var hasSeparator = false
    var cursor = 0
    while (cursor < length) {
      val char = charAt(cursor).toString()
      when {
        char in Token.Digit.all -> cursor++
        (char == Token.PERIOD || char == Token.COMMA) && !hasSeparator -> {
          if (char != decimalSeparator) replace(cursor, cursor + 1, decimalSeparator)
          hasSeparator = true
          cursor++
        }
        else -> delete(cursor, cursor + 1)
      }
    }
    if (length <= maxLength) return
    val text = asCharSequence()
    val edits = insertedRanges()
    if (length < originalText.length && edits.all { it.collapsed }) return
    val lastEdit = edits.firstOrNull()
    if (
      lastEdit == null || lastEdit.max != length || lastEdit.min >= maxLength ||
        text.takeWhile { it in '0'..'9' }.length > maxLength ||
        (text.subSequence(lastEdit.min, maxLength).none { it in '1'..'9' } &&
          text.subSequence(maxLength, length).any { it in '1'..'9' })
    ) {
      revertAllChanges()
    } else {
      delete(maxLength, length)
    }
  }
}

private val exponentDraft = Regex("(-?)([0-9]*+(?:[.,][0-9]*+)?)[Ee]([+−–—-]?)([0-9]*)")

internal fun TextFieldBuffer.keepExponent(
  decimalSeparator: String,
  maxLength: Int = DEFAULT_MAX_LENGTH,
  signed: Boolean = false,
): Boolean {
  val text = asCharSequence()
  if ('E' !in text && 'e' !in text) return false
  val match = exponentDraft.matchEntire(text)
  if (match == null) {
    val replacedAll = insertedRanges().any { it.min == 0 && it.max == length }
    val first = text.indexOfFirst { it.isDigit() }
    val last = text.indexOfLast { it.isDigit() }
    val splitsDigits = first >= 0 && (first + 1 until last).any { text[it] in "Ee" }
    if (
      !splitsDigits &&
        (replacedAll || ('E' !in originalText && 'e' !in originalText)) &&
        text.any { it.isLetter() && it !in "Ee" }
    ) return false
    revertAllChanges()
    return true
  }
  if (length > maxLength || (!signed && text.startsWith('-'))) {
    revertAllChanges()
    return true
  }
  val separator = text.indexOfAny(charArrayOf('.', ','))
  if (separator >= 0 && text[separator] != decimalSeparator.first()) {
    replace(separator, separator + 1, decimalSeparator)
  }
  return true
}

fun CharSequence.toPlainDecimalOrNull(maxLength: Int = DEFAULT_MAX_LENGTH): String? {
  if (none { it.isDigit() }) return null
  val plain = toString().replace(Token.COMMA, Token.PERIOD)
  if ('E' in plain || 'e' in plain) {
    val (prefix, mantissa, sign, exponent) = exponentDraft.matchEntire(plain)?.destructured ?: return null
    if (mantissa.none { it.isDigit() } || exponent.isEmpty()) return null
    val negative = sign.isNotEmpty() && sign != "+"
    val expanded = expandScientificNumber(mantissa, negative, exponent) ?: return null
    if (expanded == "0" && mantissa.any { it in '1'..'9' }) return null
    return (prefix + expanded).takeIf { it.length <= maxLength }
  }
  return when {
    plain.startsWith(Token.PERIOD) -> "0$plain"
    plain.endsWith(Token.PERIOD) -> plain.dropLast(1)
    else -> plain
  }
}
