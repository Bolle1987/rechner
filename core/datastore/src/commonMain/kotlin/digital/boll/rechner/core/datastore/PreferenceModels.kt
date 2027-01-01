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
import digital.boll.rechner.core.model.converter.UnitGroup
import digital.boll.rechner.core.model.converter.UnitsListSorting
import digital.boll.rechner.core.navigation.DrawerItem
import digital.boll.rechner.core.navigation.Route
import digital.boll.rechner.core.navigation.TopLevelRoute
import digital.boll.rechner.core.theme.AppBackground
import digital.boll.rechner.core.theme.OwnColors
import digital.boll.rechner.core.theme.OwnScheme
import digital.boll.rechner.core.theme.ThemeMode

data class AppPreferences(
  val theme: ThemeMode,
  val dynamicThemeEnabled: Boolean,
  val background: AppBackground,
  val ownColors: OwnColors,
  val customColor: Long,
  val startingScreen: Route,
  val menuTools: List<DrawerItem>,
  val menuIcons: Boolean,
  val titleDivider: Boolean,
  val pageTitles: Boolean,
  val squareKeys: Boolean,
  val vibrationsEnabled: Boolean,
  val keepScreenOn: Boolean,
  val settingsExitDelay: SettingsExitDelay,
  val doubleBackToExit: Boolean,
  val portraitOnly: Boolean,
  val reduceMotion: ReduceMotion,
) {
  val activeOwnColors: OwnColors?
    get() = ownColors.takeIf { background == AppBackground.OWN }
}

/** OFF keeps animations even when Android removes them. */
enum class ReduceMotion(val code: String) {
  SYSTEM("SYSTEM"),
  ON("ON"),
  OFF("OFF"),
}

enum class SettingsExitDelay(val code: String, private val minutes: Int?) {
  ALWAYS("ALWAYS", 0),
  FIVE("FIVE", 5),
  FIFTEEN("FIFTEEN", 15),
  THIRTY("THIRTY", 30),
  HOUR("HOUR", 60),
  NEVER("NEVER", null);

  fun elapsed(durationMs: Long): Boolean = minutes != null && durationMs >= minutes * 60_000L
}

data class GeneralPreferences(
  val vibrationsEnabled: Boolean,
  val keepScreenOn: Boolean,
  val settingsExitDelay: SettingsExitDelay,
  val doubleBackToExit: Boolean,
  val publicIpConsent: Boolean,
  val cloudBackup: Boolean,
)

data class CalculatorPreferences(
  val radianMode: Boolean,
  val formatterSymbols: FormatterSymbols,
  val keypadLayout: KeypadLayout,
  val clearKeyLabel: ClearKeyLabel,
  val additionalButtons: Boolean,
  val inverseMode: Boolean,
  val partialHistoryView: Boolean,
  val steppedPartialHistoryView: Boolean,
  val initialPartialHistoryView: Boolean,
  val openHistoryViewButton: Boolean,
  val fractionalOutput: Boolean,
  val digitsPrecision: Int,
)

data class ConverterPreferences(
  val formatterSymbols: FormatterSymbols,
  val keypadLayout: KeypadLayout,
  val clearKeyLabel: ClearKeyLabel,
  val digitsPrecision: Int,
  val unitConverterFormatTime: Boolean,
  val unitConverterSorting: UnitsListSorting,
  val shownUnitGroups: List<UnitGroup>,
  val unitConverterFavoritesOnly: Boolean,
  val latestLeftSide: String,
  val latestRightSide: String,
)

data class DisplayPreferences(val keypadLayout: KeypadLayout, val clearKeyLabel: ClearKeyLabel)

data class SettingsLookPreferences(
  val theme: ThemeMode,
  val background: AppBackground,
  val ownColors: OwnColors,
  val ownSchemes: List<OwnScheme>,
  val ownColorsConfirmed: Boolean,
  val recentColors: List<Int>,
  val colorPalette: Boolean,
  val dynamicThemeEnabled: Boolean,
  val customColor: Long,
  val settingsList: Boolean,
  val settingsIcons: Boolean,
  val menuIcons: Boolean,
  val titleDivider: Boolean,
  val pageTitles: Boolean,
  val choiceSheet: Boolean,
  val portraitOnly: Boolean,
  val reduceMotion: ReduceMotion,
)

data class FormattingPreferences(
  val digitsPrecision: Int,
  val formatterSymbols: FormatterSymbols,
)

data class RegionPreferences(val regionCurrency: String, val regionTaxRate: String, val percentTaxRate: String)

data class UnitGroupsPreferences(val unitGroupOrder: List<UnitGroup>, val shownUnitGroups: List<UnitGroup>)

data class AddSubtractPreferences(val formatterSymbols: FormatterSymbols)

data class BodyMassPreferences(val formatterSymbols: FormatterSymbols)

data class StartingScreenPreferences(
  val startingScreen: TopLevelRoute,
  val tools: List<DrawerItem>,
  val hiddenTools: List<DrawerItem>,
)
