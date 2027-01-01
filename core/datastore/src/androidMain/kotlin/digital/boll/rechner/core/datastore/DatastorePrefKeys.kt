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

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey

object DatastorePrefKeys {
  val KEY_SHORTCUT_GRAPHITE = booleanPreferencesKey("shortcut_graphite")
  val KEY_SHORTCUT_ORDER = stringPreferencesKey("shortcut_order")
  val KEY_ENABLED_SHORTCUTS = stringPreferencesKey("enabled_shortcuts")
  val KEY_THEME = stringPreferencesKey("theme")
  val KEY_DYNAMIC_THEME_ENABLED = booleanPreferencesKey("dynamic_theme_enabled")
  val KEY_BACKGROUND = stringPreferencesKey("background")
  val KEY_OWN_BACKGROUND = intPreferencesKey("own_background")
  val KEY_OWN_TEXT_SOURCE = stringPreferencesKey("own_text_source")
  val KEY_OWN_TEXT = intPreferencesKey("own_text")
  val KEY_OWN_PRIMARY_SOURCE = stringPreferencesKey("own_primary_source")
  val KEY_OWN_PRIMARY = intPreferencesKey("own_primary")
  val KEY_OWN_SUBTITLE_SOURCE = stringPreferencesKey("own_subtitle_source")
  val KEY_OWN_SUBTITLE = intPreferencesKey("own_subtitle")
  val KEY_OWN_TITLES = booleanPreferencesKey("own_titles")
  val KEY_OWN_PAGE_TITLES = booleanPreferencesKey("own_page_titles")
  val KEY_PAGE_TITLES = booleanPreferencesKey("page_titles")
  val KEY_OWN_SCHEMES = stringSetPreferencesKey("own_schemes")
  val KEY_OWN_COLORS_CONFIRMED = booleanPreferencesKey("own_colors_confirmed")
  val KEY_RECENT_COLORS = stringPreferencesKey("recent_colors")
  val KEY_COLOR_PALETTE = booleanPreferencesKey("color_palette")
  val KEY_SETTINGS_LIST = booleanPreferencesKey("settings_list")
  val KEY_SETTINGS_ICONS = booleanPreferencesKey("settings_icons")
  val KEY_MENU_ICONS = booleanPreferencesKey("menu_icons")
  val KEY_TITLE_DIVIDER = booleanPreferencesKey("title_divider")
  val KEY_CHOICE_SHEET = booleanPreferencesKey("choice_sheet")
  val KEY_PORTRAIT_ONLY = booleanPreferencesKey("portrait_only")
  val KEY_REDUCE_MOTION = stringPreferencesKey("reduce_motion")
  val KEY_CUSTOM_COLOR = longPreferencesKey("custom_color")
  val KEY_STARTING_SCREEN = stringPreferencesKey("starting_screen")
  val KEY_MENU_TOOLS = stringPreferencesKey("menu_tools")
  val KEY_HIDDEN_TOOLS = stringPreferencesKey("hidden_tools")
  val KEY_VIBRATIONS_ENABLED = booleanPreferencesKey("vibrations_enabled")
  val KEY_KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
  val KEY_SETTINGS_EXIT_DELAY = stringPreferencesKey("settings_exit_delay")
  val KEY_DOUBLE_BACK_TO_EXIT = booleanPreferencesKey("double_back_to_exit")
  val KEY_PUBLIC_IP_CONSENT = booleanPreferencesKey("public_ip_consent")
  val KEY_CLOUD_BACKUP = booleanPreferencesKey("cloud_backup")
  val KEY_KEYPAD_LAYOUT = stringPreferencesKey("keypad_layout")
  val KEY_SQUARE_KEYS = booleanPreferencesKey("square_keys")
  val KEY_CLEAR_KEY_LABEL = stringPreferencesKey("clear_key_label")
  val KEY_DIGITS_PRECISION = intPreferencesKey("digits_precision")
  val KEY_GROUPING_SEPARATOR = stringPreferencesKey("grouping_separator")
  val KEY_DECIMAL_SEPARATOR = stringPreferencesKey("decimal_separator")
  val KEY_INDIAN_GROUPING = booleanPreferencesKey("indian_grouping")
  val KEY_RADIAN_MODE = booleanPreferencesKey("radian_mode")
  val KEY_PARTIAL_HISTORY_VIEW = booleanPreferencesKey("partial_history_view")
  val KEY_STEPPED_PARTIAL_HISTORY_VIEW = booleanPreferencesKey("stepped_partial_history_view")
  val KEY_OPEN_HISTORY_VIEW_BUTTON = booleanPreferencesKey("open_history_view_button")
  val KEY_INITIAL_PARTIAL_HISTORY_VIEW = booleanPreferencesKey("initial_partial_history_view")
  val KEY_FRACTIONAL_OUTPUT = booleanPreferencesKey("fractional_output")
  val KEY_ADDITIONAL_BUTTONS = booleanPreferencesKey("additional_buttons")
  val KEY_INVERSE_MODE = booleanPreferencesKey("inverse_mode")
  val KEY_LATEST_LEFT_SIDE = stringPreferencesKey("latest_left_side")
  val KEY_LATEST_RIGHT_SIDE = stringPreferencesKey("latest_right_side")
  val KEY_SHOWN_UNIT_GROUPS = stringPreferencesKey("shown_unit_groups")
  val KEY_UNIT_GROUP_ORDER = stringPreferencesKey("unit_group_order")
  val KEY_UNIT_CONVERTER_FAVORITES_ONLY = booleanPreferencesKey("unit_converter_favorites_only")
  val KEY_UNIT_CONVERTER_FORMAT_TIME = booleanPreferencesKey("unit_converter_format_time")
  val KEY_UNIT_CONVERTER_SORTING = stringPreferencesKey("unit_converter_sorting")
  val KEY_REGION_CURRENCY = stringPreferencesKey("region_currency")
  val KEY_REGION_TAX_RATE = stringPreferencesKey("region_tax_rate")
  val KEY_PERCENT_TAX_RATE = stringPreferencesKey("percent_tax_rate")
}
