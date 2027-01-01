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

package digital.boll.rechner.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import digital.boll.rechner.core.common.defaultIODispatcher
import digital.boll.rechner.core.common.stateIn
import digital.boll.rechner.core.database.CurrencyRatesDao
import digital.boll.rechner.core.datastore.CalculatorPreferences
import digital.boll.rechner.core.datastore.DisplayPreferences
import digital.boll.rechner.core.datastore.FormattingPreferences
import digital.boll.rechner.core.datastore.SettingsExitDelay
import digital.boll.rechner.core.datastore.SettingsLookPreferences
import digital.boll.rechner.core.datastore.StartingScreenPreferences
import digital.boll.rechner.core.datastore.UserPreferencesRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

internal class SettingsViewModel(
  private val userPrefsRepository: UserPreferencesRepository,
  private val currencyRatesDao: CurrencyRatesDao,
) : ViewModel() {
  private val pages =
    combine(
      userPrefsRepository.settingsLookPrefs,
      userPrefsRepository.startingScreenPrefs,
      userPrefsRepository.formattingPrefs,
      userPrefsRepository.displayPrefs,
      userPrefsRepository.calculatorPrefs,
    ) { look, tools, formatting, display, calculator ->
      Pages(look, tools, formatting, display, calculator)
    }

  val uiState =
    combine(
        userPrefsRepository.generalPrefs,
        currencyRatesDao.size(),
        pages,
        userPrefsRepository.converterPrefs,
      ) { prefs, cacheSize, pages, converter ->
        SettingsUIState.Ready(
          settingsExitDelay = prefs.settingsExitDelay,
          doubleBackToExit = prefs.doubleBackToExit,
          publicIpConsent = prefs.publicIpConsent,
          cloudBackup = prefs.cloudBackup,
          cacheSize = cacheSize,
          look = pages.look,
          tools = pages.tools,
          formatting = pages.formatting,
          display = pages.display,
          calculator = pages.calculator,
          converter = converter,
        )
      }
      .stateIn(viewModelScope, SettingsUIState.Loading)

  private data class Pages(
    val look: SettingsLookPreferences,
    val tools: StartingScreenPreferences,
    val formatting: FormattingPreferences,
    val display: DisplayPreferences,
    val calculator: CalculatorPreferences,
  )

  fun updateSettingsExitDelay(delay: SettingsExitDelay) =
    viewModelScope.launch { userPrefsRepository.updateSettingsExitDelay(delay) }

  fun updateDoubleBackToExit(enabled: Boolean) =
    viewModelScope.launch { userPrefsRepository.updateDoubleBackToExit(enabled) }

  fun updatePublicIpConsent(given: Boolean) =
    viewModelScope.launch { userPrefsRepository.updatePublicIpConsent(given) }

  fun updateCloudBackup(enabled: Boolean) =
    viewModelScope.launch { userPrefsRepository.updateCloudBackup(enabled) }

  fun clearCache() = viewModelScope.launch(defaultIODispatcher) { currencyRatesDao.clear() }
}
