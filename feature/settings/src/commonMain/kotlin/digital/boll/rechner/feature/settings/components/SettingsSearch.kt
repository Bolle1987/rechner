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

package digital.boll.rechner.feature.settings.components

import rechner.core.common.generated.resources.help_design_menu_icons
import digital.boll.rechner.core.designsystem.icons.symbols.CleaningServices
import digital.boll.rechner.core.designsystem.icons.symbols.ColorLens
import digital.boll.rechner.core.designsystem.icons.symbols.Contrast
import digital.boll.rechner.core.designsystem.icons.symbols.DarkMode
import digital.boll.rechner.core.designsystem.icons.symbols.Dialpad
import digital.boll.rechner.core.designsystem.icons.symbols.EmojiSymbols
import digital.boll.rechner.core.designsystem.icons.symbols.ExitToApp
import digital.boll.rechner.core.designsystem.icons.symbols.FileOpen
import digital.boll.rechner.core.designsystem.icons.symbols.HorizontalRule
import digital.boll.rechner.core.designsystem.icons.symbols.Menu
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.designsystem.icons.iconpack.ClearBold
import digital.boll.rechner.core.designsystem.icons.iconpack.Fraction
import digital.boll.rechner.core.designsystem.icons.iconpack.IconPack
import digital.boll.rechner.core.designsystem.icons.symbols.Animation
import digital.boll.rechner.core.designsystem.icons.symbols.AppShortcut
import digital.boll.rechner.core.designsystem.icons.symbols.Architecture
import digital.boll.rechner.core.designsystem.icons.symbols.BacklightHigh
import digital.boll.rechner.core.designsystem.icons.symbols.BrightnessMedium
import digital.boll.rechner.core.designsystem.icons.symbols.Check
import digital.boll.rechner.core.designsystem.icons.symbols.CloudUpload
import digital.boll.rechner.core.designsystem.icons.symbols.DragHandle
import digital.boll.rechner.core.designsystem.icons.symbols.FormatColorFill
import digital.boll.rechner.core.designsystem.icons.symbols.FormatColorText
import digital.boll.rechner.core.designsystem.icons.symbols.History
import digital.boll.rechner.core.designsystem.icons.symbols.Keyboard
import digital.boll.rechner.core.designsystem.icons.symbols.KeyboardDoubleArrowLeft
import digital.boll.rechner.core.designsystem.icons.symbols.Lan
import digital.boll.rechner.core.designsystem.icons.symbols.MoveSelectionDown
import digital.boll.rechner.core.designsystem.icons.symbols.Palette
import digital.boll.rechner.core.designsystem.icons.symbols.Payments
import digital.boll.rechner.core.designsystem.icons.symbols.Percent
import digital.boll.rechner.core.designsystem.icons.symbols.Rule
import digital.boll.rechner.core.designsystem.icons.symbols.ScreenLockPortrait
import digital.boll.rechner.core.designsystem.icons.symbols.Sort
import digital.boll.rechner.core.designsystem.icons.symbols.SplitscreenBottom
import digital.boll.rechner.core.designsystem.icons.symbols.Star
import digital.boll.rechner.core.designsystem.icons.symbols.Subtitles
import digital.boll.rechner.core.designsystem.icons.symbols.SwapVert
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.designsystem.icons.symbols.Timer
import digital.boll.rechner.core.designsystem.icons.symbols.Translate
import digital.boll.rechner.core.designsystem.icons.symbols.Vibration
import digital.boll.rechner.core.designsystem.icons.symbols.ViewList
import digital.boll.rechner.core.designsystem.icons.symbols.WebAsset
import digital.boll.rechner.core.designsystem.icons.symbols._123
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.about_app
import rechner.core.common.generated.resources.background_own
import rechner.core.common.generated.resources.backup_export
import rechner.core.common.generated.resources.backup_export_text
import rechner.core.common.generated.resources.backup_import
import rechner.core.common.generated.resources.backup_import_text
import rechner.core.common.generated.resources.calculator_title
import rechner.core.common.generated.resources.cloud_backup
import rechner.core.common.generated.resources.cloud_backup_text
import rechner.core.common.generated.resources.common_comma
import rechner.core.common.generated.resources.converter_title
import rechner.core.common.generated.resources.file_name
import rechner.core.common.generated.resources.launcher_shortcuts_pin_hint
import rechner.core.common.generated.resources.launcher_shortcuts_summary
import rechner.core.common.generated.resources.launcher_shortcuts_title
import rechner.core.common.generated.resources.licenses_currency_api
import rechner.core.common.generated.resources.own_background
import rechner.core.common.generated.resources.own_colors
import rechner.core.common.generated.resources.own_primary
import rechner.core.common.generated.resources.own_scheme
import rechner.core.common.generated.resources.own_scheme_import
import rechner.core.common.generated.resources.own_subtitle
import rechner.core.common.generated.resources.own_text
import rechner.core.common.generated.resources.percent_tax_rate
import rechner.core.common.generated.resources.percent_vat
import rechner.core.common.generated.resources.region_own_value
import rechner.core.common.generated.resources.region_update_now
import rechner.core.common.generated.resources.settings_about_rechner_support
import rechner.core.common.generated.resources.accent_page_titles_check
import rechner.core.common.generated.resources.accent_page_titles_text
import rechner.core.common.generated.resources.settings_accent
import rechner.core.common.generated.resources.settings_app_background
import rechner.core.common.generated.resources.settings_as_cards
import rechner.core.common.generated.resources.settings_as_list
import rechner.core.common.generated.resources.settings_background_black
import rechner.core.common.generated.resources.settings_background_dark_mode
import rechner.core.common.generated.resources.settings_background_neutral
import rechner.core.common.generated.resources.settings_background_standard
import rechner.core.common.generated.resources.settings_background_tinted
import rechner.core.common.generated.resources.settings_calculator_support
import rechner.core.common.generated.resources.settings_choice_dialog
import rechner.core.common.generated.resources.settings_choice_sheet
import rechner.core.common.generated.resources.settings_choices_as
import rechner.core.common.generated.resources.settings_clear_cache
import rechner.core.common.generated.resources.settings_clear_key_label
import rechner.core.common.generated.resources.settings_clear_key_labels
import rechner.core.common.generated.resources.settings_color_theme
import rechner.core.common.generated.resources.settings_currency
import rechner.core.common.generated.resources.settings_dark_mode
import rechner.core.common.generated.resources.settings_decimal_separator
import rechner.core.common.generated.resources.help_settings_exit_delay
import rechner.core.common.generated.resources.settings_exit_delay
import rechner.core.common.generated.resources.home_note
import rechner.core.common.generated.resources.double_back_to_exit
import rechner.core.common.generated.resources.settings_dynamic_colors_support
import rechner.core.common.generated.resources.settings_format_time
import rechner.core.common.generated.resources.settings_format_time_support
import rechner.core.common.generated.resources.settings_fractional_output
import rechner.core.common.generated.resources.settings_history_view_button
import rechner.core.common.generated.resources.settings_history_view_button_support
import rechner.core.common.generated.resources.settings_icons
import rechner.core.common.generated.resources.menu_icons
import rechner.core.common.generated.resources.title_divider
import rechner.core.common.generated.resources.settings_icons_text
import rechner.core.common.generated.resources.menu_icons_summary
import rechner.core.common.generated.resources.settings_indian_numbering_system
import rechner.core.common.generated.resources.settings_keep_screen_on
import rechner.core.common.generated.resources.settings_keep_screen_on_support
import rechner.core.common.generated.resources.settings_key_layout_delete_bottom
import rechner.core.common.generated.resources.settings_key_layout_delete_top
import rechner.core.common.generated.resources.settings_key_layout_hint
import rechner.core.common.generated.resources.settings_key_layout_positions
import rechner.core.common.generated.resources.settings_key_layout_presets
import rechner.core.common.generated.resources.settings_key_shape
import rechner.core.common.generated.resources.settings_key_shape_round
import rechner.core.common.generated.resources.settings_key_shape_square
import rechner.core.common.generated.resources.settings_language
import rechner.core.common.generated.resources.settings_language_support
import rechner.core.common.generated.resources.settings_light_mode
import rechner.core.common.generated.resources.settings_page_app
import rechner.core.common.generated.resources.settings_page_design
import rechner.core.common.generated.resources.settings_page_keyboard
import rechner.core.common.generated.resources.settings_page_numbers
import rechner.core.common.generated.resources.settings_page_start
import rechner.core.common.generated.resources.settings_partial_history_view
import rechner.core.common.generated.resources.settings_partial_history_view_support
import rechner.core.common.generated.resources.settings_period
import rechner.core.common.generated.resources.settings_portrait_only
import rechner.core.common.generated.resources.settings_precision
import rechner.core.common.generated.resources.settings_precision_support
import rechner.core.common.generated.resources.settings_public_ip_consent
import rechner.core.common.generated.resources.settings_public_ip_consent_support
import rechner.core.common.generated.resources.settings_reduce_motion
import rechner.core.common.generated.resources.settings_region
import rechner.core.common.generated.resources.settings_show_as
import rechner.core.common.generated.resources.settings_sort_by_alphabetical
import rechner.core.common.generated.resources.settings_sort_by_scale_asc
import rechner.core.common.generated.resources.settings_sort_by_usage
import rechner.core.common.generated.resources.settings_space
import rechner.core.common.generated.resources.settings_starting_screen_support
import rechner.core.common.generated.resources.settings_stepped_drag_gesture
import rechner.core.common.generated.resources.settings_stepped_drag_gesture_support
import rechner.core.common.generated.resources.settings_theme
import rechner.core.common.generated.resources.settings_theme_system
import rechner.core.common.generated.resources.settings_thousands_separator
import rechner.core.common.generated.resources.settings_unit_groups_auto_sort
import rechner.core.common.generated.resources.settings_unit_groups_auto_sort_support
import rechner.core.common.generated.resources.settings_unit_groups_support
import rechner.core.common.generated.resources.settings_unit_groups_title
import rechner.core.common.generated.resources.settings_units_sorting
import rechner.core.common.generated.resources.settings_vibrations
import rechner.core.common.generated.resources.settings_vibrations_support
import rechner.core.common.generated.resources.tools_add_shortcut
import rechner.core.common.generated.resources.tools_hide
import rechner.core.common.generated.resources.tools_reorder
import rechner.core.common.generated.resources.tools_set_start

