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

package digital.boll.rechner.feature.settings.unitgroups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import digital.boll.rechner.core.common.stateIn
import digital.boll.rechner.core.data.converter.UnitSearchResultItem
import digital.boll.rechner.core.data.converter.UnitsRepository
import digital.boll.rechner.core.datastore.UserPreferencesRepository
import digital.boll.rechner.core.model.converter.UnitGroup
import digital.boll.rechner.core.model.converter.UnitsListSorting
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class UnitGroupsViewModel(
  private val userPrefsRepository: UserPreferencesRepository,
  private val unitsRepository: UnitsRepository,
) : ViewModel() {
  private var _autoSortJob: Job? = null
  private val _autoSortDialogState = MutableStateFlow(AutoSortDialogState.NONE)
  private val _unitGroupBeforeAutoSorting = MutableStateFlow(emptyList<UnitGroup>())
  private val _prefs = userPrefsRepository.unitGroupsPrefs.stateIn(viewModelScope, null)

  val uiState =
    combine(_prefs, _autoSortDialogState, _unitGroupBeforeAutoSorting) {
        prefs,
        autoSortDialogState,
        unitGroupBeforeAutoSorting ->
        UnitGroupsUIState.Ready(
          unitGroups = prefs?.unitGroupOrder ?: return@combine UnitGroupsUIState.Loading,
          shownUnitGroups = prefs.shownUnitGroups.toSet(),
          isAutoSortEnabled = unitGroupBeforeAutoSorting.isEmpty(),
          autoSortDialogState = autoSortDialogState,
        )
      }
      .stateIn(viewModelScope, UnitGroupsUIState.Loading)

  fun setUnitGroupShown(unitGroup: UnitGroup, shown: Boolean) {
    viewModelScope.launch {
      userPrefsRepository.setUnitGroupShown(unitGroup, shown)
      _unitGroupBeforeAutoSorting.update { emptyList() }
    }
  }

  fun updateUnitGroupOrder(unitGroups: List<UnitGroup>) {
    viewModelScope.launch {
      userPrefsRepository.updateUnitGroupOrder(unitGroups)
      _unitGroupBeforeAutoSorting.update { emptyList() }
    }
  }

  fun autoSortUnitGroups() {
    _autoSortJob?.cancel()
    _autoSortJob =
      viewModelScope.launch(Dispatchers.Default) {
        _autoSortDialogState.update { AutoSortDialogState.IN_PROGRESS }
        val unitGroups = userPrefsRepository.unitGroupsPrefs.first().shownUnitGroups
        _unitGroupBeforeAutoSorting.update { unitGroups }

        val units =
          unitsRepository.filter(
            query = "",
            unitGroups = unitGroups,
            favoritesOnly = false,
            sorting = UnitsListSorting.USAGE,
          )
        val sortedUnitGroups = sortUnitGroupsByUsage(units)
        userPrefsRepository.updateShownUnitGroups(sortedUnitGroups)

        _autoSortDialogState.update { AutoSortDialogState.NONE }
      }
  }

  fun undoAutoSortUnitGroups() {
    viewModelScope.launch {
      userPrefsRepository.updateShownUnitGroups(_unitGroupBeforeAutoSorting.value)
      _unitGroupBeforeAutoSorting.update { emptyList() }
    }
  }

  fun updateAutoSortDialogState(value: AutoSortDialogState) {
    if (_autoSortJob?.isActive == true) return
    _autoSortDialogState.update { value }
  }
}

internal suspend fun sortUnitGroupsByUsage(units: Sequence<UnitSearchResultItem>): List<UnitGroup> =
  withContext(Dispatchers.Default) {
    units
      .groupBy { it.basicUnit.group }
      .mapValues { (_, units) -> units.sumOf { it.stats.frequency } }
      .toList()
      .sortedByDescending { it.second }
      .map { it.first }
  }
