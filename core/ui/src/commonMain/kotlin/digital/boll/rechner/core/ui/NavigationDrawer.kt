/*
 * Unitto is a calculator for Android
 * Copyright (c) 2023-2025 Elshan Agaev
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

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.DrawerDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.designsystem.LocalWindowSize
import digital.boll.rechner.core.navigation.DrawerItem
import digital.boll.rechner.core.navigation.TopLevelRoute
import digital.boll.rechner.core.ui.RechnerDrawerState.Companion.saver
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
fun NavigationDrawer(
  modifier: Modifier,
  gesturesEnabled: Boolean,
  state: RechnerDrawerState,
  mainTabs: List<DrawerItem>,
  additionalTabs: List<DrawerItem>,
  currentDestination: TopLevelRoute?,
  onItemClick: (DrawerItem) -> Unit,
  content: @Composable () -> Unit,
) {
  val permanent = LocalWindowSize.current.widthSizeClass == WindowWidthSizeClass.Expanded
  // One layout for both drawers, with the content always first: saved state and ViewModel stores
  // of the screens are keyed by the content's place in the composition, so a separate layout per
  // drawer would give each orientation its own screens and search text.
  Box(modifier = modifier.fillMaxSize()) {
    Layout(
      content = {
        Box { content() }
        if (permanent) {
          PermanentDrawerSheet(
            modifier = Modifier.fillMaxHeight(),
            drawerContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            drawerContentColor = MaterialTheme.colorScheme.onSurface,
          ) {
            SheetContent(
              mainTabs = mainTabs,
              additionalTabs = additionalTabs,
              currentDestination = currentDestination,
              onItemClick = onItemClick,
            )
          }
        }
      }
    ) { measurables, constraints ->
      val width = constraints.maxWidth
      val height = constraints.maxHeight
      val sheet =
        measurables.getOrNull(1)?.measure(constraints.copy(minWidth = 0, minHeight = height))
      val sheetWidth = sheet?.width ?: 0
      val main =
        measurables[0].measure(Constraints.fixed((width - sheetWidth).coerceAtLeast(0), height))
      layout(width, height) {
        sheet?.placeRelative(0, 0)
        main.placeRelative(sheetWidth, 0)
      }
    }
    if (!permanent) {
      RechnerModalDrawer(
        drawerContent = {
          ModalDrawerSheet(
            modifier = Modifier.fillMaxHeight(),
            drawerContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            drawerContentColor = MaterialTheme.colorScheme.onSurface,
          ) {
            SheetContent(
              mainTabs = mainTabs,
              additionalTabs = additionalTabs,
              currentDestination = currentDestination,
              onItemClick = onItemClick,
            )
          }
        },
        gesturesEnabled = gesturesEnabled,
        state = state,
      )
    }
  }
}

/** Possible values of [RechnerDrawerState]. */
enum class RechnerDrawerValue {
  CLOSED,
  OPEN,
}

@Suppress("NotCloseable")
@Stable
class RechnerDrawerState(initialValue: RechnerDrawerValue) {
  internal val anchoredDraggableState = AnchoredDraggableState(initialValue = initialValue)

  /** Whether the drawer is open. */
  val isOpen: Boolean
    get() = currentValue == RechnerDrawerValue.OPEN

  val currentValue: RechnerDrawerValue
    get() {
      return anchoredDraggableState.currentValue
    }

  suspend fun open() =
    animateTo(targetValue = RechnerDrawerValue.OPEN, animationSpec = openDrawerMotionSpec)

  suspend fun close() =
    animateTo(targetValue = RechnerDrawerValue.CLOSED, animationSpec = closeDrawerMotionSpec)

  /**
   * The current position (in pixels) of the drawer sheet, or Float.NaN before the offset is
   * initialized.
   *
   * @see [AnchoredDraggableState.offset] for more information.
   */
  private val currentOffset: Float
    get() = anchoredDraggableState.offset

