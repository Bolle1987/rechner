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

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.designsystem.LocalWindowSize

@Composable
fun PortraitLandscape(
  modifier: Modifier,
  displayContent: @Composable (Modifier) -> Unit,
  keypadContent: @Composable (Modifier) -> Unit,
) {
  if (LocalWindowSize.current.heightSizeClass > WindowHeightSizeClass.Compact) {
    ColumnWithConstraints(modifier) {
      val horizontalPadding = it.maxWidth * EXPANDED_CONTENT_HORIZONTAL_PADDING_FACTOR
      val keypadVerticalPadding = it.maxHeight * EXPANDED_KEYPAD_VERTICAL_PADDING_FACTOR
      displayContent(
        Modifier.fillMaxHeight(EXPANDED_DISPLAY_HEIGHT_FACTOR)
          .padding(horizontal = horizontalPadding)
      )
      keypadContent(Modifier.fillMaxSize().padding(horizontalPadding, keypadVerticalPadding))
    }
  } else {
    RowWithConstraints(modifier) {
      val contentModifier =
        Modifier.weight(1f)
          .fillMaxSize()
          .padding(
            start = it.maxWidth * COMPACT_CONTENT_HORIZONTAL_PADDING_FACTOR,
            top = 0.dp,
            end = it.maxWidth * COMPACT_CONTENT_HORIZONTAL_PADDING_FACTOR,
            bottom = it.maxHeight * COMPACT_CONTENT_BOTTOM_PADDING_FACTOR,
          )
      displayContent(contentModifier)
      keypadContent(contentModifier)
    }
  }
}

private const val EXPANDED_DISPLAY_HEIGHT_FACTOR = 0.38f
private const val EXPANDED_CONTENT_HORIZONTAL_PADDING_FACTOR = 0.03f
private const val EXPANDED_KEYPAD_VERTICAL_PADDING_FACTOR = 0.015f
private const val COMPACT_CONTENT_HORIZONTAL_PADDING_FACTOR = 0.015f
private const val COMPACT_CONTENT_BOTTOM_PADDING_FACTOR = 0.03f
