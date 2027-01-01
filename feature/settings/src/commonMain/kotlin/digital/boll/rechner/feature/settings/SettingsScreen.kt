/*
 * Unitto is a calculator for Android
 * Copyright (c) 2022-2026 Elshan Agaev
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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.common.collectAsStateWithLifecycleKMP
import digital.boll.rechner.core.designsystem.LocalWindowSize
import digital.boll.rechner.core.designsystem.icons.symbols.Calculate
import digital.boll.rechner.core.designsystem.icons.symbols.Home
import digital.boll.rechner.core.designsystem.icons.symbols.Keyboard
import digital.boll.rechner.core.designsystem.icons.symbols.Palette
import digital.boll.rechner.core.designsystem.icons.symbols.Storage
import digital.boll.rechner.core.designsystem.icons.symbols.SwapHoriz
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.designsystem.icons.symbols._123
import digital.boll.rechner.core.model.converter.UnitGroup
import digital.boll.rechner.core.navigation.BodyMassDrawerItem
import digital.boll.rechner.core.navigation.CalculatorDrawerItem
import digital.boll.rechner.core.navigation.ConverterDrawerItem
import digital.boll.rechner.core.navigation.DateCalculatorDrawerItem
import digital.boll.rechner.core.navigation.DrawerItem
import digital.boll.rechner.core.navigation.PercentDrawerItem
import digital.boll.rechner.core.navigation.Route
import digital.boll.rechner.core.navigation.mainDrawerItems
import digital.boll.rechner.core.ui.DrawerButton
import digital.boll.rechner.core.ui.EmptyIcon
import digital.boll.rechner.core.ui.EmptyScreen
import digital.boll.rechner.core.ui.secondaryText
import digital.boll.rechner.core.ui.textfield.formatExpression
import digital.boll.rechner.feature.settings.components.AccentColor
import digital.boll.rechner.feature.settings.components.SearchPage
import digital.boll.rechner.feature.settings.components.RowStyle
import digital.boll.rechner.feature.settings.components.SearchButton
import digital.boll.rechner.feature.settings.components.SettingsGroup
import digital.boll.rechner.feature.settings.components.SettingsItem
import digital.boll.rechner.feature.settings.components.SettingsPage
import digital.boll.rechner.feature.settings.components.SettingsSpotlight
import digital.boll.rechner.feature.settings.components.Summary
import digital.boll.rechner.feature.settings.components.ownColorDetails
import digital.boll.rechner.feature.settings.components.rememberSearchHits
import digital.boll.rechner.feature.settings.keyboard.keypadLayoutName
import digital.boll.rechner.feature.settings.navigation.BackupRoute
import digital.boll.rechner.feature.settings.navigation.CalculatorSettingsRoute
import digital.boll.rechner.feature.settings.navigation.ConverterSettingsRoute
import digital.boll.rechner.feature.settings.navigation.DisplayRoute
import digital.boll.rechner.feature.settings.navigation.FormattingRoute
import digital.boll.rechner.feature.settings.navigation.KeyboardRoute
import digital.boll.rechner.feature.settings.navigation.StartingScreenRoute
import digital.boll.rechner.feature.settings.navigation.UnitGroupRoute
import digital.boll.rechner.core.theme.AppBackground
import digital.boll.rechner.core.theme.ThemeMode
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.body_mass_title_short
import rechner.core.common.generated.resources.calculator_title
import rechner.core.common.generated.resources.calculator_title_short
import rechner.core.common.generated.resources.converter_title
import rechner.core.common.generated.resources.converter_title_short
import rechner.core.common.generated.resources.date_calculator_title_short
import rechner.core.common.generated.resources.own_colors
import rechner.core.common.generated.resources.own_primary
import rechner.core.common.generated.resources.percent_title_short
import rechner.core.common.generated.resources.search_own_colors
import rechner.core.common.generated.resources.settings_accent
import rechner.core.common.generated.resources.settings_calculator_support
import rechner.core.common.generated.resources.settings_dark_mode
import rechner.core.common.generated.resources.settings_light_mode
import rechner.core.common.generated.resources.settings_page_app
import rechner.core.common.generated.resources.settings_page_app_summary
import rechner.core.common.generated.resources.settings_page_design
import rechner.core.common.generated.resources.settings_page_keyboard
import rechner.core.common.generated.resources.settings_page_numbers
import rechner.core.common.generated.resources.settings_page_start
import rechner.core.common.generated.resources.settings_precision_digits
import rechner.core.common.generated.resources.settings_app_background
import rechner.core.common.generated.resources.settings_background_dark_mode
import rechner.core.common.generated.resources.settings_background_neutral
import rechner.core.common.generated.resources.settings_search_dark_mode_hint
import rechner.core.common.generated.resources.settings_search_empty
import rechner.core.common.generated.resources.settings_theme_system
import rechner.core.common.generated.resources.settings_title
import rechner.core.common.generated.resources.settings_tools_hidden
import rechner.core.common.generated.resources.settings_tools_start
import rechner.core.common.generated.resources.settings_unit_groups_count

@Composable
internal fun SettingsRoute(openDrawer: () -> Unit, navControllerAction: (route: Route) -> Unit) {
  val viewModel: SettingsViewModel = koinViewModel()
  when (val uiState: SettingsUIState = viewModel.uiState.collectAsStateWithLifecycleKMP().value) {
    SettingsUIState.Loading -> EmptyScreen()
    is SettingsUIState.Ready ->
      SettingsScreen(uiState = uiState, openDrawer = openDrawer, navControllerAction = navControllerAction)
  }
}

private fun SearchPage.route(): Route =
  when (this) {
    SearchPage.DESIGN -> DisplayRoute
    SearchPage.START -> StartingScreenRoute
    SearchPage.NUMBERS -> FormattingRoute
    SearchPage.KEYBOARD -> KeyboardRoute
    SearchPage.CALCULATOR -> CalculatorSettingsRoute
    SearchPage.CONVERTER -> ConverterSettingsRoute
    SearchPage.UNIT_GROUPS -> UnitGroupRoute
    SearchPage.APP -> BackupRoute
  }

@Composable
private fun SettingsScreen(
  uiState: SettingsUIState.Ready,
  openDrawer: () -> Unit,
  navControllerAction: (Route) -> Unit,
) {
  val dot = " · "
  val look = uiState.look
  val theme =
    stringResource(
      when (look.theme) {
        ThemeMode.SYSTEM -> Res.string.settings_theme_system
        ThemeMode.LIGHT -> Res.string.settings_light_mode
        ThemeMode.DARK -> Res.string.settings_dark_mode
      }
    )
  val accent = stringResource(AccentColor.of(look.dynamicThemeEnabled, look.customColor).label)
  val ownColors = look.background == AppBackground.OWN
  val tools = uiState.tools
  val startTool =
    mainDrawerItems.firstOrNull { it.topLevelRoute.routeId == tools.startingScreen.routeId }
  val formatting = uiState.formatting
  val example =
    remember(formatting.formatterSymbols) {
      "123456.789".formatExpression(formatting.formatterSymbols)
    }

  var searchOpen by rememberSaveable { mutableStateOf(false) }
  val searchField = rememberTextFieldState()
  fun closeSearch() {
    searchOpen = false
    searchField.clearText()
  }
  val query = if (searchOpen) searchField.text.toString() else null
  val pageScroll = rememberScrollState()
  val scroll = if (query.isNullOrBlank()) pageScroll else key(query) { rememberScrollState() }

  SettingsPage(
    title = stringResource(Res.string.settings_title),
    navigationIcon = {
      if (LocalWindowSize.current.widthSizeClass != WindowWidthSizeClass.Expanded) {
        DrawerButton(openDrawer)
      }
    },
    style = RowStyle(cards = !look.settingsList, icons = true, main = true),
    search = if (searchOpen) searchField else null,
    onCloseSearch = ::closeSearch,
    scrollState = scroll,
    actions = {
      SearchButton { searchOpen = true }
    },
  ) {
    val search = query
    if (!search.isNullOrBlank()) {
      val hits = rememberSearchHits(search)
      if (hits.isEmpty()) {
        Column(
          Modifier.fillMaxWidth().padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          EmptyIcon()
          Text(
            stringResource(Res.string.settings_search_empty),
            Modifier.padding(top = 16.dp),
            color = secondaryText(),
            textAlign = TextAlign.Center,
          )
        }
      } else {
        SettingsGroup {
          hits.forEach { hit ->
            val pageTitle = stringResource(hit.page.title)
            val needsNeutral =
              hit.entry.title == Res.string.settings_background_dark_mode &&
              (look.background == AppBackground.TINTED || ownColors)
            val needsOwn = hit.entry.title in ownColorDetails && !ownColors
            val highlightTitle =
              when {
                needsNeutral || needsOwn -> stringResource(Res.string.settings_app_background)
                hit.entry.title == Res.string.settings_accent && ownColors -> stringResource(Res.string.own_primary)
                else -> hit.title
              }
            val summary =
              when {
                needsNeutral -> stringResource(
                  Res.string.settings_search_dark_mode_hint,
                  stringResource(Res.string.settings_background_neutral),
                )
                needsOwn -> stringResource(Res.string.search_own_colors)
                hit.entry.highlight -> pageTitle
                else -> hit.title
              }
            SettingsItem(
              hit.entry.icon,
              if (hit.entry.highlight) hit.title else pageTitle,
              summary,
              Summary.VALUE,
              subpage = true,
              onClick = {
                closeSearch()
                SettingsSpotlight.target = if (hit.entry.highlight) hit.page to highlightTitle else null
                navControllerAction(hit.page.route())
              },
            )
          }
        }
      }
      return@SettingsPage
    }
    SettingsGroup {
      SettingsItem(
        Symbols.Palette,
        stringResource(Res.string.settings_page_design),
        if (ownColors) stringResource(Res.string.own_colors) else theme + dot + accent,
        subpage = true,
        onClick = { navControllerAction(DisplayRoute) },
      )
    }
    SettingsGroup {
      SettingsItem(
        Symbols.Home,
        stringResource(Res.string.settings_page_start),
        listOfNotNull(
            startTool?.let { stringResource(Res.string.settings_tools_start, stringResource(it.shortName)) },
            tools.hiddenTools.size.takeIf { it > 0 }?.let {
              pluralStringResource(Res.plurals.settings_tools_hidden, it, it)
            },
          )
          .joinToString(dot),
        subpage = true,
        onClick = { navControllerAction(StartingScreenRoute) },
      )
      SettingsItem(
        Symbols._123,
        stringResource(Res.string.settings_page_numbers),
        example +
          dot +
          pluralStringResource(
            Res.plurals.settings_precision_digits,
            formatting.digitsPrecision,
            formatting.digitsPrecision,
          ),
        subpage = true,
        onClick = { navControllerAction(FormattingRoute) },
      )
      SettingsItem(
        Symbols.Keyboard,
        stringResource(Res.string.settings_page_keyboard),
        keypadLayoutName(uiState.display.keypadLayout),
        subpage = true,
        onClick = { navControllerAction(KeyboardRoute) },
      )
    }
    SettingsGroup {
      SettingsItem(
        Symbols.Calculate,
        stringResource(Res.string.calculator_title),
        stringResource(Res.string.settings_calculator_support),
        subpage = true,
        onClick = { navControllerAction(CalculatorSettingsRoute) },
      )
      SettingsItem(
        Symbols.SwapHoriz,
        stringResource(Res.string.converter_title),
        stringResource(
          Res.string.settings_unit_groups_count,
          uiState.converter.shownUnitGroups.size,
          UnitGroup.entries.size,
        ),
        subpage = true,
        onClick = { navControllerAction(ConverterSettingsRoute) },
      )
    }
    SettingsGroup {
      SettingsItem(
        Symbols.Storage,
        stringResource(Res.string.settings_page_app),
        stringResource(Res.string.settings_page_app_summary),
        subpage = true,
        onClick = { navControllerAction(BackupRoute) },
      )
    }
  }
}

private val DrawerItem.shortName: StringResource
  get() =
    when (this) {
      CalculatorDrawerItem -> Res.string.calculator_title_short
      ConverterDrawerItem -> Res.string.converter_title_short
      PercentDrawerItem -> Res.string.percent_title_short
      DateCalculatorDrawerItem -> Res.string.date_calculator_title_short
      BodyMassDrawerItem -> Res.string.body_mass_title_short
      else -> name
    }

@Composable internal expect fun AppInfoButton()
