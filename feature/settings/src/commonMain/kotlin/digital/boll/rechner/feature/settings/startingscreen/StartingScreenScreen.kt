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

import digital.boll.rechner.core.ui.LocalMenuIcons
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import digital.boll.rechner.core.ui.IconMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.common.collectAsStateWithLifecycleKMP
import digital.boll.rechner.core.designsystem.icons.symbols.AppShortcut
import digital.boll.rechner.core.designsystem.icons.symbols.Star
import digital.boll.rechner.core.designsystem.icons.symbols.StarFill
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.navigation.CalculatorStartRoute
import digital.boll.rechner.core.navigation.DrawerItem
import digital.boll.rechner.core.navigation.mainDrawerItems
import digital.boll.rechner.core.ui.AnchoredMenu
import digital.boll.rechner.core.ui.EmptyScreen
import digital.boll.rechner.core.ui.MenuHeader
import digital.boll.rechner.core.ui.NavigateUpButton
import digital.boll.rechner.core.ui.SwipeBox
import digital.boll.rechner.core.ui.SwipeSide
import digital.boll.rechner.feature.settings.components.SearchPage
import digital.boll.rechner.feature.settings.components.LocalRowStyle
import digital.boll.rechner.feature.settings.components.SettingsGroup
import digital.boll.rechner.feature.settings.components.SettingsPage
import digital.boll.rechner.feature.settings.components.ToggleOrderList
import digital.boll.rechner.feature.settings.components.ToggleOrderPageRow
import digital.boll.rechner.feature.settings.components.cardColor
import digital.boll.rechner.feature.settings.components.cardLine
import digital.boll.rechner.feature.settings.components.pageColor
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.settings_page_start
import rechner.core.common.generated.resources.settings_starting_screen
import rechner.core.common.generated.resources.tools_add_shortcut
import rechner.core.common.generated.resources.tools_set_start

@Composable
internal fun StartingScreenRoute(navigateUp: () -> Unit) {
  val viewModel: StartingScreenViewModel = koinViewModel()
  when (val prefs = viewModel.prefs.collectAsStateWithLifecycleKMP().value) {
    null -> EmptyScreen()
    else -> {
      StartingScreenScreen(
        startingScreenGraphId = prefs.startingScreen.routeId,
        tools = prefs.tools,
        hiddenTools = prefs.hiddenTools,
        updateStartingScreen = { viewModel.updateStartingScreen(it.topLevelRoute.routeId) },
        updateMenuTools = viewModel::updateMenuTools,
        hideTool = viewModel::hideTool,
        showTool = viewModel::showTool,
        navigateUp = navigateUp,
      )
    }
  }
}

@Composable
private fun StartingScreenScreen(
  startingScreenGraphId: String,
  tools: List<DrawerItem>,
  hiddenTools: List<DrawerItem>,
  updateStartingScreen: (DrawerItem) -> Unit,
  updateMenuTools: (List<DrawerItem>) -> Unit,
  hideTool: (DrawerItem) -> Unit,
  showTool: (DrawerItem) -> Unit,
  navigateUp: () -> Unit,
) {
  val shortcuts = rememberToolShortcuts()
  var order by remember(tools) { mutableStateOf(tools) }
  var menuFor by remember { mutableStateOf<DrawerItem?>(null) }
  val setStartLabel = stringResource(Res.string.tools_set_start)
  val shortcutLabel = stringResource(Res.string.tools_add_shortcut)
  val startLabel = stringResource(Res.string.settings_starting_screen)
  val names = mainDrawerItems.associateWith { stringResource(it.name) }
  fun isStart(tool: DrawerItem) = tool.topLevelRoute.routeId == startingScreenGraphId
  fun actions(tool: DrawerItem) = buildList {
    if (!isStart(tool)) add(ToolAction(setStartLabel, Symbols.Star) { updateStartingScreen(tool) })
    add(ToolAction(shortcutLabel, Symbols.AppShortcut) { shortcuts.pin(tool) })
  }

  SettingsPage(
    title = stringResource(Res.string.settings_page_start),
    navigationIcon = { NavigateUpButton(navigateUp) },
    searchPage = SearchPage.START,
  ) {
    val cards = LocalRowStyle.current.cards
    SettingsGroup {
      ToggleOrderList(
        order,
        modifier = Modifier.padding(vertical = if (cards) 6.dp else 0.dp),
        label = { names.getValue(it) },
        checked = { it !in hiddenTools },
        onCheckedChange = { tool, on -> if (on) showTool(tool) else hideTool(tool) },
        onMove = { tool, to -> order = order.toMutableList().apply { remove(tool); add(to, tool) } },
        selectable = { !isStart(it) },
        onMoveEnd = { updateMenuTools(order) },
        minHeight = ToggleOrderPageRow,
        start = if (cards) 16.dp else 20.dp,
        row = { Modifier.cardLine(it > 0) },
        badge = { tool ->
          if (isStart(tool)) {
            Icon(
              imageVector = Symbols.StarFill,
              contentDescription = startLabel,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(end = 8.dp).size(18.dp),
            )
          }
        },
        onClick = { menuFor = it },
        container = { tool, reordering, content ->
          ToolSwipe(
            title = names.getValue(tool),
            actions = actions(tool),
            isStart = isStart(tool),
            reordering = reordering,
            menuOpen = menuFor == tool,
            onMenuDismiss = { menuFor = null },
            setStart = { updateStartingScreen(tool) },
            pin = { shortcuts.pin(tool) },
            setStartLabel = setStartLabel,
            shortcutLabel = shortcutLabel,
            content = content,
          )
        },
      )
    }
  }
}

private class ToolAction(val label: String, val icon: ImageVector, val run: () -> Unit)

@Composable
private fun ToolSwipe(
  title: String,
  actions: List<ToolAction>,
  isStart: Boolean,
  reordering: Boolean,
  menuOpen: Boolean,
  onMenuDismiss: () -> Unit,
  setStart: () -> Unit,
  pin: () -> Unit,
  setStartLabel: String,
  shortcutLabel: String,
  content: @Composable () -> Unit,
) {
  Box(
    Modifier.semantics {
      customActions =
        actions.map { action ->
          CustomAccessibilityAction(action.label) {
            action.run()
            true
          }
        }
    }
  ) {
    SwipeBox(
      toRight = SwipeSide(Symbols.AppShortcut, shortcutLabel, onSwipe = pin),
      toLeft = if (isStart) null else SwipeSide(Symbols.Star, setStartLabel, onSwipe = setStart),
      enabled = !reordering,
      swipingBackground = cardColor(),
      content = content,
    )
    Box(Modifier.matchParentSize().wrapContentWidth(Alignment.Start)) {
      AnchoredMenu(menuOpen, onMenuDismiss, pageColor()) {
        MenuHeader(title)
        actions.forEach { action ->
          IconMenuItem(
            text = { Text(action.label) },
            leadingIcon = if (LocalMenuIcons.current) ({ Icon(action.icon, null) }) else null,
            onClick = {
              onMenuDismiss()
              action.run()
            },
          )
        }
      }
    }
  }
}

internal class ToolShortcuts(val pin: (DrawerItem) -> Unit)

@Composable internal expect fun rememberToolShortcuts(): ToolShortcuts

@Preview
@Composable
private fun StartingScreenPreview() {
  StartingScreenScreen(
    startingScreenGraphId = CalculatorStartRoute.routeId,
    tools = mainDrawerItems,
    hiddenTools = mainDrawerItems.takeLast(2),
    updateStartingScreen = {},
    updateMenuTools = {},
    hideTool = {},
    showTool = {},
    navigateUp = {},
  )
}
