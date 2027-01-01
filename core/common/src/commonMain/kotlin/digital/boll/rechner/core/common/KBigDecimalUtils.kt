/*
 * Unitto is a calculator for Android
 * Copyright (c) 2022-2025 Elshan Agaev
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

package digital.boll.rechner.core.common

import kotlin.math.max

const val MAX_SCALE: Int = 1_000

const val MAX_PRECISION: Int = 15

val maxCalculationResult: KBigDecimal = KBigDecimal.valueOf(Double.MAX_VALUE)

private val MAX_WHOLE_DIGITS = maxCalculationResult.toPlainString().length

fun expandScientificNumber(mantissa: String, negativeExponent: Boolean, exponentDigits: String): String? {
  if (mantissa.none { it in '1'..'9' }) return Token.Digit.DIGIT_0
  val exponent = (exponentDigits.toIntOrNull() ?: Int.MAX_VALUE).let { if (negativeExponent) -it else it }
  val whole = mantissa.substringBefore('.').trimStart('0')
  val fraction = mantissa.substringAfter('.', "")
  val wholeDigits =
    exponent.toLong() + if (whole.isEmpty()) -fraction.takeWhile { it == '0' }.length else whole.length
  if (wholeDigits > MAX_WHOLE_DIGITS) return null
  if (wholeDigits < -MAX_SCALE) return Token.Digit.DIGIT_0

  val value = KBigDecimal("${mantissa}E$exponent")
  if (value.isGreaterThan(maxCalculationResult)) return null
  val rounded = if (value.scale() > MAX_SCALE) value.setMaxScale() else value
  return rounded.trimZeros().toPlainString()
}

fun KBigDecimal.toFormattedString(scale: Int): String =
  this.setMinimumRequiredScale(scale).trimZeros().toPlainString()

/** Removes all trailing zeroes. */
fun KBigDecimal.trimZeros(): KBigDecimal =
  if (this.isEqualTo(KBigDecimal.ZERO)) KBigDecimal.ZERO else this.stripTrailingZeros()

/**
 * Uses [compareTo], ignores scale differences.
 *
 * @param bd BigDecimal to which this BigDecimal is to be compared.
 * @return `true` if [compareTo] returned 0
 */
fun KBigDecimal.isEqualTo(bd: KBigDecimal): Boolean = compareTo(bd) == 0

/**
 * Uses [compareTo], ignores scale differences.
 *
 * @param bd BigDecimal to which this BigDecimal is to be compared.
 * @return `true` if [compareTo] returned 1
 */
fun KBigDecimal.isGreaterThan(bd: KBigDecimal): Boolean = compareTo(bd) == 1

/**
 * Uses [compareTo], ignores scale differences.
 *
 * @param bd BigDecimal to which this BigDecimal is to be compared.
 * @return `true` if [compareTo] returned -1
 */
fun KBigDecimal.isLessThan(bd: KBigDecimal): Boolean = compareTo(bd) == -1

fun KBigDecimal.setMaxScale(): KBigDecimal = setScale(MAX_SCALE, KRoundingMode.HALF_EVEN)

internal fun KBigDecimal.setMinimumRequiredScale(prefScale: Int): KBigDecimal {
  // values without scale do not need rescaling. 123 => 123 (will not add trailing zeroes)
  if (this.scale() <= 0) return this
  val absValue = this.abs()
  if (absValue.isLessThan(KBigDecimal.ONE)) {
    // remainder returns 0.01234. Need to use substring to skip "0." part
    val fractionalPart = absValue.remainder(KBigDecimal.ONE).toPlainString().substring(2)
    // No non-zero digit gives -1; adding one leaves scale zero.
    val scaleToShowFirstNonZeroDigit = fractionalPart.indexOfFirst { char -> char != '0' } + 1
    val scaleToSet = max(prefScale, scaleToShowFirstNonZeroDigit)
    return setScale(scaleToSet, KRoundingMode.HALF_EVEN)
  } else {
    return setScale(prefScale, KRoundingMode.HALF_EVEN)
  }
}
