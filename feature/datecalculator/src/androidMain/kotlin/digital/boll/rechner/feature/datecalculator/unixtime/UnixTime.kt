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

package digital.boll.rechner.feature.datecalculator.unixtime

import java.math.BigInteger
import java.time.Instant

internal enum class TimestampUnit(val nanos: Long) {
  SECONDS(1_000_000_000),
  MILLISECONDS(1_000_000),
  MICROSECONDS(1_000),
  NANOSECONDS(1),
}

internal sealed interface TimestampResult {
  data object Empty : TimestampResult

  data object NotANumber : TimestampResult

  data object OutOfRange : TimestampResult

  data class Valid(val instant: Instant, val unit: TimestampUnit, val detectedFromDigits: Int?) :
    TimestampResult
}

internal fun detectUnit(digitCount: Int): TimestampUnit =
  when {
    digitCount <= 10 -> TimestampUnit.SECONDS
    digitCount <= 13 -> TimestampUnit.MILLISECONDS
    digitCount <= 16 -> TimestampUnit.MICROSECONDS
    else -> TimestampUnit.NANOSECONDS
  }

private val wholeNumber = Regex("-?\\d+")
private val nanosPerSecond = BigInteger.valueOf(1_000_000_000)

internal fun parseTimestamp(raw: String, unit: TimestampUnit?): TimestampResult {
  val text = raw.trim()
  if (text.isEmpty()) return TimestampResult.Empty
  if (!wholeNumber.matches(text)) return TimestampResult.NotANumber

  val digitCount = text.removePrefix("-").length
  val chosen = unit ?: detectUnit(digitCount)
  val nanos = BigInteger(text).multiply(BigInteger.valueOf(chosen.nanos))
  val (seconds, nanoAdjustment) = nanos.divideAndRemainder(nanosPerSecond)
  val instant =
    try {
      Instant.ofEpochSecond(seconds.longValueExact(), nanoAdjustment.toLong())
    } catch (e: ArithmeticException) {
      return TimestampResult.OutOfRange
    } catch (e: java.time.DateTimeException) {
      return TimestampResult.OutOfRange
    }
  return TimestampResult.Valid(instant, chosen, if (unit == null) digitCount else null)
}
