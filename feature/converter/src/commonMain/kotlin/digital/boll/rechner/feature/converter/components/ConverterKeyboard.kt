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

package digital.boll.rechner.feature.converter.components

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import digital.boll.rechner.core.ui.KeyboardButtonToken
import digital.boll.rechner.core.ui.KeypadButton.Companion.BackspaceKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.DivideKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key0
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key1
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key2
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key3
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key4
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key5
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key6
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key7
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key8
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key9
import digital.boll.rechner.core.ui.KeypadButton.Companion.KeyA
import digital.boll.rechner.core.ui.KeypadButton.Companion.KeyB
import digital.boll.rechner.core.ui.KeypadButton.Companion.KeyC
import digital.boll.rechner.core.ui.KeypadButton.Companion.KeyD
import digital.boll.rechner.core.ui.KeypadButton.Companion.KeyE
import digital.boll.rechner.core.ui.KeypadButton.Companion.KeyF
import digital.boll.rechner.core.ui.KeypadButton.Companion.MinusKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.MultiplyKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.PlusKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.PowerKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.RootKey
import digital.boll.rechner.core.ui.KeypadButtonFilled
import digital.boll.rechner.core.ui.KeypadButtonLight
import digital.boll.rechner.core.ui.KeypadFlow
import digital.boll.rechner.core.ui.MovableKeypadButtons
import digital.boll.rechner.core.common.ClearKeyLabel
import digital.boll.rechner.core.common.KeypadLayout
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.designsystem.LocalWindowSize

@Composable
internal fun DefaultKeyboard(
  modifier: Modifier,
  onAddTokenClick: (String) -> Unit,
  onClearClick: () -> Unit,
  onDeleteClick: () -> Unit,
  onBracketsClick: () -> Unit,
  decimalSeparator: String,
  keypadLayout: KeypadLayout,
  clearKeyLabel: ClearKeyLabel,
) {
  val iconHeight: Float =
    if (LocalWindowSize.current.heightSizeClass < WindowHeightSizeClass.Medium)
      KeyboardButtonToken.ICON_HEIGHT_SHORT
    else KeyboardButtonToken.ICON_HEIGHT_TALL

  KeypadFlow(modifier = modifier, rows = 5, columns = 4) { width, height ->
    val bModifier = Modifier.fillMaxWidth(width).fillMaxHeight(height)

    MovableKeypadButtons(
      bModifier,
      KeypadLayout.TOP_SLOTS,
      keypadLayout,
      clearKeyLabel,
      decimalSeparator,
      iconHeight,
      onAddTokenClick,
      onBracketsClick,
      onDeleteClick,
      onClearClick,
    )
    KeypadButtonFilled(bModifier, PowerKey, iconHeight, onAddTokenClick)
    KeypadButtonFilled(bModifier, RootKey, iconHeight, onAddTokenClick)

    KeypadButtonLight(bModifier, Key7, iconHeight, onAddTokenClick)
    KeypadButtonLight(bModifier, Key8, iconHeight, onAddTokenClick)
    KeypadButtonLight(bModifier, Key9, iconHeight, onAddTokenClick)
    KeypadButtonFilled(bModifier, DivideKey, iconHeight, onAddTokenClick)

    KeypadButtonLight(bModifier, Key4, iconHeight, onAddTokenClick)
    KeypadButtonLight(bModifier, Key5, iconHeight, onAddTokenClick)
    KeypadButtonLight(bModifier, Key6, iconHeight, onAddTokenClick)
    KeypadButtonFilled(bModifier, MultiplyKey, iconHeight, onAddTokenClick)

    KeypadButtonLight(bModifier, Key1, iconHeight, onAddTokenClick)
    KeypadButtonLight(bModifier, Key2, iconHeight, onAddTokenClick)
    KeypadButtonLight(bModifier, Key3, iconHeight, onAddTokenClick)
    KeypadButtonFilled(bModifier, MinusKey, iconHeight, onAddTokenClick)

    MovableKeypadButtons(
      bModifier,
      KeypadLayout.BOTTOM_SLOTS,
      keypadLayout,
      clearKeyLabel,
      decimalSeparator,
      iconHeight,
      onAddTokenClick,
      onBracketsClick,
      onDeleteClick,
      onClearClick,
    )
    KeypadButtonFilled(bModifier, PlusKey, iconHeight, onAddTokenClick)
  }
}

@Composable
internal fun NumberBaseKeyboard(
  modifier: Modifier,
  onAddTokenClick: (String) -> Unit,
  onClearClick: () -> Unit,
  onDeleteClick: () -> Unit,
) {
  val iconHeight: Float =
    if (LocalWindowSize.current.heightSizeClass < WindowHeightSizeClass.Medium)
      KeyboardButtonToken.ICON_HEIGHT_SHORT
    else KeyboardButtonToken.ICON_HEIGHT_TALL

  KeypadFlow(modifier = modifier, rows = 6, columns = 3) { width, height ->
    val bModifier = Modifier.fillMaxWidth(width).fillMaxHeight(height)
    val wideButtonModifier = Modifier.fillMaxHeight(height).fillMaxWidth(width * 2)

    KeypadButtonFilled(bModifier, KeyA, iconHeight, onAddTokenClick)
    KeypadButtonFilled(bModifier, KeyB, iconHeight, onAddTokenClick)
    KeypadButtonFilled(bModifier, KeyC, iconHeight, onAddTokenClick)

    KeypadButtonFilled(bModifier, KeyD, iconHeight, onAddTokenClick)
    KeypadButtonFilled(bModifier, KeyE, iconHeight, onAddTokenClick)
    KeypadButtonFilled(bModifier, KeyF, iconHeight, onAddTokenClick)

    KeypadButtonLight(bModifier, Key7, iconHeight, onAddTokenClick)
    KeypadButtonLight(bModifier, Key8, iconHeight, onAddTokenClick)
    KeypadButtonLight(bModifier, Key9, iconHeight, onAddTokenClick)

    KeypadButtonLight(bModifier, Key4, iconHeight, onAddTokenClick)
    KeypadButtonLight(bModifier, Key5, iconHeight, onAddTokenClick)
    KeypadButtonLight(bModifier, Key6, iconHeight, onAddTokenClick)

    KeypadButtonLight(bModifier, Key1, iconHeight, onAddTokenClick)
    KeypadButtonLight(bModifier, Key2, iconHeight, onAddTokenClick)
    KeypadButtonLight(bModifier, Key3, iconHeight, onAddTokenClick)

    KeypadButtonLight(bModifier, Key0, iconHeight, onAddTokenClick)
    KeypadButtonLight(wideButtonModifier, BackspaceKey, iconHeight, onClearClick, onDeleteClick)
  }
}

@Preview
@Composable
private fun PreviewConverterKeyboard() {
  DefaultKeyboard(
    modifier = Modifier.fillMaxSize(),
    onAddTokenClick = {},
    onClearClick = {},
    onDeleteClick = {},
    onBracketsClick = {},
    decimalSeparator = Token.PERIOD,
    keypadLayout = KeypadLayout.Default,
    clearKeyLabel = ClearKeyLabel.Default,
  )
}

@Preview
@Composable
private fun PreviewConverterKeyboardNumberBase() {
  NumberBaseKeyboard(
    modifier = Modifier.fillMaxSize(),
    onAddTokenClick = {},
    onClearClick = {},
    onDeleteClick = {},
  )
}
