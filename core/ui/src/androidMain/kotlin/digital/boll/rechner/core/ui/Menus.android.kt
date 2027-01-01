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

import android.graphics.Rect
import android.view.View
import android.view.ViewTreeObserver
import android.view.WindowInsets as SystemInsets
import android.view.WindowManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlin.math.abs

private val MenuShape = RoundedCornerShape(20.dp)
private val EdgeGap = 8.dp
private val MinSideGap = 4.dp
private val ShadowRoom = 32.dp
private val LightShadow = 6.dp
private val DarkShadows = listOf(
  Shadow(24.dp, Color.Black, offset = DpOffset((-2).dp, 8.dp)),
  Shadow(16.dp, Color.Black, offset = DpOffset((-1).dp, 5.dp)),
  Shadow(4.dp, Color.Black, offset = DpOffset(0.dp, 1.dp)),
)
private val GrowEasing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
private const val MENU_MILLIS = 250
private const val GROW_MILLIS = 220
private const val EVEN_CONTRAST_LUMINANCE = 0.179f
private const val FADE_MILLIS = 120

private val LocalMenuSwitch = compositionLocalOf { { false } }

private class MenuPosition(private val place: (anchor: IntRect, menu: IntSize, ltr: Boolean) -> IntOffset) : PopupPositionProvider {
  var room by mutableStateOf(IntOffset.Zero)
  var pivot by mutableStateOf(TransformOrigin.Center)

  override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset {
    val menu = IntSize(popupContentSize.width - 2 * room.x, popupContentSize.height - 2 * room.y)
    val at = place(anchorBounds, menu, layoutDirection == LayoutDirection.Ltr)
    val fromLeft = abs(at.x - anchorBounds.left) <= abs(at.x + menu.width - anchorBounds.right)
    val fromTop = at.y + menu.height / 2 >= anchorBounds.center.y
    pivot = TransformOrigin(
      (room.x + if (fromLeft) 0 else menu.width).toFloat() / popupContentSize.width,
      (room.y + if (fromTop) 0 else menu.height).toFloat() / popupContentSize.height,
    )
    return at - room
  }
}

// A dialog has a window of its own: the anchor counts from its corner, the visible area from the corner of the screen.
private fun visibleArea(root: View): Rect {
  val metrics = root.context.getSystemService(WindowManager::class.java).maximumWindowMetrics
  val screen = Rect(metrics.bounds).apply { inset(metrics.windowInsets.getInsetsIgnoringVisibility(SystemInsets.Type.systemBars())) }
  val corner = IntArray(2).also(root::getLocationOnScreen)
  return Rect().also(root::getWindowVisibleDisplayFrame).apply { intersect(screen); offset(-corner[0], -corner[1]) }
}

@Composable
actual fun AnchoredMenu(
  expanded: Boolean,
  onDismiss: () -> Unit,
  fill: Color,
  modifier: Modifier,
  focusable: Boolean,
  content: @Composable () -> Unit,
) {
  val density = LocalDensity.current
  val gap = with(density) { EdgeGap.roundToPx() }
  val root = LocalView.current.rootView
  // Opening the menu closes the keyboard, and the window of a dialog moves with it.
  var area by remember(root) { mutableStateOf(Rect()) }
  if (expanded && area.isEmpty) area = visibleArea(root)
  DisposableEffect(root, expanded) {
    val update = ViewTreeObserver.OnPreDrawListener { area = visibleArea(root); true }
    if (expanded) {
      area = visibleArea(root)
      root.viewTreeObserver.addOnPreDrawListener(update)
    }
    onDispose { root.viewTreeObserver.removeOnPreDrawListener(update) }
  }
  val minGap = with(density) { MinSideGap.roundToPx() }
  val position = remember(gap, minGap, root) {
    MenuPosition { anchor, menu, _ ->
      val side = ((area.width() - menu.width) / 2).coerceIn(minGap, gap)
      val visible = Rect(area).apply { inset(side, gap) }
      val x = if (anchor.center.x > root.width / 2) anchor.right - menu.width else anchor.left
      val above = anchor.top - menu.height
      val y = if (anchor.bottom + menu.height > visible.bottom && above >= visible.top) above else anchor.bottom
      IntOffset(
        x.coerceAtMost(visible.right - menu.width).coerceAtLeast(visible.left),
        y.coerceAtMost(visible.bottom - menu.height).coerceAtLeast(visible.top),
      )
    }
  }
  val bounds = with(density) {
    Modifier.sizeIn(
      maxWidth = (area.width() - 2 * minGap).coerceAtLeast(0).toDp(),
      maxHeight = (area.height() - 2 * gap).coerceAtLeast(0).toDp(),
    )
  }
  MenuPopup(expanded, onDismiss, position, fill, bounds.then(modifier), focusable, content)
}

