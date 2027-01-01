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

package digital.boll.rechner.feature.settings.converter

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import digital.boll.rechner.core.common.collectAsStateWithLifecycleKMP
import digital.boll.rechner.core.datastore.ConverterPreferences
import digital.boll.rechner.core.designsystem.icons.symbols.Rule
import digital.boll.rechner.core.designsystem.icons.symbols.Sort
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.designsystem.icons.symbols.Timer
import digital.boll.rechner.core.model.converter.UnitGroup
import digital.boll.rechner.core.model.converter.UnitsListSorting
import digital.boll.rechner.core.ui.ChoiceDialog
import digital.boll.rechner.core.ui.EmptyScreen
import digital.boll.rechner.core.ui.NavigateUpButton
import digital.boll.rechner.feature.settings.components.SearchPage
import digital.boll.rechner.feature.settings.components.SettingsChoice
import digital.boll.rechner.feature.settings.components.SettingsGroup
import digital.boll.rechner.feature.settings.components.SettingsItem
import digital.boll.rechner.feature.settings.components.SettingsPage
import digital.boll.rechner.feature.settings.components.SettingsToggle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.converter_title
import rechner.core.common.generated.resources.converter_title_short
import rechner.core.common.generated.resources.settings_count_of
import rechner.core.common.generated.resources.settings_format_time
import rechner.core.common.generated.resources.settings_format_time_support
import rechner.core.common.generated.resources.settings_unit_groups_title
import rechner.core.common.generated.resources.settings_units_sorting

@Composable
internal fun ConverterSettingsRoute(navigateUpAction: () -> Unit, navigateToUnitsGroup: () -> Unit) {
  val viewModel: ConverterSettingsViewModel = koinViewModel()
  when (val prefs = viewModel.prefs.collectAsStateWithLifecycleKMP().value) {
    null -> EmptyScreen()
    else ->
      ConverterSettingsScreen(
        prefs = prefs,
        navigateUpAction = navigateUpAction,
        navigateToUnitsGroup = navigateToUnitsGroup,
        updateUnitConverterFormatTime = viewModel::updateUnitConverterFormatTime,
        updateUnitConverterSorting = viewModel::updateUnitConverterSorting,
      )
  }
}

@Composable
private fun ConverterSettingsScreen(
  prefs: ConverterPreferences,
  navigateUpAction: () -> Unit,
  navigateToUnitsGroup: () -> Unit,
  updateUnitConverterFormatTime: (Boolean) -> Unit,
  updateUnitConverterSorting: (UnitsListSorting) -> Unit,
) {
  var sortingOpen by rememberSaveable { mutableStateOf(false) }
  SettingsPage(
    title = stringResource(Res.string.converter_title),
    shortTitle = stringResource(Res.string.converter_title_short),
    navigationIcon = { NavigateUpButton(navigateUpAction) },
    searchPage = SearchPage.CONVERTER,
  ) {
    SettingsGroup {
      SettingsItem(
        Symbols.Rule,
        stringResource(Res.string.settings_unit_groups_title),
        stringResource(
          Res.string.settings_count_of,
          prefs.shownUnitGroups.size,
          UnitGroup.entries.size,
        ),
        subpage = true,
        onClick = navigateToUnitsGroup,
      )
      SettingsChoice(
        Symbols.Sort,
        stringResource(Res.string.settings_units_sorting),
        stringResource(prefs.unitConverterSorting.res),
      ) {
        sortingOpen = true
      }
      SettingsToggle(
        Symbols.Timer,
        stringResource(Res.string.settings_format_time),
        stringResource(Res.string.settings_format_time_support),
        prefs.unitConverterFormatTime,
        onChange = updateUnitConverterFormatTime,
      )
    }
  }

  if (sortingOpen) {
    ChoiceDialog(
      title = stringResource(Res.string.settings_units_sorting),
      options = UnitsListSorting.entries.map { it to stringResource(it.res) },
      selected = prefs.unitConverterSorting,
      onSelect = updateUnitConverterSorting,
      onDismiss = { sortingOpen = false },
    )
  }
}
