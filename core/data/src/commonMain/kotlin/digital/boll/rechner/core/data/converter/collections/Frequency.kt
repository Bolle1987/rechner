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

package digital.boll.rechner.core.data.converter.collections

import digital.boll.rechner.core.common.KBigDecimal
import digital.boll.rechner.core.data.converter.UnitID
import digital.boll.rechner.core.model.converter.UnitGroup
import digital.boll.rechner.core.model.converter.unit.BasicUnit
import digital.boll.rechner.core.model.converter.unit.NormalUnit
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.unit_beats_per_minute
import rechner.core.common.generated.resources.unit_beats_per_minute_short
import rechner.core.common.generated.resources.unit_degree_per_second
import rechner.core.common.generated.resources.unit_degree_per_second_short
import rechner.core.common.generated.resources.unit_gigahertz
import rechner.core.common.generated.resources.unit_gigahertz_short
import rechner.core.common.generated.resources.unit_hertz
import rechner.core.common.generated.resources.unit_hertz_short
import rechner.core.common.generated.resources.unit_kilohertz
import rechner.core.common.generated.resources.unit_kilohertz_short
import rechner.core.common.generated.resources.unit_megahertz
import rechner.core.common.generated.resources.unit_megahertz_short
import rechner.core.common.generated.resources.unit_millihertz
import rechner.core.common.generated.resources.unit_millihertz_short
import rechner.core.common.generated.resources.unit_radian_per_second
import rechner.core.common.generated.resources.unit_radian_per_second_short
import rechner.core.common.generated.resources.unit_revolution_per_minute
import rechner.core.common.generated.resources.unit_revolution_per_minute_short
import rechner.core.common.generated.resources.unit_revolution_per_second
import rechner.core.common.generated.resources.unit_revolution_per_second_short
import rechner.core.common.generated.resources.unit_terahertz
import rechner.core.common.generated.resources.unit_terahertz_short

// The base unit is 1/36000 Hz, which keeps every factor exact except radian per second.
internal val frequencyCollection: List<BasicUnit> by lazy {
  listOf(
    NormalUnit(
      UnitID.millihertz,
      KBigDecimal("36"),
      UnitGroup.FREQUENCY,
      Res.string.unit_millihertz,
      Res.string.unit_millihertz_short,
    ),
    NormalUnit(
      UnitID.hertz,
      KBigDecimal("36000"),
      UnitGroup.FREQUENCY,
      Res.string.unit_hertz,
      Res.string.unit_hertz_short,
    ),
    NormalUnit(
      UnitID.kilohertz,
      KBigDecimal("36000000"),
      UnitGroup.FREQUENCY,
      Res.string.unit_kilohertz,
      Res.string.unit_kilohertz_short,
    ),
    NormalUnit(
      UnitID.megahertz,
      KBigDecimal("36000000000"),
      UnitGroup.FREQUENCY,
      Res.string.unit_megahertz,
      Res.string.unit_megahertz_short,
    ),
    NormalUnit(
      UnitID.gigahertz,
      KBigDecimal("36000000000000"),
      UnitGroup.FREQUENCY,
      Res.string.unit_gigahertz,
      Res.string.unit_gigahertz_short,
    ),
    NormalUnit(
      UnitID.terahertz,
      KBigDecimal("36000000000000000"),
      UnitGroup.FREQUENCY,
      Res.string.unit_terahertz,
      Res.string.unit_terahertz_short,
    ),
    NormalUnit(
      UnitID.revolution_per_second,
      KBigDecimal("36000"),
      UnitGroup.FREQUENCY,
      Res.string.unit_revolution_per_second,
      Res.string.unit_revolution_per_second_short,
    ),
    NormalUnit(
      UnitID.revolution_per_minute,
      KBigDecimal("600"),
      UnitGroup.FREQUENCY,
      Res.string.unit_revolution_per_minute,
      Res.string.unit_revolution_per_minute_short,
    ),
    NormalUnit(
      UnitID.radian_per_second,
      KBigDecimal("5729.57795130823208767981548141051703"),
      UnitGroup.FREQUENCY,
      Res.string.unit_radian_per_second,
      Res.string.unit_radian_per_second_short,
    ),
    NormalUnit(
      UnitID.degree_per_second,
      KBigDecimal("100"),
      UnitGroup.FREQUENCY,
      Res.string.unit_degree_per_second,
      Res.string.unit_degree_per_second_short,
    ),
    NormalUnit(
      UnitID.beats_per_minute,
      KBigDecimal("600"),
      UnitGroup.FREQUENCY,
      Res.string.unit_beats_per_minute,
      Res.string.unit_beats_per_minute_short,
    ),
  )
}
