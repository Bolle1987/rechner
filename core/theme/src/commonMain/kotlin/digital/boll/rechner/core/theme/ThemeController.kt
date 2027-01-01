/*
 * Unitto is a calculator for Android
 * Copyright (c) 2025 Elshan Agaev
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

package digital.boll.rechner.core.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

class ThemeController(
  val lightColorScheme: ColorScheme,
  val darkColorScheme: ColorScheme,
  theme: ThemeMode,
  dynamicThemeEnabled: Boolean,
  background: AppBackground,
  customColor: Color,
  private val ownColors: OwnColors? = null,
) {
  val activeOwnColors: OwnColors?
    get() = ownColors.takeIf { currentAppBackground == AppBackground.OWN }

  var currentTheme: ThemeMode by mutableStateOf(theme)
    private set

  var isDynamicThemeEnabled: Boolean by mutableStateOf(dynamicThemeEnabled)
    private set

  var currentAppBackground: AppBackground by mutableStateOf(background)
    private set

  var currentCustomColor: Color by mutableStateOf(customColor)
    private set

  fun setTheme(mode: ThemeMode) {
    currentTheme = mode
  }

  fun enableDynamicTheme(enable: Boolean) {
    isDynamicThemeEnabled = enable
  }

  fun setAppBackground(background: AppBackground) {
    currentAppBackground = background
  }

  fun setCustomColor(color: Color) {
    currentCustomColor = color
  }

  @Composable
  internal fun provideColorScheme(isSystemDark: Boolean) =
    commonProvideColorScheme(
      isSystemDark = isSystemDark,
      currentTheme = currentTheme,
      isDynamicThemeEnabled = isDynamicThemeEnabled,
      currentCustomColor = currentCustomColor,
      lightColorScheme = lightColorScheme,
      darkColorScheme = darkColorScheme,
      background = currentAppBackground,
    )
}
