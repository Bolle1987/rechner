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

package digital.boll.rechner.feature.settings.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import androidx.compose.ui.zIndex
import digital.boll.rechner.core.common.ClearKeyLabel
import digital.boll.rechner.core.common.KeypadKey
import digital.boll.rechner.core.common.KeypadLayout
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.designsystem.LocalSquareKeys
import digital.boll.rechner.core.designsystem.icons.symbols.Check
import digital.boll.rechner.core.designsystem.icons.symbols.Keyboard
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.ui.KeyLabel
import digital.boll.rechner.core.ui.KeyLabelContent
import digital.boll.rechner.core.ui.KeypadButton
import digital.boll.rechner.core.ui.KeypadButton.Companion.DivideKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.EqualKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key1
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key2
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key3
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key4
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key5
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key6
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key7
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key8
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key9
import digital.boll.rechner.core.ui.KeypadButton.Companion.MinusKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.MultiplyKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.PercentKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.PlusKey
import digital.boll.rechner.core.ui.keypadButton
import digital.boll.rechner.feature.settings.components.SettingsCardShape
import digital.boll.rechner.feature.settings.components.SettingsGroup
import digital.boll.rechner.feature.settings.components.SettingsHeader
import digital.boll.rechner.feature.settings.components.SettingsHint
import digital.boll.rechner.feature.settings.components.SettingsItem
import digital.boll.rechner.feature.settings.components.flashed
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.settings_key_layout_custom
import rechner.core.common.generated.resources.settings_key_layout_delete_bottom
import rechner.core.common.generated.resources.settings_key_layout_delete_top
import rechner.core.common.generated.resources.settings_key_layout_hint
import rechner.core.common.generated.resources.settings_key_layout_positions
import rechner.core.common.generated.resources.settings_key_layout_presets
import rechner.core.common.generated.resources.settings_key_layout_rows

@Composable
internal fun keypadLayoutName(layout: KeypadLayout): String =
  stringResource(
    when (layout) {
      KeypadLayout.DeleteTop -> Res.string.settings_key_layout_delete_top
      KeypadLayout.DeleteBottom -> Res.string.settings_key_layout_delete_bottom
      else -> Res.string.settings_key_layout_custom
    }
  )

@Composable
internal fun KeypadLayoutSettings(
  storedLayout: KeypadLayout,
  clearKeyLabel: ClearKeyLabel,
  decimalSeparator: String,
  save: (KeypadLayout) -> Unit,
) {
  var layout by remember(storedLayout) { mutableStateOf(storedLayout) }
  val change: (KeypadLayout) -> Unit = { new ->
    layout = new
    save(new)
  }

  val presets = stringResource(Res.string.settings_key_layout_presets)
  val positions = stringResource(Res.string.settings_key_layout_positions)
  SettingsGroup(header = presets, spot = presets) {
    KeypadLayout.presets.forEach { preset ->
      SettingsItem(
        Symbols.Keyboard,
        keypadLayoutName(preset),
        stringResource(
          Res.string.settings_key_layout_rows,
          preset.labels(KeypadLayout.TOP_SLOTS, clearKeyLabel, decimalSeparator),
          preset.labels(KeypadLayout.BOTTOM_SLOTS, clearKeyLabel, decimalSeparator),
        ),
        onClick = { change(preset) },
        trailing = {
          if (preset == layout) {
            Icon(Symbols.Check, null, tint = MaterialTheme.colorScheme.primary)
          }
        },
      )
    }
  }
  SettingsHeader(positions)
  KeypadLayoutEditor(
    layout = layout,
    clearKeyLabel = clearKeyLabel,
    decimalSeparator = decimalSeparator,
    onChange = change,
    modifier = Modifier.padding(horizontal = 12.dp).then(flashed(positions)),
  )
  SettingsHint(stringResource(Res.string.settings_key_layout_hint))
}

private fun KeypadLayout.labels(slots: IntRange, clearKeyLabel: ClearKeyLabel, decimalSeparator: String) =
  slots.joinToString("  ") { slot ->
    when (this[slot]) {
      KeypadKey.CLEAR -> clearKeyLabel.code
      KeypadKey.BRACKETS -> "( )"
      KeypadKey.BACKSPACE -> "⌫"
      KeypadKey.FRACTIONAL -> if (decimalSeparator == Token.PERIOD) "." else ","
      KeypadKey.ZERO -> "0"
    }
  }

