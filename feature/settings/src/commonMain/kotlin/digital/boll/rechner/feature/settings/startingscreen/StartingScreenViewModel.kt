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

package digital.boll.rechner.feature.settings.startingscreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import digital.boll.rechner.core.common.stateIn
import digital.boll.rechner.core.datastore.UserPreferencesRepository
import digital.boll.rechner.core.navigation.DrawerItem
import kotlinx.coroutines.launch

internal class StartingScreenViewModel(private val userPrefsRepository: UserPreferencesRepository) :
  ViewModel() {
  val prefs = userPrefsRepository.startingScreenPrefs.stateIn(viewModelScope, null)

  fun updateStartingScreen(startingScreen: String) =
    viewModelScope.launch { userPrefsRepository.updateStartingScreen(startingScreen) }

  fun updateMenuTools(tools: List<DrawerItem>) =
    viewModelScope.launch {
      userPrefsRepository.updateMenuTools(tools.map { it.topLevelRoute.routeId })
    }

  fun hideTool(tool: DrawerItem) =
    viewModelScope.launch { userPrefsRepository.hideTool(tool.topLevelRoute.routeId) }

  fun showTool(tool: DrawerItem) =
    viewModelScope.launch { userPrefsRepository.showTool(tool.topLevelRoute.routeId) }
}
