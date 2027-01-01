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

package digital.boll.rechner.core.ui

import androidx.annotation.IntRange
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Keypad layout for buttons. Uses [FlowRow].
 *
 * @param modifier [Modifier] that will be applied to [FlowRow].
 * @param rows Amount of rows. Vertical size.
 * @param columns Amount of columns. Horizontal size.
 * @param verticalPadding Fraction of the available button height reserved for spacing.
 * @param horizontalPadding Fraction of the available button width reserved for spacing.
 * @param content Content, usually some buttons. Use `width` and `height` in `fillMaxWidth` and
 *   `fillMaxHeight` to build a [Modifier]. Passed [Composable]s are equally distributed, occupy
 *   entire height and width.
 */
@Composable
fun KeypadFlow(
  modifier: Modifier,
  rows: Int,
  columns: Int,
  // 0 causes floating error
  @IntRange(1, MAX_PADDING) horizontalPadding: Int = 10,
  @IntRange(1, MAX_PADDING) verticalPadding: Int = 10,
  content: @Composable FlowRowScope.(width: Float, height: Float) -> Unit,
) {
  val height: Float = (1f - verticalPadding / MAX_PADDING.toFloat()) / rows
  val width: Float = (1f - horizontalPadding / MAX_PADDING.toFloat()) / columns

  FlowRow(
    modifier = modifier,
    maxItemsInEachRow = columns,
    horizontalArrangement = Arrangement.SpaceAround,
    verticalArrangement = Arrangement.SpaceAround,
  ) {
    content(width, height)
  }
}

private const val MAX_PADDING = 100L