private enum class KeyLook {
  ACCENT,
  FILLED,
  LIGHT,
}

private class FixedKey(val row: Int, val column: Int, val button: KeypadButton, val look: KeyLook)

private val fixedKeys =
  listOf(
    FixedKey(0, 2, PercentKey, KeyLook.FILLED),
    FixedKey(0, 3, DivideKey, KeyLook.FILLED),
    FixedKey(1, 0, Key7, KeyLook.LIGHT),
    FixedKey(1, 1, Key8, KeyLook.LIGHT),
    FixedKey(1, 2, Key9, KeyLook.LIGHT),
    FixedKey(1, 3, MultiplyKey, KeyLook.FILLED),
    FixedKey(2, 0, Key4, KeyLook.LIGHT),
    FixedKey(2, 1, Key5, KeyLook.LIGHT),
    FixedKey(2, 2, Key6, KeyLook.LIGHT),
    FixedKey(2, 3, MinusKey, KeyLook.FILLED),
    FixedKey(3, 0, Key1, KeyLook.LIGHT),
    FixedKey(3, 1, Key2, KeyLook.LIGHT),
    FixedKey(3, 2, Key3, KeyLook.LIGHT),
    FixedKey(3, 3, PlusKey, KeyLook.FILLED),
    FixedKey(4, 3, EqualKey, KeyLook.ACCENT),
  )

/** Row and column of each slot of [KeypadLayout]. */
private val slotCells = listOf(0 to 0, 0 to 1, 4 to 0, 4 to 1, 4 to 2)

private const val ROWS = 5
private const val COLUMNS = 4
private const val KEY_HEIGHT_RATIO = 0.72f
private const val FIXED_KEY_ALPHA = 0.38f
private const val DRAGGED_KEY_SCALE = 1.1f

private val KeyShape: RoundedCornerShape
  @Composable get() = RoundedCornerShape(percent = if (LocalSquareKeys.current) 20 else 50)

private fun lookOf(key: KeypadKey, slot: Int): KeyLook =
  when {
    key == KeypadKey.CLEAR -> KeyLook.ACCENT
    KeypadLayout.isTopSlot(slot) -> KeyLook.FILLED
    else -> KeyLook.LIGHT
  }

private fun slotAt(position: Offset, size: IntSize): Int? {
  if (minOf(size.width, size.height) <= 0 || minOf(position.x, position.y) < 0f) return null
  val column = (position.x / (size.width.toFloat() / COLUMNS)).toInt()
  val row = (position.y / (size.height.toFloat() / ROWS)).toInt()
  return slotCells.indexOf(row to column).takeIf { it >= 0 }
}

private fun slotOrigin(slot: Int, size: IntSize): Offset {
  val (row, column) = slotCells[slot]
  return Offset(column * size.width.toFloat() / COLUMNS, row * size.height.toFloat() / ROWS)
}

