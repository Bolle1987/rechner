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

package digital.boll.rechner.feature.settings.display

import digital.boll.rechner.core.designsystem.icons.symbols.ColorLens
import digital.boll.rechner.core.designsystem.icons.symbols.Contrast
import digital.boll.rechner.core.designsystem.icons.symbols.EmojiSymbols
import digital.boll.rechner.core.designsystem.icons.symbols.HorizontalRule
import digital.boll.rechner.core.designsystem.icons.symbols.Menu
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import digital.boll.rechner.core.designsystem.icons.symbols.BrightnessAuto
import digital.boll.rechner.core.designsystem.icons.symbols.FormatColorFill
import digital.boll.rechner.core.designsystem.icons.symbols.FormatColorText
import digital.boll.rechner.core.designsystem.icons.symbols.LightMode
import digital.boll.rechner.core.designsystem.icons.symbols.DarkMode
import digital.boll.rechner.core.designsystem.icons.symbols.Save
import digital.boll.rechner.core.designsystem.icons.symbols.Subtitles
import digital.boll.rechner.core.theme.ColorSource
import digital.boll.rechner.core.theme.OwnColors
import digital.boll.rechner.core.theme.OwnScheme
import digital.boll.rechner.core.theme.READABLE_CONTRAST
import digital.boll.rechner.core.theme.contrast
import digital.boll.rechner.core.theme.dark
import digital.boll.rechner.core.theme.shownPrimary
import digital.boll.rechner.core.theme.shownSubtitle
import digital.boll.rechner.core.theme.shownText
import digital.boll.rechner.core.ui.ConfirmDialog
import digital.boll.rechner.core.ui.SecondaryText
import digital.boll.rechner.feature.settings.components.CardsIcon
import digital.boll.rechner.feature.settings.components.DialogIcon
import digital.boll.rechner.feature.settings.components.ListIcon
import digital.boll.rechner.feature.settings.components.SheetIcon
import digital.boll.rechner.feature.settings.components.Summary
import rechner.core.common.generated.resources.accent_system
import rechner.core.common.generated.resources.background_own
import rechner.core.common.generated.resources.calculator_title
import rechner.core.common.generated.resources.common_not_now
import rechner.core.common.generated.resources.common_turn_on
import rechner.core.common.generated.resources.own_colors
import rechner.core.common.generated.resources.own_low_contrast
import rechner.core.common.generated.resources.own_primary
import rechner.core.common.generated.resources.own_scheme
import rechner.core.common.generated.resources.own_scheme_custom
import rechner.core.common.generated.resources.own_scheme_save
import rechner.core.common.generated.resources.own_theme_follows
import rechner.core.common.generated.resources.own_warning
import rechner.core.common.generated.resources.settings_background_standard
import rechner.core.common.generated.resources.settings_background_dark_mode
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.common.collectAsStateWithLifecycleKMP
import digital.boll.rechner.core.datastore.ReduceMotion
import digital.boll.rechner.core.datastore.SettingsLookPreferences
import digital.boll.rechner.core.designsystem.icons.symbols.Animation
import digital.boll.rechner.core.designsystem.icons.symbols.BacklightHigh
import digital.boll.rechner.core.designsystem.icons.symbols.BrightnessMedium
import digital.boll.rechner.core.designsystem.icons.symbols.Palette
import digital.boll.rechner.core.designsystem.icons.symbols.ScreenLockPortrait
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.designsystem.icons.symbols.ViewList
import digital.boll.rechner.core.designsystem.icons.symbols.WebAsset
import androidx.compose.material3.Text
import digital.boll.rechner.core.ui.ChoiceFrame
import digital.boll.rechner.core.ui.ChoiceOption
import digital.boll.rechner.core.ui.LocalChoiceSheet
import rechner.core.common.generated.resources.accent_page_titles_summary
import rechner.core.common.generated.resources.common_close
import digital.boll.rechner.core.ui.EmptyScreen
import digital.boll.rechner.core.ui.NavigateUpButton
import digital.boll.rechner.feature.settings.components.AccentColor
import digital.boll.rechner.feature.settings.components.SearchPage
import digital.boll.rechner.feature.settings.components.Segment
import digital.boll.rechner.feature.settings.components.SettingsChoice
import digital.boll.rechner.feature.settings.components.SettingsGroup
import digital.boll.rechner.feature.settings.components.SettingsItem
import digital.boll.rechner.feature.settings.components.SettingsPage
import digital.boll.rechner.feature.settings.components.SettingsSegments
import digital.boll.rechner.feature.settings.components.SettingsToggle
import digital.boll.rechner.core.theme.ThemeController
import digital.boll.rechner.core.theme.AppBackground
import digital.boll.rechner.core.theme.ThemeMode
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.settings_accent
import rechner.core.common.generated.resources.settings_app_background
import rechner.core.common.generated.resources.settings_as_cards
import rechner.core.common.generated.resources.settings_as_list
import rechner.core.common.generated.resources.settings_background_black
import rechner.core.common.generated.resources.settings_background_neutral
import rechner.core.common.generated.resources.settings_background_tinted
import rechner.core.common.generated.resources.settings_choice_dialog
import rechner.core.common.generated.resources.settings_choice_sheet
import rechner.core.common.generated.resources.settings_choices_as
import rechner.core.common.generated.resources.settings_dark_mode
import rechner.core.common.generated.resources.settings_icons
import rechner.core.common.generated.resources.menu_icons
import rechner.core.common.generated.resources.title_divider
import rechner.core.common.generated.resources.settings_icons_text
import rechner.core.common.generated.resources.menu_icons_summary
import rechner.core.common.generated.resources.settings_keep_screen_on
import rechner.core.common.generated.resources.settings_keep_screen_on_support
import rechner.core.common.generated.resources.settings_reduce_motion
import rechner.core.common.generated.resources.settings_reduce_motion_off
import rechner.core.common.generated.resources.settings_reduce_motion_on
import rechner.core.common.generated.resources.settings_light_mode
import rechner.core.common.generated.resources.settings_portrait_only
import rechner.core.common.generated.resources.settings_page_design
import rechner.core.common.generated.resources.settings_show_as
import rechner.core.common.generated.resources.settings_theme
import rechner.core.common.generated.resources.settings_theme_system