@Composable
private fun MenuPopup(
  expanded: Boolean, onDismiss: () -> Unit, position: MenuPosition, fill: Color, modifier: Modifier, focusable: Boolean, content: @Composable () -> Unit,
) {
  val state = remember { MutableTransitionState(false) }
  val switching = LocalMenuSwitch.current
  var crossfade by remember { mutableStateOf(false) }
  if (state.targetState != expanded) crossfade = switching()
  state.targetState = expanded
  if (!state.currentState && !state.targetState) return
  Popup(position, onDismiss, PopupProperties(focusable, clippingEnabled = false)) {
    val transition = rememberTransition(state)
    val shown by transition.animateFloat({ tween(if (crossfade) MENU_MILLIS else FADE_MILLIS, easing = LinearEasing) }) { if (it) 1f else 0f }
    val size by transition.animateFloat({ tween(if (targetState) GROW_MILLIS else FADE_MILLIS, easing = GrowEasing) }) { if (it || crossfade) 1f else 0.6f }
    val colors = MaterialTheme.colorScheme
    val dark = fill.luminance() < EVEN_CONTRAST_LUMINANCE
    val edge = if (dark) colors.outline else lerp(colors.surfaceContainer, colors.outline, 0.5f)
    Box(
      Modifier
        .pointerInput(onDismiss) { detectTapGestures { onDismiss() } }
        .graphicsLayer {
          alpha = shown
          scaleX = size
          scaleY = size
          transformOrigin = position.pivot
        }
        .layout { measurable, constraints ->
          val menu = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
          val room = ShadowRoom.roundToPx()
          val x = minOf(room, (constraints.maxWidth - menu.width) / 2)
          val y = minOf(room, (constraints.maxHeight - menu.height) / 2)
          position.room = IntOffset(x, y)
          layout(menu.width + 2 * x, menu.height + 2 * y) { menu.place(x, y) }
        }
        .pointerInput(Unit) { detectTapGestures { } }
        .then(if (dark) DarkShadows.fold(Modifier as Modifier) { all, shadow -> all.dropShadow(MenuShape, shadow) } else Modifier.shadow(LightShadow, MenuShape, clip = false))
        .background(fill, MenuShape)
        .border(1.dp, edge, MenuShape)
        .clip(MenuShape),
    ) {
      Column(modifier.width(IntrinsicSize.Max).verticalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
        MenuItems(staggered = !crossfade, content)
      }
    }
  }
}

@Composable
private fun MenuItems(staggered: Boolean, content: @Composable () -> Unit) {
  val progress = remember { Animatable(if (staggered) 0f else 1f) }
  LaunchedEffect(Unit) { progress.animateTo(1f, tween(MENU_MILLIS, easing = LinearEasing)) }
  Layout(content) { measurables, constraints ->
    val items = measurables.map { it.measure(constraints) }
    layout(items.maxOfOrNull { it.width } ?: constraints.minWidth, items.sumOf { it.height }) {
      var y = 0
      items.forEachIndexed { index, item ->
        val start = index / (2f * items.size)
        item.placeRelativeWithLayer(0, y) {
          val visible = LinearOutSlowInEasing.transform(((progress.value - start) * 2).coerceIn(0f, 1f))
          alpha = visible
          translationY = (visible - 1) * 10.dp.toPx()
        }
        y += item.height
      }
    }
  }
}
