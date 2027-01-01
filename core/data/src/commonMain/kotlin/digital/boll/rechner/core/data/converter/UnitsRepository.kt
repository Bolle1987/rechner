/*
 * Unitto is a calculator for Android
 * Copyright (c) 2025 Elshan Agaev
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

import digital.boll.rechner.core.common.defaultIODispatcher
import digital.boll.rechner.core.data.converter.collections.accelerationCollection
import digital.boll.rechner.core.data.converter.collections.angleCollection
import digital.boll.rechner.core.data.converter.collections.areaCollection
import digital.boll.rechner.core.data.converter.collections.currencyCollection
import digital.boll.rechner.core.data.converter.collections.dataCollection
import digital.boll.rechner.core.data.converter.collections.dataTransferCollection
import digital.boll.rechner.core.data.converter.collections.electrostaticCapacitance
import digital.boll.rechner.core.data.converter.collections.energyCollection
import digital.boll.rechner.core.data.converter.collections.flowRateCollection
import digital.boll.rechner.core.data.converter.collections.fluxCollection
import digital.boll.rechner.core.data.converter.collections.forceCollection
import digital.boll.rechner.core.data.converter.collections.frequencyCollection
import digital.boll.rechner.core.data.converter.collections.fuelConsumptionCollection
import digital.boll.rechner.core.data.converter.collections.lengthCollection
import digital.boll.rechner.core.data.converter.collections.luminanceCollection
import digital.boll.rechner.core.data.converter.collections.massCollection
import digital.boll.rechner.core.data.converter.collections.numberBaseCollection
import digital.boll.rechner.core.data.converter.collections.powerCollection
import digital.boll.rechner.core.data.converter.collections.prefixCollection
import digital.boll.rechner.core.data.converter.collections.pressureCollection
import digital.boll.rechner.core.data.converter.collections.speedCollection
import digital.boll.rechner.core.data.converter.collections.temperatureCollection
import digital.boll.rechner.core.data.converter.collections.timeCollection
import digital.boll.rechner.core.data.converter.collections.torqueCollection
import digital.boll.rechner.core.data.converter.collections.volumeCollection
import digital.boll.rechner.core.database.UnitsDao
import digital.boll.rechner.core.database.UnitsEntity
import digital.boll.rechner.core.model.converter.UnitGroup
import digital.boll.rechner.core.model.converter.UnitsListSorting
import digital.boll.rechner.core.model.converter.unit.BasicUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.getString

class UnitsRepository(private val unitsDao: UnitsDao) {
  private val allUnits =
    lengthCollection +
      currencyCollection +
      massCollection +
      speedCollection +
      temperatureCollection +
      areaCollection +
      timeCollection +
      volumeCollection +
      dataCollection +
      pressureCollection +
      accelerationCollection +
      energyCollection +
      powerCollection +
      angleCollection +
      frequencyCollection +
      dataTransferCollection +
      fluxCollection +
      numberBaseCollection +
      electrostaticCapacitance +
      prefixCollection +
      forceCollection +
      torqueCollection +
      flowRateCollection +
      luminanceCollection +
      fuelConsumptionCollection

  suspend fun getById(id: String): BasicUnit =
    withContext(Dispatchers.Default) { allUnits.first { it.id == id } }

  suspend fun getByIdOrNull(id: String): BasicUnit? =
    withContext(Dispatchers.Default) { allUnits.firstOrNull { it.id == id } }

  suspend fun getPairId(id: String, preferred: String? = null): String =
    withContext(defaultIODispatcher) {
      val basedUnitPair = getUnitStats(id).pairedUnitId
      if (basedUnitPair != null) return@withContext basedUnitPair

      // unit has no pair, get most popular unit
      val unit = getById(id)
      val ownInGroup = allUnits.any { it.id == preferred && it.group == unit.group }
      if (preferred != null && preferred != id && ownInGroup) {
        return@withContext preferred
      }
      // same group, except for unit itself
      val potentialPairIds = allUnits.filter { it.group == unit.group && it.id != id }.map { it.id }
      val unitsStatsForUnitsInUnitGroup =
        unitsDao.getByIdsSortedByFavoriteAndFrequencyDesc(potentialPairIds)

      // fallback in specific order
      // most popular favorite, just popular or first in collection
      return@withContext unitsStatsForUnitsInUnitGroup?.unitId ?: potentialPairIds.first()
    }

  suspend fun setPair(id: String, pairId: String) =
    withContext(defaultIODispatcher) {
      val basedUnit = unitsDao.getById(id)

      if (basedUnit == null) {
        unitsDao.insertUnit(UnitsEntity(unitId = id, pairedUnitId = pairId))
      } else {
        unitsDao.insertUnit(
          UnitsEntity(
            unitId = basedUnit.unitId,
            isFavorite = basedUnit.isFavorite,
            pairedUnitId = pairId,
            frequency = basedUnit.frequency,
          )
        )
      }
    }

  suspend fun favorite(id: String) =
    withContext(defaultIODispatcher) {
      val basedUnit = unitsDao.getById(id)

      if (basedUnit == null) {
        unitsDao.insertUnit(UnitsEntity(unitId = id, isFavorite = true))
      } else {
        unitsDao.insertUnit(
          UnitsEntity(
            unitId = basedUnit.unitId,
            isFavorite = !basedUnit.isFavorite,
            pairedUnitId = basedUnit.pairedUnitId,
            frequency = basedUnit.frequency,
          )
        )
      }
    }

  suspend fun filter(
    query: String,
    unitGroups: List<UnitGroup>,
    favoritesOnly: Boolean,
    sorting: UnitsListSorting,
  ): Sequence<UnitSearchResultItem> =
    withContext(defaultIODispatcher) {
      val unitsInUnitGroup = getByGroups(unitGroups)
      val unitStats = getUnitStats(unitsInUnitGroup.map { it.id }).toSet()
      val initialUnitSearchResult = mutableListOf<UnitSearchResultItem>()
      for (unit in unitsInUnitGroup) {
        val stats = unitStats.firstOrNull { it.id == unit.id } ?: UnitStats(unit.id)
        val unitSearchResultItem = UnitSearchResultItem(unit, stats, null)
        initialUnitSearchResult.add(unitSearchResultItem)
      }

      var units = initialUnitSearchResult.asSequence()
      if (favoritesOnly) {
        units = units.filter { it.stats.isFavorite }
      }

      units =
        when (sorting) {
          UnitsListSorting.USAGE -> units.sortedByDescending { it.stats.frequency }
          UnitsListSorting.ALPHABETICAL ->
            units
              .toList()
              .map { it to getString(it.basicUnit.displayName) }
              .sortedBy { it.second }
              .map { it.first }
              .asSequence()
          UnitsListSorting.SCALE_ASC -> units.sortedBy { it.basicUnit.factor }
          UnitsListSorting.SCALE_DESC -> units.sortedByDescending { it.basicUnit.factor }
        }
      units =
        if (query.isEmpty()) {
          units.sortedByDescending { it.stats.isFavorite }
        } else {
          units.filterAndSortByLev(query)
        }
      return@withContext units
    }

  suspend fun incrementCounter(id: String) =
    withContext(defaultIODispatcher) {
      val basedUnit = unitsDao.getById(id)

      if (basedUnit == null) {
        unitsDao.insertUnit(UnitsEntity(unitId = id, frequency = 1))
      } else {
        unitsDao.insertUnit(
          UnitsEntity(
            unitId = basedUnit.unitId,
            isFavorite = basedUnit.isFavorite,
            pairedUnitId = basedUnit.pairedUnitId,
            frequency = basedUnit.frequency + 1,
          )
        )
      }
    }

  private suspend fun getByGroups(groups: List<UnitGroup>): List<BasicUnit> =
    withContext(Dispatchers.Default) { allUnits.filter { it.group in groups } }

  private suspend fun getUnitStats(id: String): UnitStats {
    val unitStatsFromDatabase = withContext(defaultIODispatcher) { unitsDao.getById(id) }
    return unitStatsFromDatabase?.toUnitStats() ?: UnitStats(id)
  }

  private suspend fun getUnitStats(ids: List<String>): List<UnitStats> {
    val unitStatsFromDatabase = withContext(defaultIODispatcher) { unitsDao.getByIds(ids) }
    if (unitStatsFromDatabase.isEmpty()) return emptyList()
    return unitStatsFromDatabase.map { it.toUnitStats() }
  }

  private fun UnitsEntity.toUnitStats(): UnitStats =
    UnitStats(unitId, isFavorite, pairedUnitId, frequency)
}
