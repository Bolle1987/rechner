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

package digital.boll.rechner.feature.settings.unitgroups

import androidx.compose.foundation.layout.padding
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.common.collectAsStateWithLifecycleKMP
import digital.boll.rechner.core.designsystem.icons.symbols.SwapVert
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.designsystem.icons.symbols.Undo
import digital.boll.rechner.core.model.converter.UnitGroup
import digital.boll.rechner.core.ui.dialogBorder
import digital.boll.rechner.core.ui.EmptyScreen
import digital.boll.rechner.core.ui.Labelled
import digital.boll.rechner.core.ui.NavigateUpButton
import digital.boll.rechner.feature.settings.components.SearchPage
import digital.boll.rechner.feature.settings.components.flashed
import digital.boll.rechner.feature.settings.components.LocalRowStyle
import digital.boll.rechner.feature.settings.components.SettingsGroup
import digital.boll.rechner.feature.settings.components.SettingsPage
import digital.boll.rechner.feature.settings.components.ToggleOrderList
import digital.boll.rechner.feature.settings.components.ToggleOrderPageRow
import digital.boll.rechner.feature.settings.components.cardLine
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.common_cancel
import rechner.core.common.generated.resources.common_sort
import rechner.core.common.generated.resources.settings_unit_groups_auto_sort
import rechner.core.common.generated.resources.settings_unit_groups_auto_sort_support
import rechner.core.common.generated.resources.settings_unit_groups_title
import rechner.core.common.generated.resources.settings_unit_groups_undo

@Composable
internal fun UnitGroupsRoute(navigateUpAction: () -> Unit) {
  val viewModel: UnitGroupsViewModel = koinViewModel()
  when (val uiState = viewModel.uiState.collectAsStateWithLifecycleKMP().value) {
    UnitGroupsUIState.Loading -> EmptyScreen()
    is UnitGroupsUIState.Ready ->
      UnitGroupsScreen(
        uiState = uiState,
        navigateUpAction = navigateUpAction,
        updateUnitGroupOrder = viewModel::updateUnitGroupOrder,
        setUnitGroupShown = viewModel::setUnitGroupShown,
        updateAutoSortDialogState = viewModel::updateAutoSortDialogState,
        autoSortUnitGroups = viewModel::autoSortUnitGroups,
        undoAutoSortUnitGroups = viewModel::undoAutoSortUnitGroups,
      )
  }
}

@Composable
private fun UnitGroupsScreen(
  uiState: UnitGroupsUIState.Ready,
  navigateUpAction: () -> Unit,
  updateUnitGroupOrder: (List<UnitGroup>) -> Unit,
  setUnitGroupShown: (UnitGroup, Boolean) -> Unit,
  autoSortUnitGroups: () -> Unit,
  undoAutoSortUnitGroups: () -> Unit,
  updateAutoSortDialogState: (AutoSortDialogState) -> Unit,
) {
  val showAutoSortDialog =
    remember(uiState.autoSortDialogState) {
      uiState.autoSortDialogState != AutoSortDialogState.NONE
    }
  val isSorting =
    remember(uiState.autoSortDialogState) {
      uiState.autoSortDialogState == AutoSortDialogState.IN_PROGRESS
    }

  var order by remember(uiState.unitGroups) { mutableStateOf(uiState.unitGroups) }

  SettingsPage(
    title = stringResource(Res.string.settings_unit_groups_title),
    navigationIcon = { NavigateUpButton(navigateUpAction) },
    searchPage = SearchPage.UNIT_GROUPS,
    actions = {
      AnimatedVisibility(
        visible = !uiState.isAutoSortEnabled,
        label = "Undo button",
        enter = fadeIn() + expandHorizontally(),
        exit = fadeOut() + shrinkHorizontally(),
      ) {
        val undo = stringResource(Res.string.settings_unit_groups_undo)
        Labelled(undo) {
          IconButton(
            onClick = undoAutoSortUnitGroups,
            enabled = !uiState.isAutoSortEnabled,
            shapes = IconButtonDefaults.shapes(),
          ) {
            Icon(Symbols.Undo, undo)
          }
        }
      }

      val autoSort = stringResource(Res.string.settings_unit_groups_auto_sort)
      Labelled(autoSort) {
        IconButton(
          onClick = { updateAutoSortDialogState(AutoSortDialogState.SHOW) },
          modifier = flashed(autoSort),
          enabled = uiState.isAutoSortEnabled,
          shapes = IconButtonDefaults.shapes(),
        ) {
          Icon(Symbols.SwapVert, autoSort)
        }
      }
    },
  ) {
    val names = UnitGroup.entries.associateWith { stringResource(it.res) }
    val cards = LocalRowStyle.current.cards
    SettingsGroup {
      ToggleOrderList(
        order,
        modifier = Modifier.padding(vertical = if (cards) 6.dp else 0.dp),
        label = { names.getValue(it) },
        checked = { it in uiState.shownUnitGroups },
        onCheckedChange = setUnitGroupShown,
        onMove = { group, to -> order = order.toMutableList().apply { remove(group); add(to, group) } },
        onMoveEnd = { updateUnitGroupOrder(order) },
        minHeight = ToggleOrderPageRow,
        start = if (cards) 16.dp else 20.dp,
        row = { Modifier.cardLine(it > 0) },
      )
    }
  }

  if (showAutoSortDialog) {
    AlertDialog(
      modifier = Modifier.dialogBorder(),
      containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
      tonalElevation = 0.dp,
      titleContentColor = MaterialTheme.colorScheme.onSurface,
      textContentColor = MaterialTheme.colorScheme.onSurface,
      icon = { Icon(Symbols.SwapVert, stringResource(Res.string.settings_unit_groups_auto_sort)) },
      onDismissRequest = { updateAutoSortDialogState(AutoSortDialogState.NONE) },
      confirmButton = {
        TextButton(
          onClick = autoSortUnitGroups,
          enabled = !isSorting,
          shapes = ButtonDefaults.shapes(),
        ) {
          Text(stringResource(Res.string.common_sort))
        }
      },
      dismissButton = {
        TextButton(
          onClick = { updateAutoSortDialogState(AutoSortDialogState.NONE) },
          enabled = !isSorting,
          shapes = ButtonDefaults.shapes(),
        ) {
          Text(stringResource(Res.string.common_cancel))
        }
      },
      title = { Text(stringResource(Res.string.settings_unit_groups_auto_sort)) },
      text = { Text(stringResource(Res.string.settings_unit_groups_auto_sort_support)) },
    )
  }
}

@Preview
@Composable
private fun PreviewUnitGroupsScreen() {
  UnitGroupsScreen(
    uiState =
      UnitGroupsUIState.Ready(
        unitGroups = UnitGroup.entries,
        shownUnitGroups = UnitGroup.entries.take(4).toSet(),
        isAutoSortEnabled = true,
        autoSortDialogState = AutoSortDialogState.NONE,
      ),
    navigateUpAction = {},
    updateUnitGroupOrder = {},
    setUnitGroupShown = { _, _ -> },
    updateAutoSortDialogState = {},
    autoSortUnitGroups = {},
    undoAutoSortUnitGroups = {},
  )
}
