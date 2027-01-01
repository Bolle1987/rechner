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

import android.text.format.DateFormat
import java.time.format.DateTimeFormatter
import java.util.Locale

internal data object RechnerDateTimeFormatter {
  /** 23:59 */
  fun time24(locale: Locale): DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", locale)

  fun time12Full(locale: Locale): DateTimeFormatter =
    DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "hmma"), locale)

  /** 23 */
  fun time24Hours(locale: Locale): DateTimeFormatter = DateTimeFormatter.ofPattern("HH", locale)

  fun time12Hours(locale: Locale): DateTimeFormatter = DateTimeFormatter.ofPattern("h", locale)

  /** 59 */
  fun timeMinutes(locale: Locale): DateTimeFormatter = DateTimeFormatter.ofPattern("mm", locale)

  /** AM */
  fun time12AmPm(locale: Locale): DateTimeFormatter = DateTimeFormatter.ofPattern("a", locale)

  fun dateDayMonthYear(locale: Locale, year: Int): DateTimeFormatter = date(locale, "dMMMy", year)

  fun dateWeekDayMonthYear(locale: Locale, year: Int): DateTimeFormatter =
    date(locale, "EEEdMMMy", year)

  private fun date(locale: Locale, skeleton: String, year: Int): DateTimeFormatter =
    DateTimeFormatter.ofPattern(
      DateFormat.getBestDateTimePattern(locale, if (year < 1) "G$skeleton" else skeleton),
      locale,
    )

  /** GMT+3 */
  fun zone(locale: Locale): DateTimeFormatter = DateTimeFormatter.ofPattern("O", locale)
}
