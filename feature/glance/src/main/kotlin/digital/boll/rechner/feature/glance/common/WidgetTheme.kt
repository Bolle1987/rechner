/*
 * Unitto is a calculator for Android
 * Copyright (c) 2024-2025 Elshan Agaev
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

package digital.boll.rechner.feature.glance.common

import android.content.Context
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.glance.GlanceComposable
import androidx.glance.LocalContext
import androidx.glance.color.ColorProvider
import androidx.glance.unit.ColorProvider
import digital.boll.rechner.core.datastore.AppPreferences
import digital.boll.rechner.core.designsystem.LocalSquareKeys
import digital.boll.rechner.core.designsystem.theme.DarkThemeColors
import digital.boll.rechner.core.designsystem.theme.LightThemeColors
import digital.boll.rechner.core.theme.AppBackground
import digital.boll.rechner.core.theme.ownCalculatorScheme
import digital.boll.rechner.core.theme.toAmoled

@Composable
internal fun WidgetTheme(prefs: AppPreferences, content: @Composable () -> Unit) {
  val context = LocalContext.current
  val own = prefs.activeOwnColors?.let { ownCalculatorScheme(context, it) }
  val colors =
    if (own != null) rechnerColorProviders(own, own)
    else systemColorProviders(context, prefs.background == AppBackground.BLACK)
  CompositionLocalProvider(
    LocalRechnerGlanceColors provides colors,
    LocalSquareKeys provides prefs.squareKeys,
    content = content,
  )
}

object RechnerGlanceTheme {
  val colors: RechnerColorProviders
    @GlanceComposable @Composable @ReadOnlyComposable get() = LocalRechnerGlanceColors.current
}

internal val LocalRechnerGlanceColors: ProvidableCompositionLocal<RechnerColorProviders> =
  staticCompositionLocalOf {
    rechnerColorProviders(LightThemeColors, DarkThemeColors)
  }

data class RechnerColorProviders(
  val primary: ColorProvider,
  val onPrimary: ColorProvider,
  val primaryContainer: ColorProvider,
  val onPrimaryContainer: ColorProvider,
  val secondaryContainer: ColorProvider,
  val onSecondaryContainer: ColorProvider,
  val inverseOnSurface: ColorProvider,
  val tertiaryContainer: ColorProvider,
  val onTertiaryContainer: ColorProvider,
  val onBackground: ColorProvider,
  val surfaceContainer: ColorProvider,
  val surfaceVariant: ColorProvider,
  val onSurfaceVariant: ColorProvider,
  val outline: ColorProvider,
)

internal fun systemColorProviders(context: Context, isAmoledEnabled: Boolean): RechnerColorProviders {
  val dark = dynamicDarkColorScheme(context)
  return rechnerColorProviders(dynamicLightColorScheme(context), if (isAmoledEnabled) dark.toAmoled() else dark)
}

private fun rechnerColorProviders(light: ColorScheme, dark: ColorScheme) =
  RechnerColorProviders(
    primary = ColorProvider(light.primary, dark.primary),
    onPrimary = ColorProvider(light.onPrimary, dark.onPrimary),
    primaryContainer = ColorProvider(light.primaryContainer, dark.primaryContainer),
    onPrimaryContainer = ColorProvider(light.onPrimaryContainer, dark.onPrimaryContainer),
    surfaceContainer = ColorProvider(light.surfaceContainer, dark.surfaceContainer),
    surfaceVariant = ColorProvider(light.surfaceVariant, dark.surfaceVariant),
    onSurfaceVariant = ColorProvider(light.onSurfaceVariant, dark.onSurfaceVariant),
    secondaryContainer = ColorProvider(light.secondaryContainer, dark.secondaryContainer),
    onSecondaryContainer = ColorProvider(light.onSecondaryContainer, dark.onSecondaryContainer),
    inverseOnSurface = ColorProvider(light.inverseOnSurface, dark.inverseOnSurface),
    tertiaryContainer = ColorProvider(light.tertiaryContainer, dark.tertiaryContainer),
    onTertiaryContainer = ColorProvider(light.onTertiaryContainer, dark.onTertiaryContainer),
    onBackground = ColorProvider(light.onBackground, dark.onBackground),
    outline = ColorProvider(light.outline, dark.outline),
  )
