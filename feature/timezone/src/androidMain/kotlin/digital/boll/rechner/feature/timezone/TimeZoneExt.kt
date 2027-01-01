/*
 * Unitto is a calculator for Android
 * Copyright (c) 2023-2024 Elshan Agaev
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

package digital.boll.rechner.feature.timezone

import android.icu.util.GregorianCalendar
import android.icu.util.TimeZone
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

fun TimeZone.pickedTime(
  zoneTime: ZonedDateTime,
  hour: Int,
  minute: Int,
  userTime: ZonedDateTime,
): ZonedDateTime {
  if (hour == zoneTime.hour && minute == zoneTime.minute) return userTime
  val calendar = GregorianCalendar(this)
  calendar.clear()
  calendar.set(
    zoneTime.year,
    zoneTime.monthValue - 1,
    zoneTime.dayOfMonth,
    hour,
    minute,
    zoneTime.second,
  )
  val instant = Instant.ofEpochMilli(calendar.timeInMillis).plusNanos(zoneTime.nano.toLong())
  return ZonedDateTime.ofInstant(instant, userTime.zone)
}

fun TimeZone.timeNow(): ZonedDateTime = ZonedDateTime.now(ZoneId.of(this.id, ZoneId.SHORT_IDS))
