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

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.unit.ColorProvider
import digital.boll.rechner.core.designsystem.LocalSquareKeys

@Composable
internal fun IconButton(
  glanceModifier: GlanceModifier,
  containerColor: ColorProvider,
  @DrawableRes iconRes: Int,
  onClick: Action,
) = IconButton(glanceModifier, containerColor, ImageProvider(iconRes), onClick)

@Composable
internal fun IconButton(
  glanceModifier: GlanceModifier,
  containerColor: ColorProvider,
  provider: ImageProvider,
  onClick: Action,
) {
  val contentColor = RechnerGlanceTheme.colors.contentColorFor(containerColor)
  Box(modifier = glanceModifier.height(48.dp).padding(4.dp), contentAlignment = Alignment.Center) {
    Image(
      modifier =
        GlanceModifier.fillMaxWidth()
          .clickable(onClick)
          .cornerRadiusWithBackground(cornerRadius = if (LocalSquareKeys.current) 8.dp else 24.dp, color = containerColor)
          .padding(horizontal = 16.dp, vertical = 8.dp),
      provider = provider,
      contentDescription = null,
      colorFilter = ColorFilter.tint(contentColor),
    )
  }
}

@Composable
internal fun FloatingActionButton(
  glanceModifier: GlanceModifier,
  containerColor: ColorProvider = RechnerGlanceTheme.colors.primaryContainer,
  @DrawableRes iconRes: Int,
  contentColor: ColorProvider = RechnerGlanceTheme.colors.contentColorFor(containerColor),
  onClick: Action,
) {
  Box(modifier = glanceModifier.size(40.dp), contentAlignment = Alignment.Center) {
    Image(
      modifier =
        GlanceModifier.clickable(onClick)
          .cornerRadiusWithBackground(cornerRadius = 12.dp, color = containerColor)
          .padding(8.dp),
      provider = ImageProvider(iconRes),
      contentDescription = null,
      colorFilter = ColorFilter.tint(contentColor),
    )
  }
}

private fun RechnerColorProviders.contentColorFor(backgroundColor: ColorProvider): ColorProvider =
  when (backgroundColor) {
    primary -> onPrimary
    primaryContainer -> onPrimaryContainer
    secondaryContainer -> onSecondaryContainer
    inverseOnSurface -> onSurfaceVariant
    tertiaryContainer -> onTertiaryContainer
    else -> onBackground
  }

internal fun GlanceModifier.cornerRadiusWithBackground(
  cornerRadius: Dp,
  color: ColorProvider,
): GlanceModifier = this.background(color).cornerRadius(cornerRadius)