enum class SearchPage(val title: StringResource) {
  DESIGN(Res.string.settings_page_design),
  START(Res.string.settings_page_start),
  NUMBERS(Res.string.settings_page_numbers),
  KEYBOARD(Res.string.settings_page_keyboard),
  CALCULATOR(Res.string.calculator_title),
  CONVERTER(Res.string.converter_title),
  UNIT_GROUPS(Res.string.settings_unit_groups_title),
  APP(Res.string.settings_page_app),
}

internal class SearchEntry(
  val icon: ImageVector?,
  val title: StringResource,
  vararg val keywords: StringResource,
  val highlight: Boolean = true,
)

internal val ownColorDetails =
  setOf(Res.string.own_scheme, Res.string.own_text, Res.string.own_background, Res.string.own_primary, Res.string.own_subtitle)

private val settingsSearchIndex =
  mapOf(
    SearchPage.DESIGN to listOf(
      SearchEntry(
        Symbols.BrightnessMedium,
        Res.string.settings_theme,
        Res.string.settings_theme_system,
        Res.string.settings_light_mode,
        Res.string.settings_dark_mode,
        Res.string.settings_color_theme,
      ),
      SearchEntry(
        Symbols.Contrast,
        Res.string.settings_app_background,
        Res.string.settings_background_neutral,
        Res.string.settings_background_tinted,
        Res.string.background_own,
      ),
      SearchEntry(
        Symbols.DarkMode,
        Res.string.settings_background_dark_mode,
        Res.string.settings_background_standard,
        Res.string.settings_background_black,
      ),
      SearchEntry(Symbols.ColorLens, Res.string.settings_accent, Res.string.settings_dynamic_colors_support, Res.string.accent_page_titles_check, Res.string.accent_page_titles_text),
      SearchEntry(Symbols.Palette, Res.string.own_scheme, Res.string.own_colors, Res.string.own_scheme_import),
      SearchEntry(Symbols.FormatColorText, Res.string.own_text, Res.string.own_scheme),
      SearchEntry(Symbols.FormatColorFill, Res.string.own_background, Res.string.own_scheme),
      SearchEntry(Symbols.ColorLens, Res.string.own_primary, Res.string.own_scheme, Res.string.accent_page_titles_check, Res.string.accent_page_titles_text),
      SearchEntry(Symbols.Subtitles, Res.string.own_subtitle, Res.string.own_scheme),
      SearchEntry(
        Symbols.ViewList,
        Res.string.settings_show_as,
        Res.string.settings_as_cards,
        Res.string.settings_as_list,
      ),
      SearchEntry(
        Symbols.WebAsset,
        Res.string.settings_choices_as,
        Res.string.settings_choice_dialog,
        Res.string.settings_choice_sheet,
      ),
      SearchEntry(Symbols.EmojiSymbols, Res.string.settings_icons, Res.string.settings_icons_text),
      SearchEntry(Symbols.Menu, Res.string.menu_icons, Res.string.menu_icons_summary, Res.string.help_design_menu_icons),
      SearchEntry(Symbols.HorizontalRule, Res.string.title_divider),
      SearchEntry(Symbols.ScreenLockPortrait, Res.string.settings_portrait_only),
      SearchEntry(
        Symbols.BacklightHigh,
        Res.string.settings_keep_screen_on,
        Res.string.settings_keep_screen_on_support,
      ),
      SearchEntry(Symbols.Animation, Res.string.settings_reduce_motion),
    ),
    SearchPage.START to listOf(
      SearchEntry(
        Symbols.Star,
        Res.string.tools_set_start,
        Res.string.settings_starting_screen_support,
        highlight = false,
      ),
      SearchEntry(Symbols.Check, Res.string.tools_hide, highlight = false),
      SearchEntry(Symbols.DragHandle, Res.string.tools_reorder, highlight = false),
      SearchEntry(
        Symbols.AppShortcut,
        Res.string.tools_add_shortcut,
        Res.string.launcher_shortcuts_title,
        highlight = false,
      ),
    ),
    SearchPage.NUMBERS to listOf(
      SearchEntry(Symbols.Architecture, Res.string.settings_precision, Res.string.settings_precision_support),
      SearchEntry(
        Symbols._123,
        Res.string.settings_thousands_separator,
        Res.string.settings_period,
        Res.string.common_comma,
        Res.string.settings_space,
      ),
      SearchEntry(
        Symbols._123,
        Res.string.settings_decimal_separator,
        Res.string.settings_period,
        Res.string.common_comma,
      ),
      SearchEntry(Symbols._123, Res.string.settings_indian_numbering_system),
      SearchEntry(Symbols.Payments, Res.string.settings_currency, Res.string.settings_region),
      SearchEntry(
        Symbols.Percent,
        Res.string.percent_tax_rate,
        Res.string.percent_vat,
        Res.string.region_update_now,
        Res.string.region_own_value,
      ),
    ),
    SearchPage.KEYBOARD to listOf(
      SearchEntry(Symbols.Vibration, Res.string.settings_vibrations, Res.string.settings_vibrations_support),
      SearchEntry(IconPack.ClearBold, Res.string.settings_clear_key_label, Res.string.settings_clear_key_labels),
      SearchEntry(
        Symbols.Keyboard,
        Res.string.settings_key_shape,
        Res.string.settings_key_shape_square,
        Res.string.settings_key_shape_round,
      ),
      SearchEntry(
        Symbols.Keyboard,
        Res.string.settings_key_layout_presets,
        Res.string.settings_key_layout_delete_top,
        Res.string.settings_key_layout_delete_bottom,
      ),
      SearchEntry(
        Symbols.Dialpad,
        Res.string.settings_key_layout_positions,
        Res.string.settings_key_layout_hint,
      ),
    ),
    SearchPage.CALCULATOR to listOf(
      SearchEntry(
        IconPack.Fraction,
        Res.string.settings_fractional_output,
        Res.string.settings_calculator_support,
      ),
      SearchEntry(
        Symbols.History,
        Res.string.settings_history_view_button,
        Res.string.settings_history_view_button_support,
      ),
      SearchEntry(
        Symbols.SplitscreenBottom,
        Res.string.settings_partial_history_view,
        Res.string.settings_partial_history_view_support,
      ),
      SearchEntry(
        Symbols.MoveSelectionDown,
        Res.string.settings_stepped_drag_gesture,
        Res.string.settings_stepped_drag_gesture_support,
      ),
    ),
    SearchPage.CONVERTER to listOf(
      SearchEntry(
        Symbols.Rule,
        Res.string.settings_unit_groups_title,
        Res.string.settings_unit_groups_support,
      ),
      SearchEntry(
        Symbols.Sort,
        Res.string.settings_units_sorting,
        Res.string.settings_sort_by_alphabetical,
        Res.string.settings_sort_by_scale_asc,
        Res.string.settings_sort_by_usage,
      ),
      SearchEntry(Symbols.Timer, Res.string.settings_format_time, Res.string.settings_format_time_support),
    ),
    SearchPage.UNIT_GROUPS to listOf(
      SearchEntry(Symbols.Check, Res.string.tools_hide, highlight = false),
      SearchEntry(Symbols.DragHandle, Res.string.tools_reorder, highlight = false),
      SearchEntry(
        Symbols.SwapVert,
        Res.string.settings_unit_groups_auto_sort,
        Res.string.settings_unit_groups_auto_sort_support,
      ),
    ),
    SearchPage.APP to listOf(
      SearchEntry(
        Symbols.AppShortcut,
        Res.string.launcher_shortcuts_title,
        Res.string.launcher_shortcuts_summary,
        Res.string.launcher_shortcuts_pin_hint,
      ),
      SearchEntry(Symbols.Translate, Res.string.settings_language, Res.string.settings_language_support),
      SearchEntry(Symbols.ExitToApp, Res.string.settings_exit_delay, Res.string.home_note, Res.string.help_settings_exit_delay),
      SearchEntry(Symbols.KeyboardDoubleArrowLeft, Res.string.double_back_to_exit),
      SearchEntry(
        Symbols.Lan,
        Res.string.settings_public_ip_consent,
        Res.string.settings_public_ip_consent_support,
      ),
      SearchEntry(Symbols.CloudUpload, Res.string.cloud_backup, Res.string.cloud_backup_text),
      SearchEntry(
        BackupIcon,
        Res.string.backup_export,
        Res.string.backup_export_text,
        Res.string.file_name,
      ),
      SearchEntry(Symbols.FileOpen, Res.string.backup_import, Res.string.backup_import_text),
      SearchEntry(Symbols.CleaningServices, Res.string.settings_clear_cache, Res.string.licenses_currency_api),
      SearchEntry(null, Res.string.about_app, Res.string.settings_about_rechner_support),
    ),
  )