@Composable
internal fun DisplayRoute(navigateUp: () -> Unit = {}, themeController: ThemeController) {
  val viewModel: DisplayViewModel = koinViewModel()
  val prefs = viewModel.prefs.collectAsStateWithLifecycleKMP().value
  val keepScreenOn = viewModel.keepScreenOn.collectAsStateWithLifecycleKMP().value
  val context = LocalContext.current.applicationContext
  when {
    prefs == null || keepScreenOn == null -> EmptyScreen()
    else ->
      DisplayScreen(
        navigateUp = navigateUp,
        prefs = prefs,
        keepScreenOn = keepScreenOn,
        setTheme = { mode ->
          themeController.setTheme(mode)
          viewModel.updateTheme(mode)
        },
        setAppBackground = { background ->
          themeController.setAppBackground(background)
          viewModel.updateAppBackground(context, background)
        },
        useOwnColors = { viewModel.useOwnColors(context, it) },
        setOwnColors = { viewModel.updateOwnColors(context, it) },
        setOwnSchemes = viewModel::updateOwnSchemes,
        addRecentColor = viewModel::addRecentColor,
        setColorPalette = viewModel::updateColorPalette,
        setPageTitles = viewModel::updatePageTitles,
        setAccent = { accent ->
          val seed = accent.seed
          themeController.enableDynamicTheme(seed == null)
          viewModel.updateAccent(seed)
          if (seed != null) {
            themeController.setCustomColor(seed)
          }
        },
        setSettingsList = viewModel::updateSettingsList,
        setSettingsIcons = viewModel::updateSettingsIcons,
        setMenuIcons = viewModel::updateMenuIcons,
        setTitleDivider = viewModel::updateTitleDivider,
        setChoiceSheet = viewModel::updateChoiceSheet,
        setKeepScreenOn = viewModel::updateKeepScreenOn,
        setPortraitOnly = viewModel::updatePortraitOnly,
        setReduceMotion = viewModel::updateReduceMotion,
      )
  }
}

