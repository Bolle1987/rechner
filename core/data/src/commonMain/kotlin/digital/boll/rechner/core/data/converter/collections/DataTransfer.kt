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
import rechner.core.common.generated.resources.unit_bit_per_second
import rechner.core.common.generated.resources.unit_bit_per_second_short
import rechner.core.common.generated.resources.unit_byte_per_second
import rechner.core.common.generated.resources.unit_byte_per_second_short
import rechner.core.common.generated.resources.unit_exabit_per_second
import rechner.core.common.generated.resources.unit_exabit_per_second_short
import rechner.core.common.generated.resources.unit_exabyte_per_second
import rechner.core.common.generated.resources.unit_exabyte_per_second_short
import rechner.core.common.generated.resources.unit_exbibit_per_second
import rechner.core.common.generated.resources.unit_exbibit_per_second_short
import rechner.core.common.generated.resources.unit_exbibyte_per_second
import rechner.core.common.generated.resources.unit_exbibyte_per_second_short
import rechner.core.common.generated.resources.unit_gibibit_per_second
import rechner.core.common.generated.resources.unit_gibibit_per_second_short
import rechner.core.common.generated.resources.unit_gibibyte_per_second
import rechner.core.common.generated.resources.unit_gibibyte_per_second_short
import rechner.core.common.generated.resources.unit_gigabit_per_second
import rechner.core.common.generated.resources.unit_gigabit_per_second_short
import rechner.core.common.generated.resources.unit_gigabyte_per_second
import rechner.core.common.generated.resources.unit_gigabyte_per_second_short
import rechner.core.common.generated.resources.unit_kibibit_per_second
import rechner.core.common.generated.resources.unit_kibibit_per_second_short
import rechner.core.common.generated.resources.unit_kibibyte_per_second
import rechner.core.common.generated.resources.unit_kibibyte_per_second_short
import rechner.core.common.generated.resources.unit_kilobit_per_second
import rechner.core.common.generated.resources.unit_kilobit_per_second_short
import rechner.core.common.generated.resources.unit_kilobyte_per_second
import rechner.core.common.generated.resources.unit_kilobyte_per_second_short
import rechner.core.common.generated.resources.unit_mebibit_per_second
import rechner.core.common.generated.resources.unit_mebibit_per_second_short
import rechner.core.common.generated.resources.unit_mebibyte_per_second
import rechner.core.common.generated.resources.unit_mebibyte_per_second_short
import rechner.core.common.generated.resources.unit_megabit_per_second
import rechner.core.common.generated.resources.unit_megabit_per_second_short
import rechner.core.common.generated.resources.unit_megabyte_per_second
import rechner.core.common.generated.resources.unit_megabyte_per_second_short
import rechner.core.common.generated.resources.unit_pebibit_per_second
import rechner.core.common.generated.resources.unit_pebibit_per_second_short
import rechner.core.common.generated.resources.unit_pebibyte_per_second
import rechner.core.common.generated.resources.unit_pebibyte_per_second_short
import rechner.core.common.generated.resources.unit_petabit_per_second
import rechner.core.common.generated.resources.unit_petabit_per_second_short
import rechner.core.common.generated.resources.unit_petabyte_per_second
import rechner.core.common.generated.resources.unit_petabyte_per_second_short
import rechner.core.common.generated.resources.unit_tebibit_per_second
import rechner.core.common.generated.resources.unit_tebibit_per_second_short
import rechner.core.common.generated.resources.unit_tebibyte_per_second
import rechner.core.common.generated.resources.unit_tebibyte_per_second_short
import rechner.core.common.generated.resources.unit_terabit_per_second
import rechner.core.common.generated.resources.unit_terabit_per_second_short
import rechner.core.common.generated.resources.unit_terabyte_per_second
import rechner.core.common.generated.resources.unit_terabyte_per_second_short

