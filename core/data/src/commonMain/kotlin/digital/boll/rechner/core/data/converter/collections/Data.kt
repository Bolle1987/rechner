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
import rechner.core.common.generated.resources.unit_bit
import rechner.core.common.generated.resources.unit_bit_short
import rechner.core.common.generated.resources.unit_byte
import rechner.core.common.generated.resources.unit_byte_short
import rechner.core.common.generated.resources.unit_exabit
import rechner.core.common.generated.resources.unit_exabit_short
import rechner.core.common.generated.resources.unit_exabyte
import rechner.core.common.generated.resources.unit_exabyte_short
import rechner.core.common.generated.resources.unit_exbibit
import rechner.core.common.generated.resources.unit_exbibit_short
import rechner.core.common.generated.resources.unit_exbibyte
import rechner.core.common.generated.resources.unit_exbibyte_short
import rechner.core.common.generated.resources.unit_gibibit
import rechner.core.common.generated.resources.unit_gibibit_short
import rechner.core.common.generated.resources.unit_gibibyte
import rechner.core.common.generated.resources.unit_gibibyte_short
import rechner.core.common.generated.resources.unit_gigabit
import rechner.core.common.generated.resources.unit_gigabit_short
import rechner.core.common.generated.resources.unit_gigabyte
import rechner.core.common.generated.resources.unit_gigabyte_short
import rechner.core.common.generated.resources.unit_kibibit
import rechner.core.common.generated.resources.unit_kibibit_short
import rechner.core.common.generated.resources.unit_kibibyte
import rechner.core.common.generated.resources.unit_kibibyte_short
import rechner.core.common.generated.resources.unit_kilobit
import rechner.core.common.generated.resources.unit_kilobit_short
import rechner.core.common.generated.resources.unit_kilobyte
import rechner.core.common.generated.resources.unit_kilobyte_short
import rechner.core.common.generated.resources.unit_mebibit
import rechner.core.common.generated.resources.unit_mebibit_short
import rechner.core.common.generated.resources.unit_mebibyte
import rechner.core.common.generated.resources.unit_mebibyte_short
import rechner.core.common.generated.resources.unit_megabit
import rechner.core.common.generated.resources.unit_megabit_short
import rechner.core.common.generated.resources.unit_megabyte
import rechner.core.common.generated.resources.unit_megabyte_short
import rechner.core.common.generated.resources.unit_pebibit
import rechner.core.common.generated.resources.unit_pebibit_short
import rechner.core.common.generated.resources.unit_pebibyte
import rechner.core.common.generated.resources.unit_pebibyte_short
import rechner.core.common.generated.resources.unit_petabit
import rechner.core.common.generated.resources.unit_petabit_short
import rechner.core.common.generated.resources.unit_petabyte
import rechner.core.common.generated.resources.unit_petabyte_short
import rechner.core.common.generated.resources.unit_tebibit
import rechner.core.common.generated.resources.unit_tebibit_short
import rechner.core.common.generated.resources.unit_tebibyte
import rechner.core.common.generated.resources.unit_tebibyte_short
import rechner.core.common.generated.resources.unit_terabit
import rechner.core.common.generated.resources.unit_terabit_short
import rechner.core.common.generated.resources.unit_terabyte
import rechner.core.common.generated.resources.unit_terabyte_short