@Composable
private fun DisplayScreen(
  navigateUp: () -> Unit,
  prefs: SettingsLookPreferences,
  keepScreenOn: Boolean,
  setTheme: (ThemeMode) -> Unit,
  setAppBackground: (AppBackground) -> Unit,
  useOwnColors: (OwnColors) -> Unit,
  setOwnColors: (OwnColors) -> Unit,
  setOwnSchemes: (List<OwnScheme>) -> Unit,
  addRecentColor: (Int) -> Unit,
  setColorPalette: (Boolean) -> Unit,
  setPageTitles: (Boolean) -> Unit,
  setAccent: (AccentColor) -> Unit,
  setSettingsList: (Boolean) -> Unit,
  setSettingsIcons: (Boolean) -> Unit,
  setMenuIcons: (Boolean) -> Unit,
  setTitleDivider: (Boolean) -> Unit,
  setChoiceSheet: (Boolean) -> Unit,
  setKeepScreenOn: (Boolean) -> Unit,
  setPortraitOnly: (Boolean) -> Unit,
  setReduceMotion: (ReduceMotion) -> Unit,
) {
  var accentOpen by rememberSaveable { mutableStateOf(false) }
  var schemesOpen by rememberSaveable { mutableStateOf(false) }
  var savingScheme by rememberSaveable { mutableStateOf(false) }
  var openPart by rememberSaveable { mutableStateOf<OwnColorPart?>(null) }
  val own = prefs.ownColors.takeIf { prefs.background == AppBackground.OWN }
  val accent = AccentColor.of(prefs.dynamicThemeEnabled, prefs.customColor)

  SettingsPage(
    title = stringResource(Res.string.settings_page_design),
    navigationIcon = { NavigateUpButton(navigateUp) },
    searchPage = SearchPage.DESIGN,
  ) {
    SettingsGroup {
      SettingsSegments(
        Symbols.BrightnessMedium,
        stringResource(Res.string.settings_theme),
        listOf(
          Segment(ThemeMode.SYSTEM, stringResource(Res.string.settings_theme_system), icon = Symbols.BrightnessAuto),
          Segment(ThemeMode.LIGHT, stringResource(Res.string.settings_light_mode), icon = Symbols.LightMode),
          Segment(ThemeMode.DARK, stringResource(Res.string.settings_dark_mode), icon = Symbols.DarkMode),
        ),
        when (own?.dark) {
          true -> ThemeMode.DARK
          false -> ThemeMode.LIGHT
          null -> prefs.theme
        },
        disabledHint = if (own != null) stringResource(Res.string.own_theme_follows) else null,
        onSelect = setTheme,
      )
      // BLACK shows as NEUTRAL in the first row and stays stored when that is tapped again.
      Column {
        val background = prefs.background
        val base = if (background == AppBackground.BLACK) AppBackground.NEUTRAL else background
        val start = OwnColors(
          MaterialTheme.colorScheme.background.toArgb(),
          primarySource = if (prefs.dynamicThemeEnabled) ColorSource.STANDARD else ColorSource.OWN,
          primary = MaterialTheme.colorScheme.primary.toArgb(),
        )
        var warning by rememberSaveable { mutableStateOf(false) }
        SettingsSegments(
          Symbols.Contrast,
          stringResource(Res.string.settings_app_background),
          listOf(
            Segment(AppBackground.NEUTRAL, stringResource(Res.string.settings_background_neutral)),
            Segment(AppBackground.TINTED, stringResource(Res.string.settings_background_tinted)),
            Segment(AppBackground.OWN, stringResource(Res.string.background_own)),
          ),
          base,
        ) {
          if (it == AppBackground.OWN && !prefs.ownColorsConfirmed) warning = true
          else if (it == AppBackground.OWN) useOwnColors(start)
          else if (it != base) setAppBackground(it)
        }
        if (warning) ConfirmDialog(
          stringResource(Res.string.own_colors),
          stringResource(Res.string.own_warning),
          stringResource(Res.string.common_turn_on),
          { useOwnColors(start) },
          dismissText = stringResource(Res.string.common_not_now),
        ) { warning = false }
        if (base == AppBackground.NEUTRAL) SettingsSegments(
          Symbols.DarkMode,
          stringResource(Res.string.settings_background_dark_mode),
          listOf(
            Segment(AppBackground.NEUTRAL, stringResource(Res.string.settings_background_standard)),
            Segment(AppBackground.BLACK, stringResource(Res.string.settings_background_black)),
          ),
          background,
          titleStyle = MaterialTheme.typography.bodyMedium,
          onSelect = setAppBackground,
        )
      }
      if (own != null) OwnColorRows(own, prefs.ownSchemes, { schemesOpen = true }, { savingScheme = true }, { openPart = it })
      else SettingsChoice(
        Symbols.ColorLens,
        stringResource(Res.string.settings_accent),
        accentSummary(stringResource(accent.label), prefs.pageTitles).orEmpty(),
      ) {
        accentOpen = true
      }
    }
    SettingsGroup {
      SettingsSegments(
        Symbols.ViewList,
        stringResource(Res.string.settings_show_as),
        listOf(
          Segment(false, stringResource(Res.string.settings_as_cards), icon = CardsIcon),
          Segment(true, stringResource(Res.string.settings_as_list), icon = ListIcon),
        ),
        prefs.settingsList,
        onSelect = setSettingsList,
      )
      SettingsSegments(
        Symbols.WebAsset,
        stringResource(Res.string.settings_choices_as),
        listOf(
          Segment(false, stringResource(Res.string.settings_choice_dialog), icon = DialogIcon),
          Segment(true, stringResource(Res.string.settings_choice_sheet), icon = SheetIcon),
        ),
        prefs.choiceSheet,
        onSelect = setChoiceSheet,
      )
      SettingsToggle(
        Symbols.EmojiSymbols,
        stringResource(Res.string.settings_icons),
        stringResource(Res.string.settings_icons_text),
        prefs.settingsIcons,
        onChange = setSettingsIcons,
      )
      SettingsToggle(
        Symbols.Menu,
        stringResource(Res.string.menu_icons),
        stringResource(Res.string.menu_icons_summary),
        prefs.menuIcons,
        onChange = setMenuIcons,
      )
      SettingsToggle(
        Symbols.HorizontalRule,
        stringResource(Res.string.title_divider),
        null,
        prefs.titleDivider,
        onChange = setTitleDivider,
      )
    }
    SettingsGroup {
      SettingsToggle(
        Symbols.ScreenLockPortrait,
        stringResource(Res.string.settings_portrait_only),
        null,
        prefs.portraitOnly,
        onChange = setPortraitOnly,
      )
      SettingsToggle(
        Symbols.BacklightHigh,
        stringResource(Res.string.settings_keep_screen_on),
        stringResource(Res.string.settings_keep_screen_on_support),
        keepScreenOn,
        onChange = setKeepScreenOn,
      )
      SettingsSegments(
        Symbols.Animation,
        stringResource(Res.string.settings_reduce_motion),
        listOf(
          Segment(ReduceMotion.SYSTEM, stringResource(Res.string.settings_theme_system)),
          Segment(ReduceMotion.ON, stringResource(Res.string.settings_reduce_motion_on)),
          Segment(ReduceMotion.OFF, stringResource(Res.string.settings_reduce_motion_off)),
        ),
        prefs.reduceMotion,
        onSelect = setReduceMotion,
      )
    }
  }

  if (accentOpen) {
    ChoiceFrame(
      title = stringResource(Res.string.settings_accent),
      onDismiss = { accentOpen = false },
      dismissText = stringResource(Res.string.common_close),
    ) {
      AccentColor.entries.forEach { option ->
        ChoiceOption(accent == option, { setAccent(option); accentOpen = false }, leading = { AccentSwatch(option) }) {
          Text(stringResource(option.label))
        }
      }
      Column(Modifier.padding(horizontal = if (LocalChoiceSheet.current) 16.dp else 0.dp)) {
        PageTitlesCheck(prefs.pageTitles, setPageTitles)
      }
    }
  }
  if (schemesOpen) OwnSchemeDialog(
    prefs.ownColors, prefs.ownSchemes, setOwnColors, setOwnSchemes, stringResource(Res.string.calculator_title),
  ) { schemesOpen = false }
  if (savingScheme) OwnSchemeNameDialog(null, prefs.ownSchemes, { savingScheme = false }) {
    setOwnSchemes(prefs.ownSchemes + OwnScheme(it, prefs.ownColors))
  }
  openPart?.let { part ->
    OwnColorDialog(
      part, prefs.ownColors, prefs.recentColors, prefs.colorPalette, setColorPalette, addRecentColor, setOwnColors,
    ) { openPart = null }
  }
}

