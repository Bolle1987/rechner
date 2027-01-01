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

package digital.boll.rechner.core.datastore

import digital.boll.rechner.core.common.ClearKeyLabel
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.common.KeypadLayout
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.data.converter.UnitID
import digital.boll.rechner.core.model.converter.UnitGroup
import digital.boll.rechner.core.model.converter.UnitsListSorting
import digital.boll.rechner.core.navigation.CalculatorStartRoute
import digital.boll.rechner.core.navigation.TopLevelRoute
import digital.boll.rechner.core.theme.AppBackground
import digital.boll.rechner.core.theme.OwnColors
import digital.boll.rechner.core.theme.OwnScheme
import digital.boll.rechner.core.theme.ThemeMode
import digital.boll.rechner.core.common.ShortcutSelection
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
  val appPrefs: Flow<AppPreferences>
  val generalPrefs: Flow<GeneralPreferences>
  val calculatorPrefs: Flow<CalculatorPreferences>
  val converterPrefs: Flow<ConverterPreferences>
  val displayPrefs: Flow<DisplayPreferences>
  val formattingPrefs: Flow<FormattingPreferences>
  val unitGroupsPrefs: Flow<UnitGroupsPreferences>
  val addSubtractPrefs: Flow<AddSubtractPreferences>
  val bodyMassPrefs: Flow<BodyMassPreferences>
  val startingScreenPrefs: Flow<StartingScreenPreferences>
  val settingsLookPrefs: Flow<SettingsLookPreferences>
  val launcherShortcutsPrefs: Flow<ShortcutSelection>
  val shortcutGraphitePrefs: Flow<Boolean>
  suspend fun updateShortcutGraphite(graphite: Boolean)

  val regionPrefs: Flow<RegionPreferences>

  companion object Defaults {
    const val DEFAULT_SHORTCUT_GRAPHITE = true

    const val DEFAULT_DYNAMIC_THEME_ENABLED = true

    val theme: ThemeMode
      get() = ThemeMode.SYSTEM

    val background: AppBackground
      get() = AppBackground.NEUTRAL

    val ownColors: OwnColors
      get() = OwnColors.DARK

    const val DEFAULT_COLOR_PALETTE = false

    const val DEFAULT_SETTINGS_LIST = false

    const val DEFAULT_SETTINGS_ICONS = false
    const val DEFAULT_MENU_ICONS = false
    const val DEFAULT_TITLE_DIVIDER = false

    const val DEFAULT_CHOICE_SHEET = false

    const val DEFAULT_PORTRAIT_ONLY = false

    val reduceMotion: ReduceMotion
      get() = ReduceMotion.SYSTEM

    const val DEFAULT_CUSTOM_COLOR = 16L

    val startingScreen: TopLevelRoute
      get() = CalculatorStartRoute

    const val DEFAULT_VIBRATIONS_ENABLED = true

    const val DEFAULT_KEEP_SCREEN_ON = false

    val settingsExitDelay: SettingsExitDelay
      get() = SettingsExitDelay.FIVE

    const val DEFAULT_DOUBLE_BACK_TO_EXIT = false

    const val DEFAULT_PUBLIC_IP_CONSENT = false

    const val DEFAULT_CLOUD_BACKUP = false

    const val DEFAULT_RADIAN_MODE = true

    val formatterSymbols: FormatterSymbols
      get() = FormatterSymbols(Token.SPACE, Token.PERIOD, false)

    const val DEFAULT_PARTIAL_HISTORY_VIEW = true

    const val DEFAULT_STEPPED_PARTIAL_HISTORY_VIEW = true

    const val DEFAULT_INITIAL_PARTIAL_HISTORY_VIEW = false

    const val DEFAULT_OPEN_HISTORY_VIEW_BUTTON = false

    const val DEFAULT_DIGITS_PRECISION = 3

    const val DEFAULT_UNIT_CONVERTER_FORMAT_TIME = false

    val unitConverterSorting: UnitsListSorting
      get() = UnitsListSorting.USAGE

    val shownUnitGroups: List<UnitGroup>
      get() = UnitGroup.entries

    const val DEFAULT_UNIT_CONVERTER_FAVORITES_ONLY = false

    val latestLeftSide: String
      get() = UnitID.kilometer

    val latestRightSide: String
      get() = UnitID.mile

    const val DEFAULT_ADDITIONAL_BUTTONS = false

    const val DEFAULT_FRACTIONAL_OUTPUT = true

    const val DEFAULT_INVERSE_MODE = false
  }

  suspend fun updateDigitsPrecision(precision: Int)

  suspend fun updateFormatterSymbols(groupingSeparator: String, decimalSeparator: String, indianGrouping: Boolean)

  suspend fun updateLatestPairOfUnits(unitFrom: String, unitTo: String)

  /** Empty for the currency of the phone's region. */
  suspend fun updateRegionCurrency(currency: String)

  /** Empty for the rate of the phone's region; also drops the rate last entered in the percent screen. */
  suspend fun updateRegionTaxRate(rate: String)

  suspend fun updatePercentTaxRate(rate: String)

  suspend fun updateTheme(theme: ThemeMode)

  suspend fun updateAccent(seed: Long?)

  suspend fun updatePageTitles(enabled: Boolean)

  suspend fun updateAppBackground(background: AppBackground)

  suspend fun useOwnColors(initial: OwnColors)

  suspend fun updateOwnColors(colors: OwnColors)

  suspend fun updateOwnSchemes(schemes: List<OwnScheme>)

  suspend fun addRecentColor(color: Int)

  suspend fun updateColorPalette(palette: Boolean)

  suspend fun updateSettingsList(list: Boolean)

  suspend fun updateSettingsIcons(icons: Boolean)
  suspend fun updateMenuIcons(icons: Boolean)
  suspend fun updateTitleDivider(enabled: Boolean)

  suspend fun updateChoiceSheet(sheet: Boolean)

  suspend fun updatePortraitOnly(portraitOnly: Boolean)

  suspend fun updateReduceMotion(reduceMotion: ReduceMotion)

  suspend fun updateLauncherShortcuts(selection: ShortcutSelection)

  /** Also brings the tool back into the menu if it was hidden. */
  suspend fun updateStartingScreen(graphId: String)

  /** [routeIds] lists all tools, hidden ones included. */
  suspend fun updateMenuTools(routeIds: List<String>)

  /** The tool the app starts with stays in the menu. */
  suspend fun hideTool(routeId: String)

  suspend fun showTool(routeId: String)

  suspend fun updateShownUnitGroups(shownUnitGroups: List<UnitGroup>)

  suspend fun setUnitGroupShown(unitGroup: UnitGroup, shown: Boolean)

  /** [unitGroups] lists all groups, hidden ones included. */
  suspend fun updateUnitGroupOrder(unitGroups: List<UnitGroup>)

  suspend fun updateVibrations(enabled: Boolean)

  suspend fun updateKeepScreenOn(enabled: Boolean)

  suspend fun updateSettingsExitDelay(delay: SettingsExitDelay)

  suspend fun updateDoubleBackToExit(enabled: Boolean)

  suspend fun updatePublicIpConsent(given: Boolean)

  suspend fun updateCloudBackup(enabled: Boolean)

  suspend fun updateKeypadLayout(layout: KeypadLayout)

  suspend fun updateSquareKeys(enabled: Boolean)

  suspend fun updateClearKeyLabel(label: ClearKeyLabel)

  suspend fun updateRadianMode(radianMode: Boolean)

  suspend fun updateUnitConverterFavoritesOnly(enabled: Boolean)

  suspend fun updateUnitConverterFormatTime(enabled: Boolean)

  suspend fun updateUnitConverterSorting(sorting: UnitsListSorting)

  suspend fun updatePartialHistoryView(enabled: Boolean)

  suspend fun updateSteppedPartialHistoryView(enabled: Boolean)

  suspend fun updateInitialPartialHistoryView(enabled: Boolean)

  suspend fun updateOpenHistoryViewButton(enabled: Boolean)

  suspend fun updateFractionalOutput(enabled: Boolean)

  suspend fun updateAdditionalButtons(enabled: Boolean)

  suspend fun updateInverseMode(enabled: Boolean)
}

internal fun List<UnitGroup>.packToString(): String = joinToString(",") { it.code }
