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

package digital.boll.rechner.core.data.converter.collections

import digital.boll.rechner.core.common.KBigDecimal
import digital.boll.rechner.core.data.converter.UnitID
import digital.boll.rechner.core.model.converter.UnitGroup
import digital.boll.rechner.core.model.converter.unit.BasicUnit
import digital.boll.rechner.core.model.converter.unit.NormalUnit
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.unit_attosecond
import rechner.core.common.generated.resources.unit_attosecond_short
import rechner.core.common.generated.resources.unit_century
import rechner.core.common.generated.resources.unit_century_short
import rechner.core.common.generated.resources.unit_day
import rechner.core.common.generated.resources.unit_day_short
import rechner.core.common.generated.resources.unit_decade
import rechner.core.common.generated.resources.unit_decade_short
import rechner.core.common.generated.resources.unit_hour
import rechner.core.common.generated.resources.unit_hour_short
import rechner.core.common.generated.resources.unit_jiffy
import rechner.core.common.generated.resources.unit_jiffy_short
import rechner.core.common.generated.resources.unit_microsecond
import rechner.core.common.generated.resources.unit_microsecond_short
import rechner.core.common.generated.resources.unit_millisecond
import rechner.core.common.generated.resources.unit_millisecond_short
import rechner.core.common.generated.resources.unit_minute
import rechner.core.common.generated.resources.unit_minute_short
import rechner.core.common.generated.resources.unit_month
import rechner.core.common.generated.resources.unit_month_short
import rechner.core.common.generated.resources.unit_nanosecond
import rechner.core.common.generated.resources.unit_nanosecond_short
import rechner.core.common.generated.resources.unit_second
import rechner.core.common.generated.resources.unit_second_short
import rechner.core.common.generated.resources.unit_week
import rechner.core.common.generated.resources.unit_week_short
import rechner.core.common.generated.resources.unit_year
import rechner.core.common.generated.resources.unit_year_short

internal val timeCollection: List<BasicUnit> by lazy {
  listOf(
    NormalUnit(
      UnitID.attosecond,
      KBigDecimal("1"),
      UnitGroup.TIME,
      Res.string.unit_attosecond,
      Res.string.unit_attosecond_short,
    ),
    NormalUnit(
      UnitID.nanosecond,
      KBigDecimal("1000000000"),
      UnitGroup.TIME,
      Res.string.unit_nanosecond,
      Res.string.unit_nanosecond_short,
    ),
    NormalUnit(
      UnitID.microsecond,
      KBigDecimal("1000000000000"),
      UnitGroup.TIME,
      Res.string.unit_microsecond,
      Res.string.unit_microsecond_short,
    ),
    NormalUnit(
      UnitID.millisecond,
      KBigDecimal("1000000000000000"),
      UnitGroup.TIME,
      Res.string.unit_millisecond,
      Res.string.unit_millisecond_short,
    ),
    NormalUnit(
      UnitID.jiffy,
      KBigDecimal("10000000000000000"),
      UnitGroup.TIME,
      Res.string.unit_jiffy,
      Res.string.unit_jiffy_short,
    ),
    NormalUnit(
      UnitID.second,
      KBigDecimal("1000000000000000000"),
      UnitGroup.TIME,
      Res.string.unit_second,
      Res.string.unit_second_short,
    ),
    NormalUnit(
      UnitID.minute,
      KBigDecimal("60000000000000000000"),
      UnitGroup.TIME,
      Res.string.unit_minute,
      Res.string.unit_minute_short,
    ),
    NormalUnit(
      UnitID.hour,
      KBigDecimal("3600000000000000000000"),
      UnitGroup.TIME,
      Res.string.unit_hour,
      Res.string.unit_hour_short,
    ),
    NormalUnit(
      UnitID.day,
      KBigDecimal("86400000000000000000000"),
      UnitGroup.TIME,
      Res.string.unit_day,
      Res.string.unit_day_short,
    ),
    NormalUnit(
      UnitID.week,
      KBigDecimal("604800000000000000000000"),
      UnitGroup.TIME,
      Res.string.unit_week,
      Res.string.unit_week_short,
    ),
    // Month and year use the Gregorian mean year of 365.2425 days; a month is 1/12 of it.
    NormalUnit(
      UnitID.month,
      KBigDecimal("2629746000000000000000000"),
      UnitGroup.TIME,
      Res.string.unit_month,
      Res.string.unit_month_short,
    ),
    NormalUnit(
      UnitID.year,
      KBigDecimal("31556952000000000000000000"),
      UnitGroup.TIME,
      Res.string.unit_year,
      Res.string.unit_year_short,
    ),
    NormalUnit(
      UnitID.decade,
      KBigDecimal("315569520000000000000000000"),
      UnitGroup.TIME,
      Res.string.unit_decade,
      Res.string.unit_decade_short,
    ),
    NormalUnit(
      UnitID.century,
      KBigDecimal("3155695200000000000000000000"),
      UnitGroup.TIME,
      Res.string.unit_century,
      Res.string.unit_century_short,
    ),
  )
}
