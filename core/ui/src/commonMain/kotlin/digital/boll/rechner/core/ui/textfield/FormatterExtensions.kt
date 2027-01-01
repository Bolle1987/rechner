/*
 * Unitto is a calculator for Android
 * Copyright (c) 2023-2026 Elshan Agaev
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

import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.common.Token

fun String.formatExpression(formatterSymbols: FormatterSymbols): String {
  if (isEmpty()) return this

  return if (Token.DisplayOnly.FRACTION in this) {
    formatFraction(formatterSymbols)
  } else {
    formatExpressionNoFraction(formatterSymbols)
  }
}

private fun String.formatFraction(formatterSymbols: FormatterSymbols): String {
  // Only format integral part
  val splitFractional = this.split(" ")
  // No integral part
  if (splitFractional.size != 2) return this

  val formattedWholeNumber = splitFractional[0].formatNumber(formatterSymbols)
  val formattedFractionalPart = splitFractional[1]
  return "$formattedWholeNumber $formattedFractionalPart"
}

private fun String.formatExpressionNoFraction(formatterSymbols: FormatterSymbols): String {
  var input = buildString(length) {
    var from = 0
    this@formatExpressionNoFraction.findNumbers { start, end ->
      appendRange(this@formatExpressionNoFraction, from, start)
      append(this@formatExpressionNoFraction.substring(start, end).formatNumber(formatterSymbols))
      from = end
    }
    appendRange(this@formatExpressionNoFraction, from, this@formatExpressionNoFraction.length)
  }

  Token.alternativeSpellings.forEach { (token, alternatives) ->
    alternatives.forEach { alternative -> input = input.replace(alternative, token) }
  }

  return input
}

internal fun String.formatNumber(formatterSymbols: FormatterSymbols): String {
  if (this.any { it.isLetter() }) return this

  val firstPart = this.takeWhile { it != '.' }
  val remainingPart = this.removePrefix(firstPart)

  val output =
    when {
      firstPart.length <= 3 -> firstPart
      formatterSymbols.indianGrouping ->
        firstPart
          .dropLast(3)
          .reversed()
          .chunked(2)
          .joinToString(formatterSymbols.groupingSeparator)
          .reversed()
          .plus(formatterSymbols.groupingSeparator)
          .plus(firstPart.takeLast(3))
      else ->
        firstPart
          .reversed()
          .chunked(3)
          .joinToString(formatterSymbols.groupingSeparator)
          .reversed()
    }

  return output.plus(remainingPart.replace(".", formatterSymbols.decimalSeparator))
}

internal fun CharSequence.findNumbers(onFind: (startIndex: Int, endIndex: Int) -> Unit) {
  var index = 0
  while (index < length) {
    val start = index
    var dots = 0
    while (index < length && (this[index] in '0'..'9' || this[index] == '.')) {
      if (this[index] == '.') dots++
      index++
    }
    if (index == start) {
      index++
      continue
    }
    if (dots <= 1) onFind(start, index)
    if (getOrNull(index) == 'E') {
      index++
      when (getOrNull(index)) {
        '+', '-', '−' -> index++
      }
      while (index < length && this[index] in '0'..'9') index++
    }
  }
}