  private val openDrawerMotionSpec: FiniteAnimationSpec<Float> = spring(0.9f, 700.0f)

  private val closeDrawerMotionSpec: FiniteAnimationSpec<Float> = spring(1.0f, 1600.0f)

  internal fun requireOffset(): Float = anchoredDraggableState.requireOffset()

  private suspend fun animateTo(
    targetValue: RechnerDrawerValue,
    animationSpec: AnimationSpec<Float>,
    velocity: Float = anchoredDraggableState.lastVelocity,
  ) {
    anchoredDraggableState.anchoredDrag(targetValue = targetValue) { anchors, latestTarget ->
      val targetOffset = anchors.positionOf(latestTarget)
      if (!targetOffset.isNaN()) {
        var prev = if (currentOffset.isNaN()) 0f else currentOffset
        animate(prev, targetOffset, velocity, animationSpec) { value, velocity ->
          // Allow animation overshoot while holding the anchored-drag mutex.
          dragTo(value, velocity)
          prev = value
        }
      }
    }
  }

  companion object {
    /** The default [saver] implementation for [RechnerDrawerState]. */
    fun saver() =
      Saver<RechnerDrawerState, Boolean>(
        save = { it.isOpen },
        restore = { RechnerDrawerState(if (it) RechnerDrawerValue.OPEN else RechnerDrawerValue.CLOSED) },
      )
  }
}

@Composable
fun rememberRechnerDrawerState(initialValue: RechnerDrawerValue): RechnerDrawerState =
  rememberSaveable(saver = RechnerDrawerState.saver()) { RechnerDrawerState(initialValue) }

@Composable
private fun RechnerModalDrawer(
  drawerContent: @Composable () -> Unit,
  gesturesEnabled: Boolean,
  state: RechnerDrawerState,
) {
  val density = LocalDensity.current
  val drawerScope = rememberCoroutineScope()
  val drawerWidthPx = with(density) { RechnerModalDrawerMaxWidth.toPx() }
  val minValue = -drawerWidthPx
  val maxValue = 0f

  SideEffect {
    state.anchoredDraggableState.updateAnchors(
      DraggableAnchors {
        RechnerDrawerValue.CLOSED at minValue
        RechnerDrawerValue.OPEN at maxValue
      }
    )
  }

  DragHandle(state.anchoredDraggableState, state.isOpen, gesturesEnabled)

  Scrim(
    open = state.isOpen,
    onClose = { if (gesturesEnabled) drawerScope.launch { state.close() } },
    fraction = { fraction(minValue, maxValue, state.anchoredDraggableState.requireOffset()) },
  )

  Box(
    modifier =
      Modifier.offset {
          IntOffset(x = state.anchoredDraggableState.requireOffset().roundToInt(), y = 0)
        }
        .anchoredDraggable(
          state = state.anchoredDraggableState,
          orientation = Orientation.Horizontal,
          enabled = gesturesEnabled or state.isOpen,
        )
  ) {
    drawerContent()
  }
}

@Composable
internal expect fun DragHandle(
  anchoredDraggableState: AnchoredDraggableState<RechnerDrawerValue>,
  isOpen: Boolean,
  gesturesEnabled: Boolean,
)

@Composable
private fun Scrim(
  open: Boolean,
  onClose: () -> Unit,
  fraction: () -> Float,
  color: Color = DrawerDefaults.scrimColor,
) {
  val dismissDrawer =
    if (open) {
      Modifier.pointerInput(onClose) { detectTapGestures { onClose() } }
    } else {
      Modifier
    }

  Canvas(Modifier.fillMaxSize().then(dismissDrawer)) { drawRect(color, alpha = fraction()) }
}

@Suppress("SameParameterValue")
private fun fraction(a: Float, b: Float, pos: Float) = ((pos - a) / (b - a)).coerceIn(0f, 1f)

internal val RechnerModalDrawerDragHandleWidth = 36.dp
private val RechnerModalDrawerMaxWidth = 360.dp
