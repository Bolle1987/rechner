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

package digital.boll.rechner.core.ui

import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import digital.boll.rechner.core.designsystem.LocalSquareKeys

@Composable
fun BasicKeyboardButton(
  modifier: Modifier,
  contentHeight: Float,
  onClick: () -> Unit,
  onLongClick: (() -> Unit)?,
  containerColor: Color,
  label: KeyLabel,
  contentDescription: String?,
  contentColor: Color,
) {
  Box(
    modifier =
      modifier
        .squashable(
          interactionSource = remember { MutableInteractionSource() },
          onClick = { onClick() },
          onLongClick = onLongClick,
          cornerRadiusRange = if (LocalSquareKeys.current) 12..20 else 30..50,
          animationSpec = tween(KeyboardButtonToken.SQUASH_ANIMATION_DURATION_MS),
        )
        .background(containerColor),
    contentAlignment = Alignment.Center,
  ) {
    KeyLabelContent(
      label = label,
      contentDescription = contentDescription,
      contentHeight = contentHeight,
      color = contentColor,
    )
  }
}

@Composable
fun KeyboardButtonLight(
  modifier: Modifier,
  label: KeyLabel,
  contentDescription: String?,
  contentHeight: Float,
  onLongClick: (() -> Unit)? = null,
  onClick: () -> Unit,
) {
  BasicKeyboardButton(
    modifier = modifier,
    contentHeight = contentHeight,
    onClick = onClick,
    onLongClick = onLongClick,
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    label = label,
    contentDescription = contentDescription,
    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
  )
}

@Composable
fun KeyboardButtonFilled(
  modifier: Modifier,
  label: KeyLabel,
  contentDescription: String?,
  contentHeight: Float,
  onLongClick: (() -> Unit)? = null,
  onClick: () -> Unit,
) {
  BasicKeyboardButton(
    modifier = modifier,
    contentHeight = contentHeight,
    onClick = onClick,
    onLongClick = onLongClick,
    containerColor = MaterialTheme.colorScheme.secondaryContainer,
    label = label,
    contentDescription = contentDescription,
    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
  )
}

@Composable
fun KeyboardButtonFilledPrimary(
  modifier: Modifier,
  label: KeyLabel,
  contentDescription: String?,
  contentHeight: Float,
  onClick: () -> Unit,
) {
  BasicKeyboardButton(
    modifier = modifier,
    contentHeight = contentHeight,
    onClick = onClick,
    onLongClick = null,
    containerColor = MaterialTheme.colorScheme.primaryContainer,
    label = label,
    contentDescription = contentDescription,
    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
  )
}

@Composable
fun KeyboardButtonTransparent(
  modifier: Modifier,
  label: KeyLabel,
  contentDescription: String?,
  contentHeight: Float,
  onClick: () -> Unit,
) {
  BasicKeyboardButton(
    modifier = modifier,
    contentHeight = contentHeight,
    onClick = onClick,
    onLongClick = null,
    containerColor = Color.Transparent,
    label = label,
    contentDescription = contentDescription,
    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
  )
}

@Composable
fun KeyboardButtonAccent(
  modifier: Modifier,
  label: KeyLabel,
  contentDescription: String?,
  contentHeight: Float,
  onLongClick: (() -> Unit)? = null,
  onClick: () -> Unit,
) {
  BasicKeyboardButton(
    modifier = modifier,
    contentHeight = contentHeight,
    onClick = onClick,
    onLongClick = onLongClick,
    containerColor = MaterialTheme.colorScheme.primaryContainer,
    label = label,
    contentDescription = contentDescription,
    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
  )
}

object KeyboardButtonToken {

  /** Height factor for icons. Mostly for main button in portrait mode. */
  const val ICON_HEIGHT_TALL = 1.1f

  /** Height factor for icons. Mostly for additional button in portrait mode */
  const val ICON_HEIGHT_TALL_SECONDARY = 1.6f

  /** Height factor for icons. Mostly for main button in landscape mode. */
  const val ICON_HEIGHT_SHORT = 1.3f

  /** Height factor for icons. Mostly for additional button in landscape mode. */
  const val ICON_HEIGHT_SHORT_SECONDARY = 1.1f

  const val SQUASH_ANIMATION_DURATION_MS = 200
}
