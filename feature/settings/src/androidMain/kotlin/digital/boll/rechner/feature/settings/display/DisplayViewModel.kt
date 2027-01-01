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

package digital.boll.rechner.feature.settings.display

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import digital.boll.rechner.core.common.stateIn
import digital.boll.rechner.core.datastore.ReduceMotion
import digital.boll.rechner.core.datastore.UserPreferencesRepository
import digital.boll.rechner.core.theme.AppBackground
import digital.boll.rechner.core.theme.OwnColors
import digital.boll.rechner.core.theme.OwnScheme
import digital.boll.rechner.core.theme.ThemeMode
import digital.boll.rechner.feature.settings.updateWidgets
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class DisplayViewModel(private val userPrefsRepository: UserPreferencesRepository) : ViewModel() {

  val prefs = userPrefsRepository.settingsLookPrefs.stateIn(viewModelScope, null)

  val keepScreenOn = userPrefsRepository.generalPrefs.map { it.keepScreenOn }.stateIn(viewModelScope, null)

  fun updateTheme(theme: ThemeMode) {
    viewModelScope.launch { userPrefsRepository.updateTheme(theme) }
  }

  fun updateAppBackground(context: Context, background: AppBackground) =
    changeColors(context) { updateAppBackground(background) }

  fun useOwnColors(context: Context, start: OwnColors) = changeColors(context) { useOwnColors(start) }

  fun updateOwnColors(context: Context, colors: OwnColors) = changeColors(context) { updateOwnColors(colors) }

  private fun changeColors(context: Context, change: suspend UserPreferencesRepository.() -> Unit) {
    viewModelScope.launch {
      userPrefsRepository.change()
      updateWidgets(context)
    }
  }

  fun updateOwnSchemes(schemes: List<OwnScheme>) {
    viewModelScope.launch { userPrefsRepository.updateOwnSchemes(schemes) }
  }

  fun addRecentColor(color: Int) {
    viewModelScope.launch { userPrefsRepository.addRecentColor(color) }
  }

  fun updateColorPalette(palette: Boolean) {
    viewModelScope.launch { userPrefsRepository.updateColorPalette(palette) }
  }

  fun updateAccent(seed: Color?) {
    viewModelScope.launch { userPrefsRepository.updateAccent(seed?.value?.toLong()) }
  }

  fun updatePageTitles(enabled: Boolean) {
    viewModelScope.launch { userPrefsRepository.updatePageTitles(enabled) }
  }

  fun updateSettingsList(list: Boolean) {
    viewModelScope.launch { userPrefsRepository.updateSettingsList(list) }
  }

  fun updateSettingsIcons(icons: Boolean) {
    viewModelScope.launch { userPrefsRepository.updateSettingsIcons(icons) }
  }

  fun updateMenuIcons(icons: Boolean) {
    viewModelScope.launch { userPrefsRepository.updateMenuIcons(icons) }
  }

  fun updateTitleDivider(enabled: Boolean) {
    viewModelScope.launch { userPrefsRepository.updateTitleDivider(enabled) }
  }

  fun updateChoiceSheet(sheet: Boolean) {
    viewModelScope.launch { userPrefsRepository.updateChoiceSheet(sheet) }
  }

  fun updatePortraitOnly(portraitOnly: Boolean) {
    viewModelScope.launch { userPrefsRepository.updatePortraitOnly(portraitOnly) }
  }

  fun updateReduceMotion(reduceMotion: ReduceMotion) {
    viewModelScope.launch { userPrefsRepository.updateReduceMotion(reduceMotion) }
  }

  fun updateKeepScreenOn(enabled: Boolean) {
    viewModelScope.launch { userPrefsRepository.updateKeepScreenOn(enabled) }
  }
}