internal val dataCollection: List<BasicUnit> by lazy {
  listOf(
    NormalUnit(
      UnitID.bit,
      KBigDecimal("1"),
      UnitGroup.DATA,
      Res.string.unit_bit,
      Res.string.unit_bit_short,
    ),
    NormalUnit(
      UnitID.kibibit,
      KBigDecimal("1024"),
      UnitGroup.DATA,
      Res.string.unit_kibibit,
      Res.string.unit_kibibit_short,
    ),
    NormalUnit(
      UnitID.kilobit,
      KBigDecimal("1000"),
      UnitGroup.DATA,
      Res.string.unit_kilobit,
      Res.string.unit_kilobit_short,
    ),
    NormalUnit(
      UnitID.megabit,
      KBigDecimal("1000000"),
      UnitGroup.DATA,
      Res.string.unit_megabit,
      Res.string.unit_megabit_short,
    ),
    NormalUnit(
      UnitID.mebibit,
      KBigDecimal("1048576"),
      UnitGroup.DATA,
      Res.string.unit_mebibit,
      Res.string.unit_mebibit_short,
    ),
    NormalUnit(
      UnitID.gigabit,
      KBigDecimal("1000000000"),
      UnitGroup.DATA,
      Res.string.unit_gigabit,
      Res.string.unit_gigabit_short,
    ),
    NormalUnit(
      UnitID.gibibit,
      KBigDecimal("1073741824"),
      UnitGroup.DATA,
      Res.string.unit_gibibit,
      Res.string.unit_gibibit_short,
    ),
    NormalUnit(
      UnitID.terabit,
      KBigDecimal("1000000000000"),
      UnitGroup.DATA,
      Res.string.unit_terabit,
      Res.string.unit_terabit_short,
    ),
    NormalUnit(
      UnitID.tebibit,
      KBigDecimal("1099511627776"),
      UnitGroup.DATA,
      Res.string.unit_tebibit,
      Res.string.unit_tebibit_short,
    ),
    NormalUnit(
      UnitID.petabit,
      KBigDecimal("1000000000000000"),
      UnitGroup.DATA,
      Res.string.unit_petabit,
      Res.string.unit_petabit_short,
    ),
    NormalUnit(
      UnitID.pebibit,
      KBigDecimal("1125899906842624"),
      UnitGroup.DATA,
      Res.string.unit_pebibit,
      Res.string.unit_pebibit_short,
    ),
    NormalUnit(
      UnitID.exabit,
      KBigDecimal("1000000000000000000"),
      UnitGroup.DATA,
      Res.string.unit_exabit,
      Res.string.unit_exabit_short,
    ),
    NormalUnit(
      UnitID.exbibit,
      KBigDecimal("1152921504606846976"),
      UnitGroup.DATA,
      Res.string.unit_exbibit,
      Res.string.unit_exbibit_short,
    ),
    NormalUnit(
      UnitID.byte,
      KBigDecimal("8"),
      UnitGroup.DATA,
      Res.string.unit_byte,
      Res.string.unit_byte_short,
    ),
    NormalUnit(
      UnitID.kibibyte,
      KBigDecimal("8192"),
      UnitGroup.DATA,
      Res.string.unit_kibibyte,
      Res.string.unit_kibibyte_short,
    ),
    NormalUnit(
      UnitID.kilobyte,
      KBigDecimal("8000"),
      UnitGroup.DATA,
      Res.string.unit_kilobyte,
      Res.string.unit_kilobyte_short,
    ),
    NormalUnit(
      UnitID.megabyte,
      KBigDecimal("8000000"),
      UnitGroup.DATA,
      Res.string.unit_megabyte,
      Res.string.unit_megabyte_short,
    ),
    NormalUnit(
      UnitID.mebibyte,
      KBigDecimal("8388608"),
      UnitGroup.DATA,
      Res.string.unit_mebibyte,
      Res.string.unit_mebibyte_short,
    ),
    NormalUnit(
      UnitID.gigabyte,
      KBigDecimal("8000000000"),
      UnitGroup.DATA,
      Res.string.unit_gigabyte,
      Res.string.unit_gigabyte_short,
    ),
    NormalUnit(
      UnitID.gibibyte,
      KBigDecimal("8589934592"),
      UnitGroup.DATA,
      Res.string.unit_gibibyte,
      Res.string.unit_gibibyte_short,
    ),
    NormalUnit(
      UnitID.terabyte,
      KBigDecimal("8000000000000"),
      UnitGroup.DATA,
      Res.string.unit_terabyte,
      Res.string.unit_terabyte_short,
    ),
    NormalUnit(
      UnitID.tebibyte,
      KBigDecimal("8796093022208"),
      UnitGroup.DATA,
      Res.string.unit_tebibyte,
      Res.string.unit_tebibyte_short,
    ),
    NormalUnit(
      UnitID.petabyte,
      KBigDecimal("8000000000000000"),
      UnitGroup.DATA,
      Res.string.unit_petabyte,
      Res.string.unit_petabyte_short,
    ),
    NormalUnit(
      UnitID.pebibyte,
      KBigDecimal("9007199254740992"),
      UnitGroup.DATA,
      Res.string.unit_pebibyte,
      Res.string.unit_pebibyte_short,
    ),
    NormalUnit(
      UnitID.exabyte,
      KBigDecimal("8000000000000000000"),
      UnitGroup.DATA,
      Res.string.unit_exabyte,
      Res.string.unit_exabyte_short,
    ),
    NormalUnit(
      UnitID.exbibyte,
      KBigDecimal("9223372036854775808"),
      UnitGroup.DATA,
      Res.string.unit_exbibyte,
      Res.string.unit_exbibyte_short,
    ),
  )
}
