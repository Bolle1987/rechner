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

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SwipeSide(
  val icon: ImageVector,
  val label: String,
  val destructive: Boolean = false,
  val removes: Boolean = false,
  val onSwipe: () -> Unit,
)

private const val THRESHOLD = 0.35f

private const val FADE = 0.8f

private const val REMOVE_WAIT_MS = 1000L

private val SETTLE = spring(visibilityThreshold = 1f)

private fun swipeFade(offset: Float, width: Int): Float =
  if (width == 0) 0f else (abs(offset) / width / THRESHOLD).coerceIn(0f, 1f)

@Composable
fun SwipeBox(
  toRight: SwipeSide?,
  toLeft: SwipeSide?,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  shape: Shape = RectangleShape,
  swipingBackground: Color = Color.Unspecified,
  content: @Composable () -> Unit,
) {
  var offset by remember { mutableFloatStateOf(0f) }
  var width by remember { mutableIntStateOf(0) }
  var busy by remember { mutableStateOf(false) }
  var settling by remember { mutableStateOf<Job?>(null) }
  val scope = rememberCoroutineScope()
  val haptic = LocalHapticFeedback.current
  val right by rememberUpdatedState(toRight)
  val left by rememberUpdatedState(toLeft)
  val active by rememberUpdatedState(enabled)

  Box(
    modifier
      .onSizeChanged { width = it.width }
      .pointerInput(Unit) {
        awaitEachGesture {
          val down = awaitFirstDown(requireUnconsumed = false)
          if (!active || busy) return@awaitEachGesture
          var slop = 0f
          val start =
            awaitHorizontalTouchSlopOrCancellation(down.id) { change, overSlop ->
              if (active && (if (overSlop > 0f) right else left) != null) {
                change.consume()
                slop = overSlop
              }
            } ?: return@awaitEachGesture
          settling?.cancel()
          var armed = abs(offset) > width * THRESHOLD
          fun moveBy(delta: Float) {
            val min = if (left != null) -width.toFloat() else 0f
            val max = if (right != null) width.toFloat() else 0f
            offset = (offset + delta).coerceIn(min, max)
            val nowArmed = abs(offset) > width * THRESHOLD
            if (nowArmed != armed) {
              armed = nowArmed
              if (nowArmed) haptic.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
            }
          }
          moveBy(slop)
          val lifted =
            horizontalDrag(start.id) { change ->
              moveBy(change.positionChange().x)
              change.consume()
            }
          val side =
            (if (offset > 0f) right else if (offset < 0f) left else null)?.takeIf {
              lifted && armed
            }
          settling =
            scope.launch {
              if (side != null) {
                busy = true
                animate(offset, offset.sign * width, animationSpec = SETTLE) { value, _ ->
                  offset = value
                }
                side.onSwipe()
                if (side.removes) delay(REMOVE_WAIT_MS)
              }
              animate(offset, 0f, animationSpec = SETTLE) { value, _ -> offset = value }
              busy = false
            }
        }
      }
  ) {
    val side = if (offset > 0f) right else if (offset < 0f) left else null
    if (side != null) {
      val colors = MaterialTheme.colorScheme
      val color = if (side.destructive) colors.error else colors.primary
      val contentColor = if (side.destructive) colors.onError else colors.onPrimary
      Row(
        Modifier.matchParentSize().clip(shape).background(color).padding(horizontal = 20.dp),
        horizontalArrangement =
          if (offset > 0f) Arrangement.Absolute.Left else Arrangement.Absolute.Right,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(side.icon, null, tint = contentColor)
        Spacer(Modifier.width(8.dp))
        Text(
          side.label,
          color = contentColor,
          style = MaterialTheme.typography.bodyLarge,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
    Box(
      Modifier.absoluteOffset { IntOffset(offset.roundToInt(), 0) }
        .graphicsLayer { alpha = 1f - swipeFade(offset, width) * FADE }
        .then(
          if (offset != 0f && swipingBackground.isSpecified) Modifier.background(swipingBackground)
          else Modifier
        )
    ) {
      content()
    }
  }
}
