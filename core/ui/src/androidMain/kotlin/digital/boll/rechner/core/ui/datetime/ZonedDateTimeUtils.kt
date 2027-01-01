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

package digital.boll.rechner.core.ui.datetime

import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import java.util.*
import kotlin.math.absoluteValue

/**
 * Formats date time into something like:
 *
 * 23:59 or 11:59 AM
 *
 * [is24Hour] selects the clock format.
 *
 * @return Formatted string
 * @see RechnerDateTimeFormatter.time24
 * @see RechnerDateTimeFormatter.time12Full
 */
fun ZonedDateTime.formatTime(locale: Locale, is24Hour: Boolean): String =
  if (is24Hour) {
    format(RechnerDateTimeFormatter.time24(locale))
  } else {
    format(RechnerDateTimeFormatter.time12Full(locale))
  }

/**
 * Formats date time into something like:
 *
 * 23 or 11
 *
 * [is24Hour] selects the clock format.
 *
 * @return Formatted string
 * @see RechnerDateTimeFormatter.time24Hours
 * @see RechnerDateTimeFormatter.time12Hours
 */
fun ZonedDateTime.formatTimeHours(locale: Locale, is24Hour: Boolean): String =
  if (is24Hour) {
    format(RechnerDateTimeFormatter.time24Hours(locale))
  } else {
    format(RechnerDateTimeFormatter.time12Hours(locale))
  }

/** @see RechnerDateTimeFormatter.timeMinutes */
fun ZonedDateTime.formatTimeMinutes(locale: Locale): String =
  format(RechnerDateTimeFormatter.timeMinutes(locale))

/** @see RechnerDateTimeFormatter.time12AmPm */
fun ZonedDateTime.formatTimeAmPm(locale: Locale): String =
  format(RechnerDateTimeFormatter.time12AmPm(locale))

/** @see RechnerDateTimeFormatter.dateWeekDayMonthYear */
fun ZonedDateTime.formatDateWeekDayMonthYear(locale: Locale): String =
  format(RechnerDateTimeFormatter.dateWeekDayMonthYear(locale, year))

/** @see RechnerDateTimeFormatter.zone */
fun ZonedDateTime.formatZone(locale: Locale): String = format(RechnerDateTimeFormatter.zone(locale))

/** @see RechnerDateTimeFormatter.dateDayMonthYear */
fun ZonedDateTime.formatDateDayMonthYear(locale: Locale): String =
  format(RechnerDateTimeFormatter.dateDayMonthYear(locale, year))

fun ZonedDateTime.formatOffset(
  currentTime: ZonedDateTime,
  hourShort: String,
  minuteLabel: String,
  tomorrowLabel: String,
  yesterdayLabel: String,
  locale: Locale,
): String? {
  val offsetFixed = ChronoUnit.SECONDS.between(currentTime, this)
  var resultBuffer = ""

  // Add a positive/negative prefix symbol
  resultBuffer +=
    when {
      offsetFixed > 0 -> "+"
      offsetFixed < 0 -> "-"
      else -> return null
    }

  val absoluteOffset = offsetFixed.absoluteValue

  // Formatted hours and minutes
  val hour = absoluteOffset / 3600
  val minute = absoluteOffset % 3600 / 60

  if (hour != 0L) {
    resultBuffer += "${hour}${hourShort}"
  }

  if (minute != 0L) {
    if (hour != 0L) resultBuffer += " "
    resultBuffer += "${minute}${minuteLabel}"
  }

  when (ChronoUnit.DAYS.between(currentTime.toLocalDate(), toLocalDate())) {
    0L -> Unit
    1L -> resultBuffer += ", ${tomorrowLabel.lowercase(locale)}"
    -1L -> resultBuffer += ", ${yesterdayLabel.lowercase(locale)}"
    else -> resultBuffer += ", ${formatDateDayMonthYear(locale)}"
  }

  return resultBuffer
}
