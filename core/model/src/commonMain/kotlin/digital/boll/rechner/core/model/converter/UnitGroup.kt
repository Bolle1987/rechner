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

package digital.boll.rechner.core.model.converter

import org.jetbrains.compose.resources.StringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.unit_group_acceleration
import rechner.core.common.generated.resources.unit_group_angle
import rechner.core.common.generated.resources.unit_group_area
import rechner.core.common.generated.resources.unit_group_currency
import rechner.core.common.generated.resources.unit_group_data
import rechner.core.common.generated.resources.unit_group_data_transfer
import rechner.core.common.generated.resources.unit_group_electrostatic_capacitance
import rechner.core.common.generated.resources.unit_group_energy
import rechner.core.common.generated.resources.unit_group_flow_rate
import rechner.core.common.generated.resources.unit_group_flux
import rechner.core.common.generated.resources.unit_group_force
import rechner.core.common.generated.resources.unit_group_frequency
import rechner.core.common.generated.resources.unit_group_fuel_consumption
import rechner.core.common.generated.resources.unit_group_length
import rechner.core.common.generated.resources.unit_group_luminance
import rechner.core.common.generated.resources.unit_group_mass
import rechner.core.common.generated.resources.unit_group_number_base
import rechner.core.common.generated.resources.unit_group_power
import rechner.core.common.generated.resources.unit_group_prefix
import rechner.core.common.generated.resources.unit_group_pressure
import rechner.core.common.generated.resources.unit_group_speed
import rechner.core.common.generated.resources.unit_group_temperature
import rechner.core.common.generated.resources.unit_group_time
import rechner.core.common.generated.resources.unit_group_torque
import rechner.core.common.generated.resources.unit_group_volume

enum class UnitGroup(val code: String, val res: StringResource) {
  // NOTE: This order is used as default for new users
  LENGTH("LENGTH", Res.string.unit_group_length),
  CURRENCY("CURRENCY", Res.string.unit_group_currency),
  MASS("MASS", Res.string.unit_group_mass),
  SPEED("SPEED", Res.string.unit_group_speed),
  TEMPERATURE("TEMPERATURE", Res.string.unit_group_temperature),
  AREA("AREA", Res.string.unit_group_area),
  TIME("TIME", Res.string.unit_group_time),
  VOLUME("VOLUME", Res.string.unit_group_volume),
  DATA("DATA", Res.string.unit_group_data),
  PRESSURE("PRESSURE", Res.string.unit_group_pressure),
  ACCELERATION("ACCELERATION", Res.string.unit_group_acceleration),
  ENERGY("ENERGY", Res.string.unit_group_energy),
  POWER("POWER", Res.string.unit_group_power),
  ANGLE("ANGLE", Res.string.unit_group_angle),
  FREQUENCY("FREQUENCY", Res.string.unit_group_frequency),
  DATA_TRANSFER("DATA_TRANSFER", Res.string.unit_group_data_transfer),
  FLUX("FLUX", Res.string.unit_group_flux),
  NUMBER_BASE("NUMBER_BASE", Res.string.unit_group_number_base),
  ELECTROSTATIC_CAPACITANCE("ELECTROSTATIC_CAPACITANCE", Res.string.unit_group_electrostatic_capacitance),
  PREFIX("PREFIX", Res.string.unit_group_prefix),
  FORCE("FORCE", Res.string.unit_group_force),
  TORQUE("TORQUE", Res.string.unit_group_torque),
  FLOW_RATE("FLOW_RATE", Res.string.unit_group_flow_rate),
  LUMINANCE("LUMINANCE", Res.string.unit_group_luminance),
  FUEL_CONSUMPTION("FUEL_CONSUMPTION", Res.string.unit_group_fuel_consumption),
}
