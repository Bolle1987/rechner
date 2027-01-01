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
import digital.boll.rechner.core.common.setMaxScale
import digital.boll.rechner.core.data.converter.UnitID
import digital.boll.rechner.core.model.converter.UnitGroup
import digital.boll.rechner.core.model.converter.unit.BasicUnit
import org.jetbrains.compose.resources.StringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.unit_celsius
import rechner.core.common.generated.resources.unit_celsius_short
import rechner.core.common.generated.resources.unit_fahrenheit
import rechner.core.common.generated.resources.unit_fahrenheit_short
import rechner.core.common.generated.resources.unit_kelvin
import rechner.core.common.generated.resources.unit_kelvin_short
import rechner.core.common.generated.resources.unit_rankine
import rechner.core.common.generated.resources.unit_rankine_short

internal val temperatureCollection: List<BasicUnit> by lazy {
  val celsius =
    object : BasicUnit.Default {
      override val id: String = UnitID.celsius
      override val group: UnitGroup = UnitGroup.TEMPERATURE
      override val displayName: StringResource = Res.string.unit_celsius
      override val shortName: StringResource = Res.string.unit_celsius_short
      override val factor: KBigDecimal = KBigDecimal.ONE
      override val backward: Boolean = false

      override fun convert(unitTo: BasicUnit.Default, value: KBigDecimal): KBigDecimal =
        when (unitTo.id) {
          UnitID.fahrenheit -> {
            value.setMaxScale().times(KBigDecimal("1.8")).plus(KBigDecimal("32"))
          }

          UnitID.kelvin -> {
            value.setMaxScale().plus(KBigDecimal("273.15"))
          }

          UnitID.rankine -> {
            value.setMaxScale().plus(KBigDecimal("273.15")).times(KBigDecimal("1.8"))
          }

          else -> value
        }
    }

  val fahrenheit =
    object : BasicUnit.Default {
      override val id: String = UnitID.fahrenheit
      override val group: UnitGroup = UnitGroup.TEMPERATURE
      override val displayName: StringResource = Res.string.unit_fahrenheit
      override val shortName: StringResource = Res.string.unit_fahrenheit_short
      override val factor: KBigDecimal = KBigDecimal.ONE
      override val backward: Boolean = false

      override fun convert(unitTo: BasicUnit.Default, value: KBigDecimal): KBigDecimal =
        when (unitTo.id) {
          UnitID.celsius -> {
            value
              .setMaxScale()
              .minus(KBigDecimal("32"))
              .times(KBigDecimal("5"))
              .div(KBigDecimal("9"))
          }
          UnitID.kelvin -> {
            value
              .setMaxScale()
              .minus(KBigDecimal("32"))
              .times(KBigDecimal("5"))
              .div(KBigDecimal("9"))
              .plus(KBigDecimal("273.15"))
          }
          UnitID.rankine -> {
            value.setMaxScale().plus(KBigDecimal("459.67"))
          }
          else -> value
        }
    }

  val kelvin =
    object : BasicUnit.Default {
      override val id: String = UnitID.kelvin
      override val group: UnitGroup = UnitGroup.TEMPERATURE
      override val displayName: StringResource = Res.string.unit_kelvin
      override val shortName: StringResource = Res.string.unit_kelvin_short
      override val factor: KBigDecimal = KBigDecimal.ONE
      override val backward: Boolean = false

      override fun convert(unitTo: BasicUnit.Default, value: KBigDecimal): KBigDecimal =
        when (unitTo.id) {
          UnitID.celsius -> {
            value.setMaxScale().minus(KBigDecimal("273.15"))
          }
          UnitID.fahrenheit -> {
            value
              .setMaxScale()
              .minus(KBigDecimal("273.15"))
              .times(KBigDecimal("1.8"))
              .plus(KBigDecimal("32"))
          }
          UnitID.rankine -> {
            value.setMaxScale().times(KBigDecimal("1.8"))
          }
          else -> value
        }
    }

  val rankine =
    object : BasicUnit.Default {
      override val id: String = UnitID.rankine
      override val group: UnitGroup = UnitGroup.TEMPERATURE
      override val displayName: StringResource = Res.string.unit_rankine
      override val shortName: StringResource = Res.string.unit_rankine_short
      override val factor: KBigDecimal = KBigDecimal.ONE
      override val backward: Boolean = false

      override fun convert(unitTo: BasicUnit.Default, value: KBigDecimal): KBigDecimal =
        when (unitTo.id) {
          UnitID.celsius -> {
            value
              .setMaxScale()
              .minus(KBigDecimal("491.67"))
              .times(KBigDecimal("5"))
              .div(KBigDecimal("9"))
          }
          UnitID.fahrenheit -> {
            value.setMaxScale().minus(KBigDecimal("459.67"))
          }
          UnitID.kelvin -> {
            value.setMaxScale().times(KBigDecimal("5")).div(KBigDecimal("9"))
          }
          else -> value
        }
    }

  listOf(celsius, fahrenheit, kelvin, rankine)
}
