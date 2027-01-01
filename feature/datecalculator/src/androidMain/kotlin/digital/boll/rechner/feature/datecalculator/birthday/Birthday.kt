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

package digital.boll.rechner.feature.datecalculator.birthday

import java.time.LocalDate
import java.time.Period
import java.time.temporal.ChronoUnit

internal enum class Milestone(val years: Long = 0, val days: Long = 0) {
  YEARS_18(years = 18),
  YEARS_30(years = 30),
  YEARS_50(years = 50),
  DAYS_10000(days = 10_000),
  YEARS_100(years = 100),
}

internal data class MilestoneDate(val milestone: Milestone, val date: LocalDate, val daysFromToday: Long)

internal sealed interface BirthdayResult {
  data class Future(val birth: LocalDate, val daysUntil: Long) : BirthdayResult

  data class Born(
    val birth: LocalDate,
    val age: Period,
    val nextBirthday: LocalDate,
    val daysUntilNext: Long,
    val nextAge: Int,
    val totalDays: Long,
    val totalWeeks: Long,
    val totalMonths: Long,
    val totalHours: Long,
    val milestones: List<MilestoneDate>,
  ) : BirthdayResult
}

/** In common years, withYear() moves a February 29 birthday to February 28. */
internal fun birthday(birth: LocalDate, today: LocalDate): BirthdayResult {
  if (birth.isAfter(today)) return BirthdayResult.Future(birth, ChronoUnit.DAYS.between(today, birth))

  val age = Period.between(birth, today)
  var next = birth.withYear(today.year)
  if (!next.isAfter(today)) next = birth.withYear(today.year + 1)
  val totalDays = ChronoUnit.DAYS.between(birth, today)

  return BirthdayResult.Born(
    birth = birth,
    age = age,
    nextBirthday = next,
    daysUntilNext = ChronoUnit.DAYS.between(today, next),
    nextAge = next.year - birth.year,
    totalDays = totalDays,
    totalWeeks = totalDays / 7,
    totalMonths = age.toTotalMonths(),
    totalHours = totalDays * 24,
    milestones =
      Milestone.entries.map { milestone ->
        val date = birth.plusYears(milestone.years).plusDays(milestone.days)
        MilestoneDate(milestone, date, ChronoUnit.DAYS.between(today, date))
      },
  )
}