internal class SearchHit(val page: SearchPage, val entry: SearchEntry, val title: String, val rank: Int)

@Composable
internal fun rememberSearchHits(query: String): List<SearchHit> {
  val entries = settingsSearchIndex.flatMap { (page, targets) -> targets.map { page to it } }
  val texts = entries.map { (_, entry) ->
    stringResource(entry.title) to entry.keywords.map { stringResource(it) }
  }
  return remember(query, texts) {
    val words = foldForSearch(query).split(' ').filter { it.isNotBlank() }
    if (words.isEmpty()) return@remember emptyList()
    entries.zip(texts).mapNotNull { (target, text) ->
      val name = foldForSearch(text.first)
      val keywords = text.second.map(::foldForSearch)
      val rank =
        when {
          words.all { it in name } -> 0
          words.all { word -> word in name || keywords.any { word in it } } -> 1
          else -> return@mapNotNull null
        }
      SearchHit(target.first, target.second, text.first, rank)
    }.sortedBy { it.rank }
  }
}

internal expect fun foldForSearch(text: String): String

object SettingsSpotlight {
  var target by mutableStateOf<Pair<SearchPage, String>?>(null)
}

/** [level] goes from 1 down to 0 and is read while drawing. */
internal class Flash(
  val title: String?,
  val level: () -> Float,
  val spot: MutableState<Rect?>? = null,
  val onDismiss: () -> Unit = {},
)

