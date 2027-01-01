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

package digital.boll.rechner.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import digital.boll.rechner.core.common.ClearKeyLabel
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.common.KeypadLayout
import digital.boll.rechner.core.common.MAX_PRECISION
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.datastore.UserPreferencesRepository.Defaults
import digital.boll.rechner.core.model.converter.UnitGroup
import digital.boll.rechner.core.model.converter.UnitsListSorting
import digital.boll.rechner.core.navigation.DrawerItem
import digital.boll.rechner.core.navigation.graphRoutes
import digital.boll.rechner.core.navigation.mainDrawerItems
import digital.boll.rechner.core.navigation.defaultLauncherShortcuts
import digital.boll.rechner.core.navigation.launcherShortcutActions
import digital.boll.rechner.core.common.ShortcutSelection
import digital.boll.rechner.core.theme.AppBackground
import digital.boll.rechner.core.theme.ColorSource
import digital.boll.rechner.core.theme.OwnColors
import digital.boll.rechner.core.theme.OwnScheme
import digital.boll.rechner.core.theme.RECENT_COLORS
import digital.boll.rechner.core.theme.ThemeMode
import digital.boll.rechner.core.theme.decode
import digital.boll.rechner.core.theme.encode
import digital.boll.rechner.core.theme.recentColors
import java.io.IOException
import java.text.Collator
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class UserPreferencesRepositoryImpl(private val dataStore: DataStore<Preferences>) :
  UserPreferencesRepository {
  private val data =
    dataStore.data.catch { if (it is IOException) emit(emptyPreferences()) else throw it }

  override val appPrefs: Flow<AppPreferences> =
    data.map { preferences ->
      AppPreferences(
        theme = preferences.getTheme(),
        dynamicThemeEnabled = preferences.getDynamicThemeEnabled(),
        background = preferences.getBackground(),
        ownColors = preferences.getOwnColors(),
        customColor = preferences.getCustomColor(),
        startingScreen = preferences.getStartingScreen(),
        menuTools = preferences.getTools().first,
        menuIcons = preferences[DatastorePrefKeys.KEY_MENU_ICONS] ?: Defaults.DEFAULT_MENU_ICONS,
        titleDivider = preferences[DatastorePrefKeys.KEY_TITLE_DIVIDER] ?: Defaults.DEFAULT_TITLE_DIVIDER,
        pageTitles = preferences[DatastorePrefKeys.KEY_PAGE_TITLES] == true,
        squareKeys = preferences[DatastorePrefKeys.KEY_SQUARE_KEYS] != false,
        vibrationsEnabled = preferences.getVibrationsEnabled(),
        keepScreenOn = preferences.getKeepScreenOn(),
        settingsExitDelay = preferences.getSettingsExitDelay(),
        doubleBackToExit = preferences[DatastorePrefKeys.KEY_DOUBLE_BACK_TO_EXIT] ?: Defaults.DEFAULT_DOUBLE_BACK_TO_EXIT,
        portraitOnly = preferences[DatastorePrefKeys.KEY_PORTRAIT_ONLY] ?: Defaults.DEFAULT_PORTRAIT_ONLY,
        reduceMotion = preferences.getReduceMotion(),
      )
    }

  override val shortcutGraphitePrefs: Flow<Boolean> = data.map { it[DatastorePrefKeys.KEY_SHORTCUT_GRAPHITE] ?: Defaults.DEFAULT_SHORTCUT_GRAPHITE }
  override suspend fun updateShortcutGraphite(graphite: Boolean) {
    dataStore.edit { it[DatastorePrefKeys.KEY_SHORTCUT_GRAPHITE] = graphite }
  }

  override val launcherShortcutsPrefs: Flow<ShortcutSelection> = data.map { preferences ->
    ShortcutSelection(
      preferences[DatastorePrefKeys.KEY_SHORTCUT_ORDER]?.split(',') ?: defaultLauncherShortcuts.order,
      preferences[DatastorePrefKeys.KEY_ENABLED_SHORTCUTS]?.split(',')?.toSet() ?: defaultLauncherShortcuts.enabled,
    ).normalized(launcherShortcutActions.map { it.id }, 4)
  }

  override suspend fun updateLauncherShortcuts(selection: ShortcutSelection) {
    val normalized = selection.normalized(launcherShortcutActions.map { it.id }, 4)
    dataStore.edit { preferences ->
      preferences[DatastorePrefKeys.KEY_SHORTCUT_ORDER] = normalized.order.joinToString(",")
      preferences[DatastorePrefKeys.KEY_ENABLED_SHORTCUTS] = normalized.order.filter { it in normalized.enabled }.joinToString(",")
    }
  }

  override val generalPrefs: Flow<GeneralPreferences> =
    data.map { preferences ->
      GeneralPreferences(
        vibrationsEnabled = preferences.getVibrationsEnabled(),
        keepScreenOn = preferences.getKeepScreenOn(),
        settingsExitDelay = preferences.getSettingsExitDelay(),
        doubleBackToExit = preferences[DatastorePrefKeys.KEY_DOUBLE_BACK_TO_EXIT] ?: Defaults.DEFAULT_DOUBLE_BACK_TO_EXIT,
        publicIpConsent =
          preferences[DatastorePrefKeys.KEY_PUBLIC_IP_CONSENT] ?: Defaults.DEFAULT_PUBLIC_IP_CONSENT,
        cloudBackup = preferences[DatastorePrefKeys.KEY_CLOUD_BACKUP] ?: Defaults.DEFAULT_CLOUD_BACKUP,
      )
    }

  override val calculatorPrefs: Flow<CalculatorPreferences> =
    data.map { preferences ->
      CalculatorPreferences(
        radianMode = preferences.getRadianMode(),
        formatterSymbols = preferences.getFormatterSymbols(),
        keypadLayout = preferences.getKeypadLayout(),
        partialHistoryView = preferences.getPartialHistoryView(),
        steppedPartialHistoryView = preferences.getSteppedPartialHistoryView(),
        initialPartialHistoryView = preferences.getInitialPartialHistoryView(),
        openHistoryViewButton = preferences.getOpenHistoryViewButton(),
        digitsPrecision = preferences.getDigitsPrecision(),
        clearKeyLabel = preferences.getClearKeyLabel(),
        additionalButtons = preferences.getAdditionalButtons(),
        inverseMode = preferences.getInverseMode(),
        fractionalOutput = preferences.getFractionalOutput(),
      )
    }

  override val converterPrefs: Flow<ConverterPreferences> =
    data.map { preferences ->
      ConverterPreferences(
        formatterSymbols = preferences.getFormatterSymbols(),
        keypadLayout = preferences.getKeypadLayout(),
        clearKeyLabel = preferences.getClearKeyLabel(),
        digitsPrecision = preferences.getDigitsPrecision(),
        unitConverterFormatTime = preferences.getUnitConverterFormatTime(),
        unitConverterSorting = preferences.getUnitConverterSorting(),
        shownUnitGroups = preferences.getShownUnitGroups(),
        unitConverterFavoritesOnly = preferences.getUnitConverterFavoritesOnly(),
        latestLeftSide = preferences.getLatestLeftSide(),
        latestRightSide = preferences.getLatestRightSide(),
      )
    }

  override val displayPrefs: Flow<DisplayPreferences> =
    data.map { preferences ->
      DisplayPreferences(
        keypadLayout = preferences.getKeypadLayout(),
        clearKeyLabel = preferences.getClearKeyLabel(),
      )
    }

  override val formattingPrefs: Flow<FormattingPreferences> =
    data.map { preferences ->
      FormattingPreferences(
        digitsPrecision = preferences.getDigitsPrecision(),
        formatterSymbols = preferences.getFormatterSymbols(),
      )
    }

  override val unitGroupsPrefs: Flow<UnitGroupsPreferences> =
    data.map { preferences ->
      UnitGroupsPreferences(
        unitGroupOrder = preferences.getUnitGroupOrder(),
        shownUnitGroups = preferences.getShownUnitGroups(),
      )
    }

  override val addSubtractPrefs: Flow<AddSubtractPreferences> =
    data.map { preferences ->
      AddSubtractPreferences(formatterSymbols = preferences.getFormatterSymbols())
    }

  override val bodyMassPrefs: Flow<BodyMassPreferences> =
    data.map { preferences ->
      BodyMassPreferences(formatterSymbols = preferences.getFormatterSymbols())
    }

  override val startingScreenPrefs: Flow<StartingScreenPreferences> =
    data.map { preferences ->
      val (_, hidden) = preferences.getTools()
      StartingScreenPreferences(
        startingScreen = preferences.getStartingScreen(),
        tools = preferences.getToolOrder(),
        hiddenTools = hidden,
      )
    }

  override val settingsLookPrefs: Flow<SettingsLookPreferences> =
    data.map { preferences ->
      SettingsLookPreferences(
        theme = preferences.getTheme(),
        background = preferences.getBackground(),
        ownColors = preferences.getOwnColors(),
        ownSchemes = preferences.getOwnSchemes(),
        ownColorsConfirmed = preferences[DatastorePrefKeys.KEY_OWN_COLORS_CONFIRMED] == true,
        recentColors = recentColors(preferences[DatastorePrefKeys.KEY_RECENT_COLORS]),
        colorPalette = preferences[DatastorePrefKeys.KEY_COLOR_PALETTE] ?: Defaults.DEFAULT_COLOR_PALETTE,
        dynamicThemeEnabled = preferences.getDynamicThemeEnabled(),
        customColor = preferences.getCustomColor(),
        settingsList = preferences[DatastorePrefKeys.KEY_SETTINGS_LIST] ?: Defaults.DEFAULT_SETTINGS_LIST,
        settingsIcons = preferences[DatastorePrefKeys.KEY_SETTINGS_ICONS] ?: Defaults.DEFAULT_SETTINGS_ICONS,
        menuIcons = preferences[DatastorePrefKeys.KEY_MENU_ICONS] ?: Defaults.DEFAULT_MENU_ICONS,
        titleDivider = preferences[DatastorePrefKeys.KEY_TITLE_DIVIDER] ?: Defaults.DEFAULT_TITLE_DIVIDER,
        pageTitles = preferences[DatastorePrefKeys.KEY_PAGE_TITLES] == true,
        choiceSheet = preferences[DatastorePrefKeys.KEY_CHOICE_SHEET] ?: Defaults.DEFAULT_CHOICE_SHEET,
        portraitOnly = preferences[DatastorePrefKeys.KEY_PORTRAIT_ONLY] ?: Defaults.DEFAULT_PORTRAIT_ONLY,
        reduceMotion = preferences.getReduceMotion(),
      )
    }

  override suspend fun updateDigitsPrecision(precision: Int) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_DIGITS_PRECISION] = precision }
  }

  override suspend fun updateFormatterSymbols(
    groupingSeparator: String,
    decimalSeparator: String,
    indianGrouping: Boolean,
  ) {
    if (groupingSeparator == decimalSeparator) return

    dataStore.edit { preferences ->
      preferences[DatastorePrefKeys.KEY_GROUPING_SEPARATOR] = groupingSeparator
      preferences[DatastorePrefKeys.KEY_DECIMAL_SEPARATOR] = decimalSeparator
      preferences[DatastorePrefKeys.KEY_INDIAN_GROUPING] = indianGrouping
    }
  }

  override val regionPrefs: Flow<RegionPreferences> =
    data.map { preferences ->
      RegionPreferences(
        regionCurrency = preferences[DatastorePrefKeys.KEY_REGION_CURRENCY].orEmpty(),
        regionTaxRate = preferences[DatastorePrefKeys.KEY_REGION_TAX_RATE].orEmpty(),
        percentTaxRate = preferences[DatastorePrefKeys.KEY_PERCENT_TAX_RATE].orEmpty(),
      )
    }

  override suspend fun updateRegionCurrency(currency: String) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_REGION_CURRENCY] = currency }
  }

  override suspend fun updateRegionTaxRate(rate: String) {
    dataStore.edit { preferences ->
      preferences[DatastorePrefKeys.KEY_REGION_TAX_RATE] = rate
      preferences.remove(DatastorePrefKeys.KEY_PERCENT_TAX_RATE)
    }
  }

  override suspend fun updatePercentTaxRate(rate: String) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_PERCENT_TAX_RATE] = rate }
  }

  override suspend fun updateLatestPairOfUnits(unitFrom: String, unitTo: String) {
    dataStore.edit { preferences ->
      preferences[DatastorePrefKeys.KEY_LATEST_LEFT_SIDE] = unitFrom
      preferences[DatastorePrefKeys.KEY_LATEST_RIGHT_SIDE] = unitTo
    }
  }

  override suspend fun updateTheme(theme: ThemeMode) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_THEME] = theme.code }
  }

  override suspend fun updatePageTitles(enabled: Boolean) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_PAGE_TITLES] = enabled }
  }

  override suspend fun updateAccent(seed: Long?) {
    dataStore.edit { preferences ->
      preferences[DatastorePrefKeys.KEY_DYNAMIC_THEME_ENABLED] = seed == null
      if (seed != null) {
        preferences[DatastorePrefKeys.KEY_CUSTOM_COLOR] = seed
      }
    }
  }

  override suspend fun updateAppBackground(background: AppBackground) {
    dataStore.edit { preferences ->
      preferences[DatastorePrefKeys.KEY_BACKGROUND] = background.code
    }
  }

  override suspend fun useOwnColors(initial: OwnColors) {
    dataStore.edit { preferences ->
      preferences[DatastorePrefKeys.KEY_BACKGROUND] = AppBackground.OWN.code
      preferences[DatastorePrefKeys.KEY_OWN_COLORS_CONFIRMED] = true
      if (DatastorePrefKeys.KEY_OWN_BACKGROUND !in preferences) preferences.setOwnColors(initial)
    }
  }

  override suspend fun updateOwnColors(colors: OwnColors) {
    dataStore.edit { it.setOwnColors(colors) }
  }

  private fun MutablePreferences.setOwnColors(colors: OwnColors) {
    this[DatastorePrefKeys.KEY_OWN_BACKGROUND] = colors.background
    this[DatastorePrefKeys.KEY_OWN_TEXT_SOURCE] = colors.textSource.code
    this[DatastorePrefKeys.KEY_OWN_TEXT] = colors.text
    this[DatastorePrefKeys.KEY_OWN_PRIMARY_SOURCE] = colors.primarySource.code
    this[DatastorePrefKeys.KEY_OWN_PRIMARY] = colors.primary
    this[DatastorePrefKeys.KEY_OWN_SUBTITLE_SOURCE] = colors.subtitleSource.code
    this[DatastorePrefKeys.KEY_OWN_SUBTITLE] = colors.subtitle
    this[DatastorePrefKeys.KEY_OWN_TITLES] = colors.titles
    this[DatastorePrefKeys.KEY_OWN_PAGE_TITLES] = colors.pageTitles
  }

  override suspend fun updateOwnSchemes(schemes: List<OwnScheme>) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_OWN_SCHEMES] = schemes.map { it.encode() }.toSet() }
  }

  override suspend fun addRecentColor(color: Int) {
    dataStore.edit { preferences ->
      val recent = listOf(color) + (recentColors(preferences[DatastorePrefKeys.KEY_RECENT_COLORS]) - color)
      preferences[DatastorePrefKeys.KEY_RECENT_COLORS] = recent.take(RECENT_COLORS).joinToString(",") { "%06X".format(it and 0xFFFFFF) }
    }
  }

  override suspend fun updateColorPalette(palette: Boolean) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_COLOR_PALETTE] = palette }
  }

  override suspend fun updateSettingsList(list: Boolean) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_SETTINGS_LIST] = list }
  }

  override suspend fun updateSettingsIcons(icons: Boolean) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_SETTINGS_ICONS] = icons }
  }

  override suspend fun updateMenuIcons(icons: Boolean) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_MENU_ICONS] = icons }
  }

  override suspend fun updateTitleDivider(enabled: Boolean) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_TITLE_DIVIDER] = enabled }
  }

  override suspend fun updateChoiceSheet(sheet: Boolean) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_CHOICE_SHEET] = sheet }
  }

  override suspend fun updatePortraitOnly(portraitOnly: Boolean) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_PORTRAIT_ONLY] = portraitOnly }
  }

  override suspend fun updateReduceMotion(reduceMotion: ReduceMotion) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_REDUCE_MOTION] = reduceMotion.code }
  }

  override suspend fun updateStartingScreen(graphId: String) {
    dataStore.edit { preferences ->
      // First, while the old starting screen still counts, so the stored hidden list loses it too.
      preferences.moveTool(graphId, hide = false)
      preferences[DatastorePrefKeys.KEY_STARTING_SCREEN] = graphId
    }
  }

  override suspend fun updateMenuTools(routeIds: List<String>) {
    dataStore.edit { preferences ->
      preferences[DatastorePrefKeys.KEY_MENU_TOOLS] = routeIds.joinToString(",")
    }
  }

  override suspend fun hideTool(routeId: String) {
    dataStore.edit { preferences ->
      if (preferences.getStartingScreen().routeId != routeId) preferences.moveTool(routeId, hide = true)
    }
  }

  override suspend fun showTool(routeId: String) {
    dataStore.edit { preferences -> preferences.moveTool(routeId, hide = false) }
  }

  private fun MutablePreferences.moveTool(routeId: String, hide: Boolean) {
    val (_, hidden) = getTools()
    val tool = getToolOrder().firstOrNull { it.topLevelRoute.routeId == routeId } ?: return
    if ((tool in hidden) == hide) return
    val newHidden = if (hide) hidden + tool else hidden - tool
    this[DatastorePrefKeys.KEY_HIDDEN_TOOLS] = newHidden.joinToString(",") { it.topLevelRoute.routeId }
  }

  override suspend fun updateShownUnitGroups(shownUnitGroups: List<UnitGroup>) {
    dataStore.edit { preferences ->
      preferences[DatastorePrefKeys.KEY_SHOWN_UNIT_GROUPS] = shownUnitGroups.packToString()
    }
  }

  override suspend fun setUnitGroupShown(unitGroup: UnitGroup, shown: Boolean) {
    dataStore.edit { preferences ->
      val order = preferences.getUnitGroupOrder()
      val visible = preferences.getShownUnitGroups().toSet().let { if (shown) it + unitGroup else it - unitGroup }
      preferences[DatastorePrefKeys.KEY_UNIT_GROUP_ORDER] = order.packToString()
      preferences[DatastorePrefKeys.KEY_SHOWN_UNIT_GROUPS] = order.filter { it in visible }.packToString()
    }
  }

  override suspend fun updateUnitGroupOrder(unitGroups: List<UnitGroup>) {
    dataStore.edit { preferences ->
      val visible = preferences.getShownUnitGroups().toSet()
      preferences[DatastorePrefKeys.KEY_UNIT_GROUP_ORDER] = unitGroups.packToString()
      preferences[DatastorePrefKeys.KEY_SHOWN_UNIT_GROUPS] = unitGroups.filter { it in visible }.packToString()
    }
  }

  override suspend fun updateVibrations(enabled: Boolean) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_VIBRATIONS_ENABLED] = enabled }
  }

  override suspend fun updateKeepScreenOn(enabled: Boolean) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_KEEP_SCREEN_ON] = enabled }
  }

  override suspend fun updateSettingsExitDelay(delay: SettingsExitDelay) {
    dataStore.edit { it[DatastorePrefKeys.KEY_SETTINGS_EXIT_DELAY] = delay.code }
  }

  override suspend fun updateDoubleBackToExit(enabled: Boolean) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_DOUBLE_BACK_TO_EXIT] = enabled }
  }

  override suspend fun updatePublicIpConsent(given: Boolean) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_PUBLIC_IP_CONSENT] = given }
  }

  override suspend fun updateCloudBackup(enabled: Boolean) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_CLOUD_BACKUP] = enabled }
  }

  override suspend fun updateKeypadLayout(layout: KeypadLayout) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_KEYPAD_LAYOUT] = layout.pack() }
  }

  override suspend fun updateSquareKeys(enabled: Boolean) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_SQUARE_KEYS] = enabled }
  }

  override suspend fun updateClearKeyLabel(label: ClearKeyLabel) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_CLEAR_KEY_LABEL] = label.code }
  }

  override suspend fun updateRadianMode(radianMode: Boolean) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_RADIAN_MODE] = radianMode }
  }

  override suspend fun updateUnitConverterFavoritesOnly(enabled: Boolean) {
    dataStore.edit { preferences ->
      preferences[DatastorePrefKeys.KEY_UNIT_CONVERTER_FAVORITES_ONLY] = enabled
    }
  }

  override suspend fun updateUnitConverterFormatTime(enabled: Boolean) {
    dataStore.edit { preferences ->
      preferences[DatastorePrefKeys.KEY_UNIT_CONVERTER_FORMAT_TIME] = enabled
    }
  }

  override suspend fun updateUnitConverterSorting(sorting: UnitsListSorting) {
    dataStore.edit { preferences ->
      preferences[DatastorePrefKeys.KEY_UNIT_CONVERTER_SORTING] = sorting.code
    }
  }

  override suspend fun updatePartialHistoryView(enabled: Boolean) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_PARTIAL_HISTORY_VIEW] = enabled }
  }

  override suspend fun updateSteppedPartialHistoryView(enabled: Boolean) {
    dataStore.edit { preferences ->
      preferences[DatastorePrefKeys.KEY_STEPPED_PARTIAL_HISTORY_VIEW] = enabled
    }
  }

  override suspend fun updateInitialPartialHistoryView(enabled: Boolean) {
    dataStore.edit { preferences ->
      preferences[DatastorePrefKeys.KEY_INITIAL_PARTIAL_HISTORY_VIEW] = enabled
    }
  }

  override suspend fun updateOpenHistoryViewButton(enabled: Boolean) {
    dataStore.edit { preferences ->
      preferences[DatastorePrefKeys.KEY_OPEN_HISTORY_VIEW_BUTTON] = enabled
    }
  }

  override suspend fun updateFractionalOutput(enabled: Boolean) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_FRACTIONAL_OUTPUT] = enabled }
  }

  override suspend fun updateAdditionalButtons(enabled: Boolean) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_ADDITIONAL_BUTTONS] = enabled }
  }

  override suspend fun updateInverseMode(enabled: Boolean) {
    dataStore.edit { preferences -> preferences[DatastorePrefKeys.KEY_INVERSE_MODE] = enabled }
  }

  private fun Preferences.getDynamicThemeEnabled() =
    this[DatastorePrefKeys.KEY_DYNAMIC_THEME_ENABLED] ?: Defaults.DEFAULT_DYNAMIC_THEME_ENABLED

  private fun Preferences.getTheme() =
    ThemeMode.entries.firstOrNull { it.code == this[DatastorePrefKeys.KEY_THEME] }
      ?: Defaults.theme

  private fun Preferences.getBackground() =
    AppBackground.entries.firstOrNull { it.code == this[DatastorePrefKeys.KEY_BACKGROUND] }
      ?: Defaults.background

  private fun Preferences.getOwnColors(): OwnColors {
    fun source(key: Preferences.Key<String>, default: ColorSource) =
      ColorSource.entries.firstOrNull { it.code == this[key] } ?: default
    val start = Defaults.ownColors
    return OwnColors(
      background = this[DatastorePrefKeys.KEY_OWN_BACKGROUND] ?: start.background,
      textSource = source(DatastorePrefKeys.KEY_OWN_TEXT_SOURCE, start.textSource),
      text = this[DatastorePrefKeys.KEY_OWN_TEXT] ?: start.text,
      primarySource = source(DatastorePrefKeys.KEY_OWN_PRIMARY_SOURCE, start.primarySource),
      primary = this[DatastorePrefKeys.KEY_OWN_PRIMARY] ?: start.primary,
      subtitleSource = source(DatastorePrefKeys.KEY_OWN_SUBTITLE_SOURCE, start.subtitleSource),
      subtitle = this[DatastorePrefKeys.KEY_OWN_SUBTITLE] ?: start.subtitle,
      titles = this[DatastorePrefKeys.KEY_OWN_TITLES] ?: start.titles,
      pageTitles = this[DatastorePrefKeys.KEY_OWN_PAGE_TITLES] ?: start.pageTitles,
    )
  }

  private fun Preferences.getOwnSchemes(): List<OwnScheme> {
    val collator = Collator.getInstance()
    return this[DatastorePrefKeys.KEY_OWN_SCHEMES].orEmpty().mapNotNull(OwnScheme::decode)
      .sortedWith { a, b -> collator.compare(a.name, b.name) }
      .distinctBy { it.name.lowercase() }
  }

  private fun Preferences.getSettingsExitDelay() =
    SettingsExitDelay.entries.firstOrNull { it.code == this[DatastorePrefKeys.KEY_SETTINGS_EXIT_DELAY] }
      ?: Defaults.settingsExitDelay

  private fun Preferences.getReduceMotion() =
    ReduceMotion.entries.firstOrNull { it.code == this[DatastorePrefKeys.KEY_REDUCE_MOTION] }
      ?: Defaults.reduceMotion

  private fun Preferences.getCustomColor() =
    this[DatastorePrefKeys.KEY_CUSTOM_COLOR] ?: Defaults.DEFAULT_CUSTOM_COLOR

  private fun Preferences.getStartingScreen() =
    graphRoutes.firstOrNull { it.routeId == this[DatastorePrefKeys.KEY_STARTING_SCREEN] }
      ?: Defaults.startingScreen

  private fun Preferences.storedTools(key: Preferences.Key<String>) =
    this[key].orEmpty().split(",").mapNotNull { id ->
      mainDrawerItems.firstOrNull { it.topLevelRoute.routeId == id }
    }

  private fun Preferences.getToolOrder(): List<DrawerItem> =
    (storedTools(DatastorePrefKeys.KEY_MENU_TOOLS) + mainDrawerItems).distinct()

  private fun Preferences.getTools(): Pair<List<DrawerItem>, List<DrawerItem>> {
    val startingScreen = getStartingScreen()
    val hidden =
      storedTools(DatastorePrefKeys.KEY_HIDDEN_TOOLS).distinct().filter {
        it.topLevelRoute.routeId != startingScreen.routeId
      }
    val shown = getToolOrder() - hidden.toSet()
    return shown to hidden
  }

  private fun Preferences.getVibrationsEnabled() =
    this[DatastorePrefKeys.KEY_VIBRATIONS_ENABLED] ?: Defaults.DEFAULT_VIBRATIONS_ENABLED

  private fun Preferences.getKeepScreenOn() =
    this[DatastorePrefKeys.KEY_KEEP_SCREEN_ON] ?: Defaults.DEFAULT_KEEP_SCREEN_ON

  private fun Preferences.getRadianMode() =
    this[DatastorePrefKeys.KEY_RADIAN_MODE] ?: Defaults.DEFAULT_RADIAN_MODE

  private fun Preferences.getFormatterSymbols(): FormatterSymbols {
    val groupingSeparator = this[DatastorePrefKeys.KEY_GROUPING_SEPARATOR]
    val decimalSeparator = this[DatastorePrefKeys.KEY_DECIMAL_SEPARATOR]
    val decimal = decimalSeparator?.takeIf { it == Token.COMMA || it == Token.PERIOD }
      ?: when (groupingSeparator) {
        Token.COMMA -> Token.PERIOD
        Token.PERIOD -> Token.COMMA
        else -> localeDecimalSeparator()
      }
    val separator = groupingSeparator?.takeIf { it != decimal && (it == Token.COMMA || it == Token.PERIOD) }
      ?: Defaults.formatterSymbols.groupingSeparator
    val indianGrouping = this[DatastorePrefKeys.KEY_INDIAN_GROUPING] ?: Defaults.formatterSymbols.indianGrouping
    return FormatterSymbols(separator, decimal, indianGrouping)
  }

  private fun localeDecimalSeparator(): String =
    if (DecimalFormatSymbols.getInstance(Locale.getDefault()).decimalSeparator == ',') Token.COMMA
    else Token.PERIOD

  private fun Preferences.getKeypadLayout() =
    KeypadLayout.parse(this[DatastorePrefKeys.KEY_KEYPAD_LAYOUT])

  private fun Preferences.getClearKeyLabel() =
    ClearKeyLabel.parse(this[DatastorePrefKeys.KEY_CLEAR_KEY_LABEL])

  private fun Preferences.getPartialHistoryView() =
    this[DatastorePrefKeys.KEY_PARTIAL_HISTORY_VIEW] ?: Defaults.DEFAULT_PARTIAL_HISTORY_VIEW

  private fun Preferences.getSteppedPartialHistoryView() =
    this[DatastorePrefKeys.KEY_STEPPED_PARTIAL_HISTORY_VIEW] ?: Defaults.DEFAULT_STEPPED_PARTIAL_HISTORY_VIEW

  private fun Preferences.getInitialPartialHistoryView() =
    this[DatastorePrefKeys.KEY_INITIAL_PARTIAL_HISTORY_VIEW] ?: Defaults.DEFAULT_INITIAL_PARTIAL_HISTORY_VIEW

  private fun Preferences.getOpenHistoryViewButton() =
    this[DatastorePrefKeys.KEY_OPEN_HISTORY_VIEW_BUTTON] ?: Defaults.DEFAULT_OPEN_HISTORY_VIEW_BUTTON

  private fun Preferences.getDigitsPrecision() =
    (this[DatastorePrefKeys.KEY_DIGITS_PRECISION] ?: Defaults.DEFAULT_DIGITS_PRECISION).coerceIn(0, MAX_PRECISION)

  private fun Preferences.getUnitConverterFormatTime() =
    this[DatastorePrefKeys.KEY_UNIT_CONVERTER_FORMAT_TIME] ?: Defaults.DEFAULT_UNIT_CONVERTER_FORMAT_TIME

  private fun Preferences.getUnitConverterSorting() =
    UnitsListSorting.entries.firstOrNull { it.code == this[DatastorePrefKeys.KEY_UNIT_CONVERTER_SORTING] }
      ?: Defaults.unitConverterSorting

  private fun Preferences.getShownUnitGroups(): List<UnitGroup> {
    val packed = this[DatastorePrefKeys.KEY_SHOWN_UNIT_GROUPS] ?: return Defaults.shownUnitGroups
    if (packed.isEmpty()) return emptyList()
    return packed.split(",").map { code ->
      UnitGroup.entries.firstOrNull { it.code == code } ?: return Defaults.shownUnitGroups
    }.distinct()
  }

  /**
   * The shown groups take the places of shown ones in the stored order, so hidden ones keep
   * their places.
   */
  private fun Preferences.getUnitGroupOrder(): List<UnitGroup> {
    val shown = getShownUnitGroups().distinct()
    val stored =
      this[DatastorePrefKeys.KEY_UNIT_GROUP_ORDER].orEmpty().split(",").mapNotNull { code ->
        UnitGroup.entries.firstOrNull { it.code == code }
      }
    val visible = shown.toSet()
    val next = shown.iterator()
    return (stored + shown + UnitGroup.entries).distinct().map { if (it in visible) next.next() else it }
  }

  private fun Preferences.getUnitConverterFavoritesOnly() =
    this[DatastorePrefKeys.KEY_UNIT_CONVERTER_FAVORITES_ONLY] ?: Defaults.DEFAULT_UNIT_CONVERTER_FAVORITES_ONLY

  private fun Preferences.getLatestLeftSide() =
    this[DatastorePrefKeys.KEY_LATEST_LEFT_SIDE] ?: Defaults.latestLeftSide

  private fun Preferences.getLatestRightSide() =
    this[DatastorePrefKeys.KEY_LATEST_RIGHT_SIDE] ?: Defaults.latestRightSide

  private fun Preferences.getAdditionalButtons() =
    this[DatastorePrefKeys.KEY_ADDITIONAL_BUTTONS] ?: Defaults.DEFAULT_ADDITIONAL_BUTTONS

  private fun Preferences.getFractionalOutput() =
    this[DatastorePrefKeys.KEY_FRACTIONAL_OUTPUT] ?: Defaults.DEFAULT_FRACTIONAL_OUTPUT

  private fun Preferences.getInverseMode() =
    this[DatastorePrefKeys.KEY_INVERSE_MODE] ?: Defaults.DEFAULT_INVERSE_MODE
}
