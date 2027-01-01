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

package digital.boll.rechner.feature.settings

import digital.boll.rechner.core.datastore.CalculatorPreferences
import digital.boll.rechner.core.datastore.ConverterPreferences
import digital.boll.rechner.core.datastore.DisplayPreferences
import digital.boll.rechner.core.datastore.FormattingPreferences
import digital.boll.rechner.core.datastore.SettingsExitDelay
import digital.boll.rechner.core.datastore.SettingsLookPreferences
import digital.boll.rechner.core.datastore.StartingScreenPreferences

internal sealed class SettingsUIState {
  data object Loading : SettingsUIState()

  data class Ready(
    val settingsExitDelay: SettingsExitDelay,
    val doubleBackToExit: Boolean,
    val publicIpConsent: Boolean,
    val cloudBackup: Boolean,
    val cacheSize: Int,
    val look: SettingsLookPreferences,
    val tools: StartingScreenPreferences,
    val formatting: FormattingPreferences,
    val display: DisplayPreferences,
    val calculator: CalculatorPreferences,
    val converter: ConverterPreferences,
  ) : SettingsUIState()
}