internal val LocalFlash = staticCompositionLocalOf { Flash(null, { 0f }) }

private const val FLASH_HOLD_MS = 1200L
private const val FLASH_MS = 1900L

/** Counted by frames, not animated, so it also shows while Android has animations turned off. */
@Composable
internal fun rememberFlash(page: SearchPage?): Flash {
  val title = SettingsSpotlight.target?.takeIf { it.first == page }?.second
  var level by remember { mutableFloatStateOf(0f) }
  val spot = remember { mutableStateOf<Rect?>(null) }
  fun endSpotlight() {
    if (SettingsSpotlight.target?.first == page) SettingsSpotlight.target = null
    level = 0f
    spot.value = null
  }
  LaunchedEffect(title) {
    if (title == null) return@LaunchedEffect
    // Leaving the page cancels the effect; the spotlight must not wait for the next visit.
    try {
      val start = withFrameNanos { it }
      var elapsed = 0L
      while (elapsed < FLASH_MS) {
        elapsed = (withFrameNanos { it } - start) / 1_000_000L
        level =
          if (elapsed < FLASH_HOLD_MS) 1f
          else 1f - (elapsed - FLASH_HOLD_MS).toFloat() / (FLASH_MS - FLASH_HOLD_MS)
      }
    } finally {
      endSpotlight()
    }
  }
  return Flash(title, { level }, spot) { endSpotlight() }
}

