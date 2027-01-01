/*
 * Unitto is a calculator for Android
 * Copyright (c) 2024-2025 Elshan Agaev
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

package digital.boll.rechner.core.data.converter

import digital.boll.rechner.core.common.levenshteinDistance
import digital.boll.rechner.core.common.normalizeSuperscript
import digital.boll.rechner.core.model.converter.unit.BasicUnit
import org.jetbrains.compose.resources.getString

data class UnitSearchResultItem(
  val basicUnit: BasicUnit,
  val stats: UnitStats,
  val conversion: ConverterResult?,
)

suspend fun Sequence<UnitSearchResultItem>.filterAndSortByLev(
  stringA: String
): Sequence<UnitSearchResultItem> {
  val stringToCompare = stringA.trim().lowercase()
  val threshold: Int = stringToCompare.length / 2
  val unitsWithDist = mutableListOf<Pair<UnitSearchResultItem, Int>>()
  this.forEach { unit ->
    val unitShortName: String =
      getString(unit.basicUnit.shortName).lowercase().normalizeSuperscript()
    if (stringToCompare == unitShortName) {
      unitsWithDist.add(Pair(unit, 0))
      return@forEach
    }

    val unitFullName: String =
      getString(unit.basicUnit.displayName).lowercase().normalizeSuperscript()

    when {
      unitFullName.startsWith(stringToCompare) -> {
        unitsWithDist.add(Pair(unit, 0))
        return@forEach
      }
      unitFullName.contains(stringToCompare) -> {
        unitsWithDist.add(Pair(unit, 1))
        return@forEach
      }
    }

    val distance =
      unitFullName.take(minOf(stringToCompare.length, unitFullName.length)).levenshteinDistance(stringToCompare)

    if (distance < threshold) {
      unitsWithDist.add(Pair(unit, distance))
    }
  }
  return unitsWithDist.sortedBy { it.second }.map { it.first }.asSequence()
}