private val OwnColorPart.icon: ImageVector
  get() = when (this) {
    OwnColorPart.TEXT -> Symbols.FormatColorText
    OwnColorPart.BACKGROUND -> Symbols.FormatColorFill
    OwnColorPart.PRIMARY -> Symbols.ColorLens
    OwnColorPart.SUBTITLE -> Symbols.Subtitles
  }

@Composable
private fun OwnColorRows(
  own: OwnColors,
  schemes: List<OwnScheme>,
  openSchemes: () -> Unit,
  saveScheme: () -> Unit,
  openPart: (OwnColorPart) -> Unit,
) {
  val context = LocalContext.current
  val standard = stringResource(Res.string.settings_background_standard)
  val system = stringResource(Res.string.accent_system)
  val scheme = (fixedSchemes() + schemes).firstOrNull { it.colors.looksLike(own) }
  SettingsChoice(
    Symbols.Palette,
    stringResource(Res.string.own_scheme),
    scheme?.name ?: stringResource(Res.string.own_scheme_custom),
    onClick = openSchemes,
  )
  OwnColorPart.entries.forEach { part ->
    val (color, value) = when (part) {
      OwnColorPart.TEXT -> own.shownText() to standard.takeIf { own.textSource == ColorSource.STANDARD }
      OwnColorPart.BACKGROUND -> Color(own.background) to null
      OwnColorPart.PRIMARY -> own.shownPrimary(context) to system.takeIf { own.primarySource == ColorSource.STANDARD }
      OwnColorPart.SUBTITLE -> own.shownSubtitle(context) to when (own.subtitleSource) {
        ColorSource.STANDARD -> standard
        ColorSource.PRIMARY -> stringResource(Res.string.own_primary)
        ColorSource.OWN -> null
      }
    }
    SettingsItem(
      part.icon,
      stringResource(part.title),
      if (part == OwnColorPart.PRIMARY) accentSummary(value, own.pageTitles) else value,
      kind = Summary.VALUE,
      onClick = { openPart(part) },
      trailing = { ColorDot(color) },
    )
  }
  if (scheme == null) SettingsItem(Symbols.Save, stringResource(Res.string.own_scheme_save) + "…", null, onClick = saveScheme)
  if (contrast(own.shownText(), Color(own.background)) < READABLE_CONTRAST) {
    SecondaryText(stringResource(Res.string.own_low_contrast), Modifier.padding(horizontal = 16.dp, vertical = 11.dp))
  }
}

@Composable
private fun accentSummary(label: String?, pageTitles: Boolean): String? =
  if (pageTitles) listOfNotNull(label, stringResource(Res.string.accent_page_titles_summary)).joinToString(" · ") else label

@Composable
private fun AccentSwatch(accent: AccentColor) {
  val seed = accent.seed
  val fill = if (seed != null) Modifier.background(seed, CircleShape)
  else Modifier.background(Brush.sweepGradient(listOf(Color(0xFF6C4FFF), Color(0xFF00838F), Color(0xFFFFB400), Color(0xFFC2185B), Color(0xFF6C4FFF))), CircleShape)
  Box(Modifier.size(22.dp).then(fill))
}
