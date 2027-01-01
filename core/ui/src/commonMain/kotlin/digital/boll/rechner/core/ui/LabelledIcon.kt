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

package digital.boll.rechner.core.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.TooltipState
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupPositionProvider
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

@Composable
fun LabelledIconButton(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  content: @Composable () -> Unit,
) {
  Labelled(label, modifier) {
    IconButton(onClick = onClick, enabled = enabled, content = content)
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Labelled(label: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
  val state = rememberTooltipState()
  val density = LocalDensity.current
  val insets = WindowInsets.safeDrawing
  val above = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above)
  val below = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Below)
  val position = remember(above, below, density, insets) {
    object : PopupPositionProvider {
      override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
      ): IntOffset {
        val preferred = above.calculatePosition(anchorBounds, windowSize, layoutDirection, popupContentSize)
        val point = if (preferred.y >= insets.getTop(density)) preferred else {
          below.calculatePosition(anchorBounds, windowSize, layoutDirection, popupContentSize)
        }
        val gap = with(density) { 8.dp.roundToPx() }
        val left = insets.getLeft(density, layoutDirection) + gap
        val right = windowSize.width - insets.getRight(density, layoutDirection) - popupContentSize.width - gap
        return IntOffset(point.x.coerceIn(left, maxOf(left, right)), point.y)
      }
    }
  }
  Box(modifier) {
    TooltipBox(
      positionProvider = position,
      tooltip = { PlainTooltip { Text(label) } },
      state = state,
      modifier = Modifier.showOnLongPress(state),
      enableUserInput = false,
      content = content,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
private fun Modifier.showOnLongPress(state: TooltipState): Modifier = pointerInput(state) {
  coroutineScope {
    awaitEachGesture {
      awaitFirstDown(pass = PointerEventPass.Initial)
      val ended = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
        waitForUpOrCancellation(PointerEventPass.Initial)
        true
      }
      if (ended == null) {
        launch { state.show() }
        waitForUpOrCancellation(PointerEventPass.Initial)?.consume()
      }
    }
  }
}