@Composable
private fun KeypadLayoutEditor(
  layout: KeypadLayout,
  clearKeyLabel: ClearKeyLabel,
  decimalSeparator: String,
  onChange: (KeypadLayout) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.colorScheme
  val haptic = LocalHapticFeedback.current
  val currentLayout by rememberUpdatedState(layout)
  val currentOnChange by rememberUpdatedState(onChange)
  var selected by remember { mutableStateOf<Int?>(null) }
  var dragged by remember { mutableStateOf<Int?>(null) }
  var pointer by remember { mutableStateOf(Offset.Zero) }
  var grab by remember { mutableStateOf(Offset.Zero) }
  var keypadSize by remember { mutableStateOf(IntSize.Zero) }
  val target = dragged?.let { from -> slotAt(pointer, keypadSize)?.takeIf { it != from } }

  LaunchedEffect(layout) { selected = null }

  BoxWithConstraints(
    modifier
      .fillMaxWidth()
      .clip(SettingsCardShape)
      .background(colors.background)
      .border(1.dp, colors.outlineVariant, SettingsCardShape)
      .padding(8.dp)
  ) {
    val cellWidth = maxWidth / COLUMNS
    val cellHeight = cellWidth * KEY_HEIGHT_RATIO
    Box(
      Modifier.fillMaxWidth()
        .height(cellHeight * ROWS)
        .onSizeChanged { keypadSize = it }
        .pointerInput(Unit) {
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val slot = slotAt(down.position, size)
            // true for a tap, false when the finger moved away or something else took the touch,
            // null when it was held long enough to lift the key.
            val tapped =
              withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                var result: Boolean? = null
                while (result == null) {
                  val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                  result =
                    if (change == null) false
                    else if (change.changedToUp()) true
                    else if (
                      change.isConsumed ||
                        (change.position - down.position).getDistance() > viewConfiguration.touchSlop
                    )
                      false
                    else null
                }
                result == true
              }
            if (tapped == true) {
              val chosen = selected
              if (slot == null || chosen == slot) {
                selected = null
              } else if (chosen == null) {
                selected = slot
              } else {
                selected = null
                currentOnChange(currentLayout.swap(chosen, slot))
              }
            } else if (tapped == null && slot != null) {
              haptic.performHapticFeedback(HapticFeedbackType.LongPress)
              selected = null
              pointer = down.position
              grab = down.position - slotOrigin(slot, size)
              dragged = slot
              try {
                var tracking = true
                while (tracking) {
                  val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                  tracking = change != null && !change.changedToUpIgnoreConsumed()
                  if (change != null) {
                    change.consume()
                    pointer = change.position
                    val drop = if (tracking) null else slotAt(change.position, size)
                    if (drop != null && drop != slot) {
                      currentOnChange(currentLayout.swap(slot, drop))
                    }
                  }
                }
              } finally {
                dragged = null
              }
            }
          }
        }
    ) {
      fun place(row: Int, column: Int): Modifier =
        Modifier.absoluteOffset(cellWidth * column, cellHeight * row)
          .size(cellWidth, cellHeight)
          .padding(4.dp)

      fixedKeys.forEach { key ->
        PreviewKey(key.button.label, key.look, place(key.row, key.column).alpha(FIXED_KEY_ALPHA))
      }
      val marking = selected != null || dragged != null
      for (slot in KeypadLayout.SLOTS) {
        val (row, column) = slotCells[slot]
        val key = layout[slot]
        val ring =
          when {
            slot == selected || slot == target -> Modifier.border(3.dp, colors.primary, KeyShape)
            marking -> Modifier.border(1.dp, colors.outline, KeyShape)
            else -> Modifier
          }
        if (slot == dragged) {
          Box(place(row, column).border(2.dp, colors.outline, KeyShape))
        } else {
          PreviewKey(
            key.keypadButton(clearKeyLabel, decimalSeparator).label,
            lookOf(key, slot),
            place(row, column).then(ring),
          )
        }
      }
      dragged?.let { slot ->
        val key = layout[slot]
        val draggedShape = KeyShape
        PreviewKey(
          key.keypadButton(clearKeyLabel, decimalSeparator).label,
          lookOf(key, slot),
          Modifier.zIndex(1f)
            .absoluteOffset { (pointer - grab).round() }
            .size(cellWidth, cellHeight)
            .padding(4.dp)
            .graphicsLayer {
              scaleX = DRAGGED_KEY_SCALE
              scaleY = DRAGGED_KEY_SCALE
              shadowElevation = 8.dp.toPx()
              shape = draggedShape
              clip = true
            },
        )
      }
    }
  }
}

@Composable
private fun PreviewKey(label: KeyLabel, look: KeyLook, modifier: Modifier) {
  val colors = MaterialTheme.colorScheme
  val container =
    when (look) {
      KeyLook.ACCENT -> colors.primaryContainer
      KeyLook.FILLED -> colors.secondaryContainer
      KeyLook.LIGHT -> colors.surfaceContainerHigh
    }
  val content =
    when (look) {
      KeyLook.ACCENT -> colors.onPrimaryContainer
      KeyLook.FILLED -> colors.onSecondaryContainer
      KeyLook.LIGHT -> colors.onSurfaceVariant
    }
  Box(modifier.clip(KeyShape).background(container), contentAlignment = Alignment.Center) {
    KeyLabelContent(label, null, 1f, content)
  }
}
