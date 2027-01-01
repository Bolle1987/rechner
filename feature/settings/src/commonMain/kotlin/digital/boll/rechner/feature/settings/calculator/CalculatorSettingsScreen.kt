/*
 * Unitto is a calculator for Android
 * Copyright (c) 2023-2026 Elshan Agaev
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

package digital.boll.rechner.feature.settings.calculator

import androidx.compose.runtime.Composable
import digital.boll.rechner.core.common.collectAsStateWithLifecycleKMP
import digital.boll.rechner.core.datastore.CalculatorPreferences
import digital.boll.rechner.core.designsystem.icons.iconpack.Fraction
import digital.boll.rechner.core.designsystem.icons.iconpack.IconPack
import digital.boll.rechner.core.designsystem.icons.symbols.History
import digital.boll.rechner.core.designsystem.icons.symbols.MoveSelectionDown
import digital.boll.rechner.core.designsystem.icons.symbols.SplitscreenBottom
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.ui.EmptyScreen
import digital.boll.rechner.core.ui.NavigateUpButton
import digital.boll.rechner.feature.settings.components.SearchPage
import digital.boll.rechner.feature.settings.components.SettingsGroup
import digital.boll.rechner.feature.settings.components.SettingsPage
import digital.boll.rechner.feature.settings.components.SettingsToggle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.calculator_title
import rechner.core.common.generated.resources.calculator_title_short
import rechner.core.common.generated.resources.settings_fractional_output
import rechner.core.common.generated.resources.settings_history_view_button
import rechner.core.common.generated.resources.settings_history_view_button_support
import rechner.core.common.generated.resources.settings_only_partial_history
import rechner.core.common.generated.resources.settings_partial_history_view
import rechner.core.common.generated.resources.settings_partial_history_view_support
import rechner.core.common.generated.resources.settings_stepped_drag_gesture
import rechner.core.common.generated.resources.settings_stepped_drag_gesture_support

@Composable
internal fun CalculatorSettingsRoute(navigateUpAction: () -> Unit) {
  val viewModel: CalculatorSettingsViewModel = koinViewModel()
  when (val prefs = viewModel.prefs.collectAsStateWithLifecycleKMP().value) {
    null -> EmptyScreen()
    else ->
      CalculatorSettingsScreen(
        prefs = prefs,
        navigateUpAction = navigateUpAction,
        updatePartialHistoryView = viewModel::updatePartialHistoryView,
        updateSteppedPartialHistoryView = viewModel::updateSteppedPartialHistoryView,
        updateFractionalOutput = viewModel::updateFractionalOutput,
        updateOpenHistoryViewButton = viewModel::updateOpenHistoryViewButton,
      )
  }
}

@Composable
private fun CalculatorSettingsScreen(
  prefs: CalculatorPreferences,
  navigateUpAction: () -> Unit,
  updatePartialHistoryView: (Boolean) -> Unit,
  updateSteppedPartialHistoryView: (Boolean) -> Unit,
  updateOpenHistoryViewButton: (Boolean) -> Unit,
  updateFractionalOutput: (Boolean) -> Unit,
) {
  SettingsPage(
    title = stringResource(Res.string.calculator_title),
    shortTitle = stringResource(Res.string.calculator_title_short),
    navigationIcon = { NavigateUpButton(navigateUpAction) },
    searchPage = SearchPage.CALCULATOR,
  ) {
    SettingsGroup {
      SettingsToggle(
        IconPack.Fraction,
        stringResource(Res.string.settings_fractional_output),
        null,
        prefs.fractionalOutput,
        onChange = updateFractionalOutput,
      )
    }
    SettingsGroup {
      SettingsToggle(
        Symbols.History,
        stringResource(Res.string.settings_history_view_button),
        stringResource(Res.string.settings_history_view_button_support),
        prefs.openHistoryViewButton,
        onChange = updateOpenHistoryViewButton,
      )
      SettingsToggle(
        Symbols.SplitscreenBottom,
        stringResource(Res.string.settings_partial_history_view),
        stringResource(Res.string.settings_partial_history_view_support),
        prefs.partialHistoryView,
        onChange = updatePartialHistoryView,
      )
      SettingsToggle(
        Symbols.MoveSelectionDown,
        stringResource(Res.string.settings_stepped_drag_gesture),
        if (prefs.partialHistoryView) stringResource(Res.string.settings_stepped_drag_gesture_support)
        else stringResource(Res.string.settings_only_partial_history),
        prefs.steppedPartialHistoryView,
        enabled = prefs.partialHistoryView,
        onChange = updateSteppedPartialHistoryView,
      )
    }
  }
}
