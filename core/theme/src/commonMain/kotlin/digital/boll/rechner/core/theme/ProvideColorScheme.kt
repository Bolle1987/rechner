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
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.isSpecified

@Composable
fun commonProvideColorScheme(
  isSystemDark: Boolean,
  currentTheme: ThemeMode,
  isDynamicThemeEnabled: Boolean,
  currentCustomColor: Color,
  lightColorScheme: ColorScheme,
  darkColorScheme: ColorScheme,
  background: AppBackground,
): ColorScheme {
  val isDark =
    when (currentTheme) {
      ThemeMode.SYSTEM -> isSystemDark
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
    }
  // Read for light and dark alike, so switching between them does not rebuild everything below the theme.
  val scheme =
    when {
      isDynamicThemeEnabled -> provideDynamicColorScheme(isDark = isDark)
      currentCustomColor.isSpecified ->
        remember(currentCustomColor, isDark) {
          generateColorScheme(keyColor = currentCustomColor, isDark = isDark)
        }
      isDark -> darkColorScheme
      else -> lightColorScheme
    }
  return when (background) {
    AppBackground.TINTED -> scheme
    AppBackground.BLACK -> scheme.neutral(isDark, black = true)
    AppBackground.NEUTRAL, AppBackground.OWN -> scheme.neutral(isDark)
  }
}

@Composable
internal expect fun provideDynamicColorScheme(isDark: Boolean): ColorScheme

internal class OwnTheme(val colors: ColorScheme, val secondaryText: Color)

@Composable
internal expect fun provideOwnTheme(own: OwnColors?): OwnTheme?

@Stable
fun ColorScheme.toAmoled(): ColorScheme {
  return ColorScheme(
    primary = this.primary.darken(AMOLED_MAIN_FACTOR),
    onPrimary = this.onPrimary.darken(AMOLED_TEXT_FACTOR),
    primaryContainer = this.primaryContainer.darken(AMOLED_MAIN_FACTOR),
    onPrimaryContainer = this.onPrimaryContainer.darken(AMOLED_TEXT_FACTOR),
    inversePrimary = this.inversePrimary.darken(AMOLED_MAIN_FACTOR),
    secondary = this.secondary.darken(AMOLED_MAIN_FACTOR),
    onSecondary = this.onSecondary.darken(AMOLED_TEXT_FACTOR),
    secondaryContainer = this.secondaryContainer.darken(AMOLED_MAIN_FACTOR),
    onSecondaryContainer = this.onSecondaryContainer.darken(AMOLED_TEXT_FACTOR),
    tertiary = this.tertiary.darken(AMOLED_MAIN_FACTOR),
    onTertiary = this.onTertiary.darken(AMOLED_TEXT_FACTOR),
    tertiaryContainer = this.tertiaryContainer.darken(AMOLED_MAIN_FACTOR),
    onTertiaryContainer = this.onTertiaryContainer.darken(AMOLED_TEXT_FACTOR),
    background = Color.Black,
    onBackground = this.onBackground.darken(AMOLED_TEXT_FACTOR),
    surface = Color.Black,
    onSurface = this.onSurface.darken(AMOLED_TEXT_FACTOR),
    surfaceVariant = this.surfaceVariant.darken(AMOLED_MAIN_FACTOR),
    onSurfaceVariant = this.onSurfaceVariant.darken(AMOLED_TEXT_FACTOR),
    surfaceTint = this.surfaceTint.darken(AMOLED_MAIN_FACTOR),
    inverseSurface = this.inverseSurface.darken(AMOLED_MAIN_FACTOR),
    inverseOnSurface = this.inverseOnSurface.darken(AMOLED_TEXT_FACTOR),
    error = this.error.darken(AMOLED_MAIN_FACTOR),
    onError = this.onError.darken(AMOLED_TEXT_FACTOR),
    errorContainer = this.errorContainer.darken(AMOLED_MAIN_FACTOR),
    onErrorContainer = this.onErrorContainer.darken(AMOLED_TEXT_FACTOR),
    outline = this.outline.darken(AMOLED_MAIN_FACTOR),
    outlineVariant = this.outlineVariant.darken(AMOLED_MAIN_FACTOR),
    scrim = this.scrim.darken(AMOLED_MAIN_FACTOR),
    surfaceBright = this.surfaceBright.darken(AMOLED_MAIN_FACTOR),
    surfaceDim = this.surfaceDim.darken(AMOLED_MAIN_FACTOR),
    surfaceContainer = Color.Black,
    surfaceContainerHigh = this.surfaceContainerHigh.darken(AMOLED_MAIN_FACTOR),
    surfaceContainerHighest = this.surfaceContainerHighest.darken(AMOLED_MAIN_FACTOR),
    surfaceContainerLow = this.surfaceContainerLow.darken(AMOLED_MAIN_FACTOR),
    surfaceContainerLowest = this.surfaceContainerLowest.darken(AMOLED_MAIN_FACTOR),
    primaryFixed = this.primaryFixed.darken(AMOLED_MAIN_FACTOR),
    primaryFixedDim = this.primaryFixedDim.darken(AMOLED_MAIN_FACTOR),
    onPrimaryFixed = this.onPrimaryFixed.darken(AMOLED_TEXT_FACTOR),
    onPrimaryFixedVariant = this.onPrimaryFixedVariant,
    secondaryFixed = this.secondaryFixed.darken(AMOLED_MAIN_FACTOR),
    secondaryFixedDim = this.secondaryFixedDim.darken(AMOLED_MAIN_FACTOR),
    onSecondaryFixed = this.onSecondaryFixed.darken(AMOLED_TEXT_FACTOR),
    onSecondaryFixedVariant = this.onSecondaryFixedVariant,
    tertiaryFixed = this.tertiaryFixed.darken(AMOLED_MAIN_FACTOR),
    tertiaryFixedDim = this.tertiaryFixedDim.darken(AMOLED_MAIN_FACTOR),
    onTertiaryFixed = this.onTertiaryFixed.darken(AMOLED_TEXT_FACTOR),
    onTertiaryFixedVariant = this.onTertiaryFixedVariant.darken(AMOLED_TEXT_FACTOR),
  )
}

private fun Color.darken(alpha: Float) = this.copy(alpha = alpha).compositeOver(Color.Black)

private const val AMOLED_MAIN_FACTOR = 0.8f
private const val AMOLED_TEXT_FACTOR = 1f
