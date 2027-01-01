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

package digital.boll.rechner.feature.glance.calculator

import androidx.compose.runtime.Composable
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.action.action
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.preview.ExperimentalGlancePreviewApi
import androidx.glance.preview.Preview
import digital.boll.rechner.core.common.ClearKeyLabel
import digital.boll.rechner.core.common.KeypadKey
import digital.boll.rechner.core.common.KeypadLayout
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.feature.glance.R
import digital.boll.rechner.feature.glance.common.IconButton
import digital.boll.rechner.feature.glance.common.RechnerGlanceTheme
import digital.boll.rechner.feature.glance.common.keyOperator
import digital.boll.rechner.feature.glance.common.keyText

@Composable
internal fun CalculatorKeyboard(
  modifier: GlanceModifier,
  addTokenAction: (String) -> Action,
  clearInputAction: () -> Action,
  addBracketAction: () -> Action,
  deleteTokenAction: () -> Action,
  equalAction: () -> Action,
  useDot: Boolean,
  keypadLayout: KeypadLayout,
  clearKeyLabel: ClearKeyLabel,
) =
  Column(modifier = modifier) {
    val rowModifier = GlanceModifier.fillMaxWidth()

    val movableKeys =
      MovableKeys(
        keypadLayout = keypadLayout,
        clearKeyLabel = clearKeyLabel,
        useDot = useDot,
        addTokenAction = addTokenAction,
        clearInputAction = clearInputAction,
        addBracketAction = addBracketAction,
        deleteTokenAction = deleteTokenAction,
      )

    KeyboardRow1(rowModifier = rowModifier, movableKeys = movableKeys, addTokenAction = addTokenAction)
    KeyboardRow2(rowModifier = rowModifier, addTokenAction = addTokenAction)
    KeyboardRow3(rowModifier = rowModifier, addTokenAction = addTokenAction)
    KeyboardRow4(rowModifier = rowModifier, addTokenAction = addTokenAction)
    KeyboardRow5(rowModifier = rowModifier, movableKeys = movableKeys, equalAction = equalAction)
  }

private class MovableKeys(
  val keypadLayout: KeypadLayout,
  val clearKeyLabel: ClearKeyLabel,
  val useDot: Boolean,
  val addTokenAction: (String) -> Action,
  val clearInputAction: () -> Action,
  val addBracketAction: () -> Action,
  val deleteTokenAction: () -> Action,
)

@Composable
private fun MovableKey(modifier: GlanceModifier, slot: Int, keys: MovableKeys) {
  val key = keys.keypadLayout[slot]
  val containerColor =
    when {
      key == KeypadKey.CLEAR -> RechnerGlanceTheme.colors.primaryContainer
      KeypadLayout.isTopSlot(slot) -> RechnerGlanceTheme.colors.secondaryContainer
      else -> RechnerGlanceTheme.colors.inverseOnSurface
    }
  val provider =
    when (key) {
      KeypadKey.CLEAR -> keyText(if (keys.clearKeyLabel == ClearKeyLabel.C) "C" else "AC")
      KeypadKey.BRACKETS -> keyText("( )")
      KeypadKey.BACKSPACE -> ImageProvider(R.drawable.backspace)
      KeypadKey.FRACTIONAL -> keyText(if (keys.useDot) "." else ",")
      KeypadKey.ZERO -> keyText("0")
    }
  val action =
    when (key) {
      KeypadKey.CLEAR -> keys.clearInputAction()
      KeypadKey.BRACKETS -> keys.addBracketAction()
      KeypadKey.BACKSPACE -> keys.deleteTokenAction()
      KeypadKey.FRACTIONAL -> keys.addTokenAction(Token.Digit.DOT)
      KeypadKey.ZERO -> keys.addTokenAction(Token.Digit.DIGIT_0)
    }
  IconButton(
    glanceModifier = modifier,
    containerColor = containerColor,
    provider = provider,
    onClick = action,
  )
}

@Composable
private fun KeyboardRow1(
  rowModifier: GlanceModifier,
  movableKeys: MovableKeys,
  addTokenAction: (String) -> Action,
) {
  Row(rowModifier) {
    val buttonModifier = GlanceModifier.defaultWeight()

    for (slot in KeypadLayout.TOP_SLOTS) MovableKey(buttonModifier, slot, movableKeys)
    IconButton(
      glanceModifier = buttonModifier,
      containerColor = RechnerGlanceTheme.colors.secondaryContainer,
      provider = keyOperator("%"),
      onClick = addTokenAction(Token.Operator.PERCENT),
    )
    IconButton(
      glanceModifier = buttonModifier,
      containerColor = RechnerGlanceTheme.colors.secondaryContainer,
      provider = keyOperator("÷"),
      onClick = addTokenAction(Token.Operator.DIVIDE),
    )
  }
}

