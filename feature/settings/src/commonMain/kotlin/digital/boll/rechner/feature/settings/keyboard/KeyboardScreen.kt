/*
 * Rechner
 * Copyright (c) 2027 Bolle - https://github.com/Bolle1987
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package digital.boll.rechner.feature.settings.keyboard

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import digital.boll.rechner.core.common.ClearKeyLabel
import digital.boll.rechner.core.common.KeypadLayout
import digital.boll.rechner.core.common.collectAsStateWithLifecycleKMP
import digital.boll.rechner.core.common.stateIn
import digital.boll.rechner.core.datastore.UserPreferencesRepository
import digital.boll.rechner.core.designsystem.LocalSquareKeys
import digital.boll.rechner.core.designsystem.icons.iconpack.ClearBold
import digital.boll.rechner.core.designsystem.icons.iconpack.IconPack
import digital.boll.rechner.core.designsystem.icons.symbols.Keyboard
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.designsystem.icons.symbols.Vibration
import digital.boll.rechner.core.ui.EmptyScreen
import digital.boll.rechner.core.ui.NavigateUpButton
import digital.boll.rechner.feature.settings.components.SearchPage
import digital.boll.rechner.feature.settings.components.Segment
import digital.boll.rechner.feature.settings.components.SettingsGroup
import digital.boll.rechner.feature.settings.components.SettingsPage
import digital.boll.rechner.feature.settings.components.SettingsSegments
import digital.boll.rechner.feature.settings.components.SettingsToggle
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.settings_clear_key_label
import rechner.core.common.generated.resources.settings_key_shape
import rechner.core.common.generated.resources.settings_key_shape_round
import rechner.core.common.generated.resources.settings_key_shape_square
import rechner.core.common.generated.resources.settings_page_keyboard
import rechner.core.common.generated.resources.settings_vibrations
import rechner.core.common.generated.resources.settings_vibrations_support

internal data class KeyboardPrefs(
  val keypadLayout: KeypadLayout,
  val clearKeyLabel: ClearKeyLabel,
  val decimalSeparator: String,
  val vibrations: Boolean,
)

internal class KeyboardViewModel(
  private val userPrefsRepository: UserPreferencesRepository,
  private val updateWidgets: () -> Unit,
) : ViewModel() {
  val prefs =
    combine(
        userPrefsRepository.displayPrefs,
        userPrefsRepository.formattingPrefs,
        userPrefsRepository.generalPrefs,
      ) { display, formatting, general ->
        KeyboardPrefs(
          display.keypadLayout,
          display.clearKeyLabel,
          formatting.formatterSymbols.decimalSeparator,
          general.vibrationsEnabled,
        )
      }
      .stateIn(viewModelScope, null)

  fun updateKeypadLayout(layout: KeypadLayout) =
    viewModelScope.launch { userPrefsRepository.updateKeypadLayout(layout) }

  fun updateClearKeyLabel(label: ClearKeyLabel) =
    viewModelScope.launch { userPrefsRepository.updateClearKeyLabel(label) }

  fun updateSquareKeys(enabled: Boolean) =
    viewModelScope.launch {
      userPrefsRepository.updateSquareKeys(enabled)
      updateWidgets()
    }

  fun updateVibrations(enabled: Boolean) =
    viewModelScope.launch { userPrefsRepository.updateVibrations(enabled) }
}

@Composable
internal fun KeyboardRoute(navigateUp: () -> Unit) {
  val viewModel: KeyboardViewModel = koinViewModel()
  val prefs = viewModel.prefs.collectAsStateWithLifecycleKMP().value ?: return EmptyScreen()
  SettingsPage(
    title = stringResource(Res.string.settings_page_keyboard),
    navigationIcon = { NavigateUpButton(navigateUp) },
    searchPage = SearchPage.KEYBOARD,
  ) {
    SettingsGroup {
      SettingsToggle(
        Symbols.Vibration,
        stringResource(Res.string.settings_vibrations),
        stringResource(Res.string.settings_vibrations_support),
        prefs.vibrations,
        onChange = { viewModel.updateVibrations(it) },
      )
      SettingsSegments(
        IconPack.ClearBold,
        stringResource(Res.string.settings_clear_key_label),
        listOf(Segment(ClearKeyLabel.C, "C"), Segment(ClearKeyLabel.AC, "AC")),
        prefs.clearKeyLabel,
        onSelect = { viewModel.updateClearKeyLabel(it) },
      )
      SettingsSegments(
        Symbols.Keyboard,
        stringResource(Res.string.settings_key_shape),
        listOf(
          Segment(true, stringResource(Res.string.settings_key_shape_square)),
          Segment(false, stringResource(Res.string.settings_key_shape_round)),
        ),
        LocalSquareKeys.current,
        onSelect = { viewModel.updateSquareKeys(it) },
      )
    }
    KeypadLayoutSettings(
      storedLayout = prefs.keypadLayout,
      clearKeyLabel = prefs.clearKeyLabel,
      decimalSeparator = prefs.decimalSeparator,
      save = viewModel::updateKeypadLayout,
    )
  }
}
