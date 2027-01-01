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

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import digital.boll.rechner.core.common.ClearKeyLabel
import digital.boll.rechner.core.common.KeypadKey
import digital.boll.rechner.core.common.KeypadLayout
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.ui.KeypadButton.Companion.BackspaceKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.BracketsKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.ClearCKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.ClearKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.CommaKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.DotKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key0
import org.jetbrains.compose.resources.stringResource

fun KeypadKey.keypadButton(clearKeyLabel: ClearKeyLabel, decimalSeparator: String): KeypadButton =
  when (this) {
    KeypadKey.CLEAR -> if (clearKeyLabel == ClearKeyLabel.C) ClearCKey else ClearKey
    KeypadKey.BRACKETS -> BracketsKey
    KeypadKey.BACKSPACE -> BackspaceKey
    KeypadKey.FRACTIONAL -> if (decimalSeparator == Token.PERIOD) DotKey else CommaKey
    KeypadKey.ZERO -> Key0
  }

@Composable
fun MovableKeypadButtons(
  modifier: Modifier,
  slots: IntRange,
  keypadLayout: KeypadLayout,
  clearKeyLabel: ClearKeyLabel,
  decimalSeparator: String,
  height: Float,
  onAddTokenClick: (String) -> Unit,
  onBracketsClick: () -> Unit,
  onDeleteClick: () -> Unit,
  onClearClick: () -> Unit,
) {
  for (slot in slots) {
    val key = keypadLayout[slot]
    val button = key.keypadButton(clearKeyLabel, decimalSeparator)
    val description = button.description?.let { stringResource(it) }
    val onClick: () -> Unit =
      when (key) {
        KeypadKey.CLEAR -> onClearClick
        KeypadKey.BRACKETS -> onBracketsClick
        KeypadKey.BACKSPACE -> onDeleteClick
        KeypadKey.FRACTIONAL -> {
          { onAddTokenClick(Token.Digit.DOT) }
        }
        KeypadKey.ZERO -> {
          { onAddTokenClick(Token.Digit.DIGIT_0) }
        }
      }
    val onLongClick: (() -> Unit)? = if (key == KeypadKey.BACKSPACE) onClearClick else null
    when {
      key == KeypadKey.CLEAR ->
        KeyboardButtonAccent(modifier, button.label, description, height, onLongClick, onClick)
      KeypadLayout.isTopSlot(slot) ->
        KeyboardButtonFilled(modifier, button.label, description, height, onLongClick, onClick)
      else -> KeyboardButtonLight(modifier, button.label, description, height, onLongClick, onClick)
    }
  }
}