@Composable
private fun KeyboardRow2(rowModifier: GlanceModifier, addTokenAction: (String) -> Action) {
  Row(rowModifier) {
    val buttonModifier = GlanceModifier.defaultWeight()

    IconButton(
      glanceModifier = buttonModifier,
      containerColor = RechnerGlanceTheme.colors.inverseOnSurface,
      provider = keyText("7"),
      onClick = addTokenAction(Token.Digit.DIGIT_7),
    )
    IconButton(
      glanceModifier = buttonModifier,
      containerColor = RechnerGlanceTheme.colors.inverseOnSurface,
      provider = keyText("8"),
      onClick = addTokenAction(Token.Digit.DIGIT_8),
    )
    IconButton(
      glanceModifier = buttonModifier,
      containerColor = RechnerGlanceTheme.colors.inverseOnSurface,
      provider = keyText("9"),
      onClick = addTokenAction(Token.Digit.DIGIT_9),
    )
    IconButton(
      glanceModifier = buttonModifier,
      containerColor = RechnerGlanceTheme.colors.secondaryContainer,
      provider = keyOperator("×"),
      onClick = addTokenAction(Token.Operator.MULTIPLY),
    )
  }
}

@Composable
private fun KeyboardRow3(rowModifier: GlanceModifier, addTokenAction: (String) -> Action) {
  Row(rowModifier) {
    val buttonModifier = GlanceModifier.defaultWeight()

    IconButton(
      glanceModifier = buttonModifier,
      containerColor = RechnerGlanceTheme.colors.inverseOnSurface,
      provider = keyText("4"),
      onClick = addTokenAction(Token.Digit.DIGIT_4),
    )
    IconButton(
      glanceModifier = buttonModifier,
      containerColor = RechnerGlanceTheme.colors.inverseOnSurface,
      provider = keyText("5"),
      onClick = addTokenAction(Token.Digit.DIGIT_5),
    )
    IconButton(
      glanceModifier = buttonModifier,
      containerColor = RechnerGlanceTheme.colors.inverseOnSurface,
      provider = keyText("6"),
      onClick = addTokenAction(Token.Digit.DIGIT_6),
    )
    IconButton(
      glanceModifier = buttonModifier,
      containerColor = RechnerGlanceTheme.colors.secondaryContainer,
      provider = keyOperator("−"),
      onClick = addTokenAction(Token.Operator.MINUS),
    )
  }
}

@Composable
private fun KeyboardRow4(rowModifier: GlanceModifier, addTokenAction: (String) -> Action) {
  Row(rowModifier) {
    val buttonModifier = GlanceModifier.defaultWeight()

    IconButton(
      glanceModifier = buttonModifier,
      containerColor = RechnerGlanceTheme.colors.inverseOnSurface,
      provider = keyText("1"),
      onClick = addTokenAction(Token.Digit.DIGIT_1),
    )
    IconButton(
      glanceModifier = buttonModifier,
      containerColor = RechnerGlanceTheme.colors.inverseOnSurface,
      provider = keyText("2"),
      onClick = addTokenAction(Token.Digit.DIGIT_2),
    )
    IconButton(
      glanceModifier = buttonModifier,
      containerColor = RechnerGlanceTheme.colors.inverseOnSurface,
      provider = keyText("3"),
      onClick = addTokenAction(Token.Digit.DIGIT_3),
    )
    IconButton(
      glanceModifier = buttonModifier,
      containerColor = RechnerGlanceTheme.colors.secondaryContainer,
      provider = keyOperator("+"),
      onClick = addTokenAction(Token.Operator.PLUS),
    )
  }
}

@Composable
private fun KeyboardRow5(
  rowModifier: GlanceModifier,
  movableKeys: MovableKeys,
  equalAction: () -> Action,
) {
  Row(rowModifier) {
    val buttonModifier = GlanceModifier.defaultWeight()

    for (slot in KeypadLayout.BOTTOM_SLOTS) MovableKey(buttonModifier, slot, movableKeys)
    IconButton(
      glanceModifier = buttonModifier,
      containerColor = RechnerGlanceTheme.colors.primaryContainer,
      provider = keyOperator("="),
      onClick = equalAction(),
    )
  }
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview
@Composable
private fun PreviewCalculatorKeyboard() {
  val emptyAction = action {}
  CalculatorKeyboard(
    modifier = GlanceModifier.fillMaxSize(),
    addTokenAction = { emptyAction },
    keypadLayout = KeypadLayout.Default,
    clearKeyLabel = ClearKeyLabel.Default,
    useDot = true,
    addBracketAction = { emptyAction },
    clearInputAction = { emptyAction },
    equalAction = { emptyAction },
    deleteTokenAction = { emptyAction },
  )
}