@Composable
internal fun flashed(title: String): Modifier {
  val flash = LocalFlash.current
  if (flash.title != title) return Modifier
  val requester = remember { BringIntoViewRequester() }
  LaunchedEffect(Unit) {
    requester.bringIntoView()
    // Rows above may still change size, so scroll once more after a moment.
    delay(400)
    requester.bringIntoView()
  }
  return Modifier.bringIntoViewRequester(requester).onGloballyPositioned {
    flash.spot?.value = it.boundsInRoot()
  }
}

@Composable
internal fun Spotlight(flash: Flash) {
  val target = flash.spot?.value
  if (flash.title == null || target == null) return
  val ring = MaterialTheme.colorScheme.primary
  val dismiss by rememberUpdatedState(flash.onDismiss)
  var origin by remember { mutableStateOf(Offset.Zero) }
  Canvas(
    Modifier.fillMaxSize()
      .onGloballyPositioned { origin = it.positionInRoot() }
      .pointerInput(Unit) { detectTapGestures { dismiss() } }
  ) {
    val level = flash.level()
    if (level <= 0f) return@Canvas
    val hole = target.translate(-origin)
    val corner = CornerRadius(16.dp.toPx())
    val shade =
      Path().apply {
        fillType = PathFillType.EvenOdd
        addRect(Rect(Offset.Zero, size))
        addRoundRect(RoundRect(hole, corner))
      }
    drawPath(shade, Color.Black.copy(alpha = 0.55f * level))
    drawRoundRect(ring.copy(alpha = level), hole.topLeft, hole.size, corner, style = Stroke(2.5.dp.toPx()))
  }
}