internal val dataTransferCollection: List<BasicUnit> by lazy {
  listOf(
    NormalUnit(
      UnitID.bit_per_second,
      KBigDecimal("1"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_bit_per_second,
      Res.string.unit_bit_per_second_short,
    ),
    NormalUnit(
      UnitID.kibibit_per_second,
      KBigDecimal("1024"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_kibibit_per_second,
      Res.string.unit_kibibit_per_second_short,
    ),
    NormalUnit(
      UnitID.kilobit_per_second,
      KBigDecimal("1000"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_kilobit_per_second,
      Res.string.unit_kilobit_per_second_short,
    ),
    NormalUnit(
      UnitID.megabit_per_second,
      KBigDecimal("1000000"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_megabit_per_second,
      Res.string.unit_megabit_per_second_short,
    ),
    NormalUnit(
      UnitID.mebibit_per_second,
      KBigDecimal("1048576"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_mebibit_per_second,
      Res.string.unit_mebibit_per_second_short,
    ),
    NormalUnit(
      UnitID.gigabit_per_second,
      KBigDecimal("1000000000"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_gigabit_per_second,
      Res.string.unit_gigabit_per_second_short,
    ),
    NormalUnit(
      UnitID.gibibit_per_second,
      KBigDecimal("1073741824"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_gibibit_per_second,
      Res.string.unit_gibibit_per_second_short,
    ),
    NormalUnit(
      UnitID.terabit_per_second,
      KBigDecimal("1000000000000"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_terabit_per_second,
      Res.string.unit_terabit_per_second_short,
    ),
    NormalUnit(
      UnitID.tebibit_per_second,
      KBigDecimal("1099511627776"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_tebibit_per_second,
      Res.string.unit_tebibit_per_second_short,
    ),
    NormalUnit(
      UnitID.petabit_per_second,
      KBigDecimal("1000000000000000"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_petabit_per_second,
      Res.string.unit_petabit_per_second_short,
    ),
    NormalUnit(
      UnitID.pebibit_per_second,
      KBigDecimal("1125899906842624"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_pebibit_per_second,
      Res.string.unit_pebibit_per_second_short,
    ),
    NormalUnit(
      UnitID.exabit_per_second,
      KBigDecimal("1000000000000000000"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_exabit_per_second,
      Res.string.unit_exabit_per_second_short,
    ),
    NormalUnit(
      UnitID.exbibit_per_second,
      KBigDecimal("1152921504606846976"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_exbibit_per_second,
      Res.string.unit_exbibit_per_second_short,
    ),
    NormalUnit(
      UnitID.byte_per_second,
      KBigDecimal("8"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_byte_per_second,
      Res.string.unit_byte_per_second_short,
    ),
    NormalUnit(
      UnitID.kibibyte_per_second,
      KBigDecimal("8192"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_kibibyte_per_second,
      Res.string.unit_kibibyte_per_second_short,
    ),
    NormalUnit(
      UnitID.kilobyte_per_second,
      KBigDecimal("8000"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_kilobyte_per_second,
      Res.string.unit_kilobyte_per_second_short,
    ),
    NormalUnit(
      UnitID.megabyte_per_second,
      KBigDecimal("8000000"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_megabyte_per_second,
      Res.string.unit_megabyte_per_second_short,
    ),
    NormalUnit(
      UnitID.mebibyte_per_second,
      KBigDecimal("8388608"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_mebibyte_per_second,
      Res.string.unit_mebibyte_per_second_short,
    ),
    NormalUnit(
      UnitID.gigabyte_per_second,
      KBigDecimal("8000000000"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_gigabyte_per_second,
      Res.string.unit_gigabyte_per_second_short,
    ),
    NormalUnit(
      UnitID.gibibyte_per_second,
      KBigDecimal("8589934592"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_gibibyte_per_second,
      Res.string.unit_gibibyte_per_second_short,
    ),
    NormalUnit(
      UnitID.terabyte_per_second,
      KBigDecimal("8000000000000"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_terabyte_per_second,
      Res.string.unit_terabyte_per_second_short,
    ),
    NormalUnit(
      UnitID.tebibyte_per_second,
      KBigDecimal("8796093022208"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_tebibyte_per_second,
      Res.string.unit_tebibyte_per_second_short,
    ),
    NormalUnit(
      UnitID.petabyte_per_second,
      KBigDecimal("8000000000000000"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_petabyte_per_second,
      Res.string.unit_petabyte_per_second_short,
    ),
    NormalUnit(
      UnitID.pebibyte_per_second,
      KBigDecimal("9007199254740992"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_pebibyte_per_second,
      Res.string.unit_pebibyte_per_second_short,
    ),
    NormalUnit(
      UnitID.exabyte_per_second,
      KBigDecimal("8000000000000000000"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_exabyte_per_second,
      Res.string.unit_exabyte_per_second_short,
    ),
    NormalUnit(
      UnitID.exbibyte_per_second,
      KBigDecimal("9223372036854775808"),
      UnitGroup.DATA_TRANSFER,
      Res.string.unit_exbibyte_per_second,
      Res.string.unit_exbibyte_per_second_short,
    ),
  )
}
