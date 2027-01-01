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

package digital.boll.rechner.feature.calculator.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import digital.boll.rechner.core.common.ClearKeyLabel
import digital.boll.rechner.core.common.KeypadLayout
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.designsystem.ExpressivePreview
import digital.boll.rechner.core.designsystem.LocalWindowSize
import digital.boll.rechner.core.designsystem.icons.symbols.KeyboardArrowUp
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.ui.ColumnWithConstraints
import digital.boll.rechner.core.ui.KeyboardButtonToken
import digital.boll.rechner.core.ui.KeypadButton
import digital.boll.rechner.core.ui.KeypadButton.Companion.AcTanKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.AngleDegKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.AngleRadKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.ArCosKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.ArSinKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.CosKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.DivideKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.EqualKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.EulerKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.ExKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.FactorialKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.InvKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key1
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key2
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key3
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key4
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key5
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key6
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key7
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key8
import digital.boll.rechner.core.ui.KeypadButton.Companion.Key9
import digital.boll.rechner.core.ui.KeypadButton.Companion.LnKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.LogKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.MinusKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.ModuloKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.MultiplyKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.PercentKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.PiKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.PlusKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.Power10Key
import digital.boll.rechner.core.ui.KeypadButton.Companion.PowerKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.RootKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.SinKey
import digital.boll.rechner.core.ui.KeypadButton.Companion.TanKey
import digital.boll.rechner.core.ui.KeypadButtonFilled
import digital.boll.rechner.core.ui.KeypadButtonFilledPrimary
import digital.boll.rechner.core.ui.KeypadButtonLight
import digital.boll.rechner.core.ui.KeypadButtonTransparent
import digital.boll.rechner.core.ui.KeypadFlow
import digital.boll.rechner.core.ui.Labelled
import digital.boll.rechner.core.ui.MovableKeypadButtons
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.common_expand_less_description
import rechner.core.common.generated.resources.common_expand_more_description

@Composable
internal fun CalculatorKeyboard(
  modifier: Modifier,
  onAddTokenClick: (String) -> Unit,
  onBracketsClick: () -> Unit,
  onDeleteClick: () -> Unit,
  onClearClick: () -> Unit,
  onEqualClick: () -> Unit,
  radianMode: Boolean,
  onRadianModeClick: (Boolean) -> Unit,
  additionalButtons: Boolean,
  onAdditionalButtonsClick: (Boolean) -> Unit,
  inverseMode: Boolean,
  onInverseModeClick: (Boolean) -> Unit,
  keypadLayout: KeypadLayout,
  clearKeyLabel: ClearKeyLabel,
  decimalSeparator: String,
) {
  if (LocalWindowSize.current.heightSizeClass < WindowHeightSizeClass.Medium) {
    CompactKeyboard(
      modifier = modifier,
      onAddTokenClick = onAddTokenClick,
      onBracketsClick = onBracketsClick,
      onDeleteClick = onDeleteClick,
      onClearClick = onClearClick,
      onEqualClick = onEqualClick,
      radianMode = radianMode,
      onRadianModeClick = onRadianModeClick,
      inverseMode = inverseMode,
      onInverseModeClick = onInverseModeClick,
      keypadLayout = keypadLayout,
      clearKeyLabel = clearKeyLabel,
      decimalSeparator = decimalSeparator,
    )
  } else {
    ExpandedKeyboard(
      modifier = modifier,
      onAddTokenClick = onAddTokenClick,
      onBracketsClick = onBracketsClick,
      onDeleteClick = onDeleteClick,
      onClearClick = onClearClick,
      onEqualClick = onEqualClick,
      radianMode = radianMode,
      onRadianModeClick = onRadianModeClick,
      additionalButtons = additionalButtons,
      onAdditionalButtonsClick = onAdditionalButtonsClick,
      inverseMode = inverseMode,
      onInverseModeClick = onInverseModeClick,
      keypadLayout = keypadLayout,
      clearKeyLabel = clearKeyLabel,
      decimalSeparator = decimalSeparator,
    )
  }
}

@Composable
private fun ExpandedKeyboard(
  modifier: Modifier,
  onAddTokenClick: (String) -> Unit,
  onBracketsClick: () -> Unit,
  onDeleteClick: () -> Unit,
  onClearClick: () -> Unit,
  onEqualClick: () -> Unit,
  radianMode: Boolean,
  onRadianModeClick: (Boolean) -> Unit,
  additionalButtons: Boolean,
  onAdditionalButtonsClick: (Boolean) -> Unit,
  inverseMode: Boolean,
  onInverseModeClick: (Boolean) -> Unit,
  keypadLayout: KeypadLayout,
  clearKeyLabel: ClearKeyLabel,
  decimalSeparator: String,
) {
  ColumnWithConstraints(modifier = modifier) { constraints ->
    val spacerHeight = constraints.maxHeight * SPACER_HEIGHT_FACTOR
    val additionalButtonHeight = constraints.maxHeight * EXPANDED_ADDITIONAL_BUTTON_HEIGHT_FACTOR

    Spacer(modifier = Modifier.height(spacerHeight))

    ExpandedAdditionalKeyboard(
      expanded = additionalButtons,
      inverseMode = inverseMode,
      radianMode = radianMode,
      onRadianModeClick = onRadianModeClick,
      onInverseModeClick = onInverseModeClick,
      additionalButtonHeight = additionalButtonHeight,
      onAddTokenClick = onAddTokenClick,
      onAdditionalButtonsClick = onAdditionalButtonsClick,
    )

    Spacer(modifier = Modifier.height(spacerHeight))

    KeypadFlow(modifier = Modifier.weight(1f).fillMaxSize(), rows = 5, columns = 4) { width, height
      ->
      val buttonModifier = Modifier.fillMaxWidth(width).fillMaxHeight(height)
      val iconHeight = KeyboardButtonToken.ICON_HEIGHT_TALL

      MovableKeypadButtons(
        buttonModifier,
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
      KeypadButtonFilled(buttonModifier, PercentKey, iconHeight, onAddTokenClick)
      KeypadButtonFilled(buttonModifier, DivideKey, iconHeight, onAddTokenClick)

      KeypadButtonLight(buttonModifier, Key7, iconHeight, onAddTokenClick)
      KeypadButtonLight(buttonModifier, Key8, iconHeight, onAddTokenClick)
      KeypadButtonLight(buttonModifier, Key9, iconHeight, onAddTokenClick)
      KeypadButtonFilled(buttonModifier, MultiplyKey, iconHeight, onAddTokenClick)

      KeypadButtonLight(buttonModifier, Key4, iconHeight, onAddTokenClick)
      KeypadButtonLight(buttonModifier, Key5, iconHeight, onAddTokenClick)
      KeypadButtonLight(buttonModifier, Key6, iconHeight, onAddTokenClick)
      KeypadButtonFilled(buttonModifier, MinusKey, iconHeight, onAddTokenClick)

      KeypadButtonLight(buttonModifier, Key1, iconHeight, onAddTokenClick)
      KeypadButtonLight(buttonModifier, Key2, iconHeight, onAddTokenClick)
      KeypadButtonLight(buttonModifier, Key3, iconHeight, onAddTokenClick)
      KeypadButtonFilled(buttonModifier, PlusKey, iconHeight, onAddTokenClick)

      MovableKeypadButtons(
        buttonModifier,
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
      KeypadButtonFilledPrimary(buttonModifier, EqualKey, iconHeight, onEqualClick)
    }

    Spacer(modifier = Modifier.height(spacerHeight))
  }
}

@Composable
private fun ExpandedAdditionalKeyboard(
  expanded: Boolean,
  inverseMode: Boolean,
  radianMode: Boolean,
  onRadianModeClick: (Boolean) -> Unit,
  onInverseModeClick: (Boolean) -> Unit,
  additionalButtonHeight: Dp,
  onAddTokenClick: (String) -> Unit,
  onAdditionalButtonsClick: (Boolean) -> Unit,
) {
  Crossfade(
    targetState = inverseMode,
    modifier = Modifier.animateContentSize(),
    label = "Additional keyboard state changes",
  ) { isInverse ->
    val iconHeight = KeyboardButtonToken.ICON_HEIGHT_TALL_SECONDARY
    val rows = if (expanded) EXPANDED_ADDITIONAL_ROWS_COUNT else 1
    val angleKey = if (radianMode) AngleRadKey else AngleDegKey

    if (isInverse) {
      Row {
        KeypadFlow(
          modifier = Modifier.height(additionalButtonHeight * rows).fillMaxWidth().weight(1f),
          rows = rows,
          columns = 4,
        ) { width, height ->
          val bModifier = Modifier.fillMaxWidth(width).fillMaxHeight(height)

          KeypadButtonTransparent(bModifier, ModuloKey, iconHeight, onAddTokenClick)
          KeypadButtonTransparent(bModifier, PiKey, iconHeight, onAddTokenClick)
          KeypadButtonTransparent(bModifier, PowerKey, iconHeight, onAddTokenClick)
          KeypadButtonTransparent(bModifier, FactorialKey, iconHeight, onAddTokenClick)

          if (expanded) {
            KeypadButtonTransparent(bModifier, angleKey, iconHeight) {
              onRadianModeClick(!radianMode)
            }
            KeypadButtonTransparent(bModifier, ArSinKey, iconHeight, onAddTokenClick)
            KeypadButtonTransparent(bModifier, ArCosKey, iconHeight, onAddTokenClick)
            KeypadButtonTransparent(bModifier, AcTanKey, iconHeight, onAddTokenClick)

            KeypadButtonTransparent(bModifier, InvKey, iconHeight) {
              onInverseModeClick(!inverseMode)
            }
            KeypadButtonTransparent(bModifier, EulerKey, iconHeight, onAddTokenClick)
            KeypadButtonTransparent(bModifier, ExKey, iconHeight, onAddTokenClick)
            KeypadButtonTransparent(bModifier, Power10Key, iconHeight, onAddTokenClick)
          }
        }

        ToggleExpandedAdditionalKeysButton(
          modifier = Modifier.size(additionalButtonHeight),
          expanded = expanded,
          onClick = onAdditionalButtonsClick,
        )
      }
    } else {
      Row {
        KeypadFlow(
          modifier = Modifier.height(additionalButtonHeight * rows).fillMaxWidth().weight(1f),
          rows = rows,
          columns = 4,
        ) { width, height ->
          val bModifier = Modifier.fillMaxWidth(width).fillMaxHeight(height)

          KeypadButtonTransparent(bModifier, RootKey, iconHeight, onAddTokenClick)
          KeypadButtonTransparent(bModifier, PiKey, iconHeight, onAddTokenClick)
          KeypadButtonTransparent(bModifier, PowerKey, iconHeight, onAddTokenClick)
          KeypadButtonTransparent(bModifier, FactorialKey, iconHeight, onAddTokenClick)

          if (expanded) {
            KeypadButtonTransparent(bModifier, angleKey, iconHeight) {
              onRadianModeClick(!radianMode)
            }
            KeypadButtonTransparent(bModifier, SinKey, iconHeight, onAddTokenClick)
            KeypadButtonTransparent(bModifier, CosKey, iconHeight, onAddTokenClick)
            KeypadButtonTransparent(bModifier, TanKey, iconHeight, onAddTokenClick)

            KeypadButtonTransparent(bModifier, InvKey, iconHeight) {
              onInverseModeClick(!inverseMode)
            }
            KeypadButtonTransparent(bModifier, EulerKey, iconHeight, onAddTokenClick)
            KeypadButtonTransparent(bModifier, LnKey, iconHeight, onAddTokenClick)
            KeypadButtonTransparent(bModifier, LogKey, iconHeight, onAddTokenClick)
          }
        }

        ToggleExpandedAdditionalKeysButton(
          modifier = Modifier.size(additionalButtonHeight),
          expanded = expanded,
          onClick = onAdditionalButtonsClick,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ToggleExpandedAdditionalKeysButton(
  modifier: Modifier,
  expanded: Boolean,
  onClick: (Boolean) -> Unit,
) {
  val expandRotation: Float by
    animateFloatAsState(
      targetValue = if (expanded) 0f else 180f,
      animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
      label = "Rotate on expand",
    )
  val label =
    stringResource(
      if (expanded) Res.string.common_expand_less_description
      else Res.string.common_expand_more_description
    )
  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    Labelled(label) {
      IconButton(
        onClick = { onClick(!expanded) },
        colors =
          IconButtonDefaults.iconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
          ),
        shapes = IconButtonDefaults.shapes(),
        modifier =
          Modifier.size(
            IconButtonDefaults.smallContainerSize(IconButtonDefaults.IconButtonWidthOption.Uniform)
          ),
      ) {
        Icon(
          imageVector = Symbols.KeyboardArrowUp,
          contentDescription = label,
          modifier = Modifier.rotate(expandRotation).size(IconButtonDefaults.mediumIconSize),
        )
      }
    }
  }
}

@Composable
private fun CompactKeyboard(
  modifier: Modifier,
  onAddTokenClick: (String) -> Unit,
  onBracketsClick: () -> Unit,
  onDeleteClick: () -> Unit,
  onClearClick: () -> Unit,
  onEqualClick: () -> Unit,
  radianMode: Boolean,
  onRadianModeClick: (Boolean) -> Unit,
  inverseMode: Boolean,
  onInverseModeClick: (Boolean) -> Unit,
  keypadLayout: KeypadLayout,
  clearKeyLabel: ClearKeyLabel,
  decimalSeparator: String,
) {
  Crossfade(targetState = inverseMode, label = "Inverse switch", modifier = modifier) { inverse ->
    val angleKey = if (radianMode) AngleRadKey else AngleDegKey
    if (inverse) {
      CompactKeyboardInverse(
        modifier = Modifier.fillMaxSize(),
        onAddTokenClick = onAddTokenClick,
        onBracketsClick = onBracketsClick,
        onDeleteClick = onDeleteClick,
        onClearClick = onClearClick,
        onEqualClick = onEqualClick,
        radianMode = radianMode,
        onRadianModeClick = onRadianModeClick,
        inverseMode = inverseMode,
        onInverseModeClick = onInverseModeClick,
        keypadLayout = keypadLayout,
        clearKeyLabel = clearKeyLabel,
        decimalSeparator = decimalSeparator,
        angleKey = angleKey,
      )
    } else {
      CompactKeyboardDefault(
        modifier = Modifier.fillMaxSize(),
        onAddTokenClick = onAddTokenClick,
        onBracketsClick = onBracketsClick,
        onDeleteClick = onDeleteClick,
        onClearClick = onClearClick,
        onEqualClick = onEqualClick,
        radianMode = radianMode,
        onRadianModeClick = onRadianModeClick,
        inverseMode = inverseMode,
        onInverseModeClick = onInverseModeClick,
        keypadLayout = keypadLayout,
        clearKeyLabel = clearKeyLabel,
        decimalSeparator = decimalSeparator,
        angleKey = angleKey,
      )
    }
  }
}

@Composable
private fun CompactKeyboardInverse(
  modifier: Modifier,
  onAddTokenClick: (String) -> Unit,
  onBracketsClick: () -> Unit,
  onDeleteClick: () -> Unit,
  onClearClick: () -> Unit,
  onEqualClick: () -> Unit,
  radianMode: Boolean,
  onRadianModeClick: (Boolean) -> Unit,
  inverseMode: Boolean,
  onInverseModeClick: (Boolean) -> Unit,
  keypadLayout: KeypadLayout,
  clearKeyLabel: ClearKeyLabel,
  decimalSeparator: String,
  angleKey: KeypadButton.KeypadButtonSimple,
) {
  KeypadFlow(modifier = modifier, rows = 4, columns = 8) { width, height ->
    val iconHeight = KeyboardButtonToken.ICON_HEIGHT_SHORT
    val iconHeightSecondary = KeyboardButtonToken.ICON_HEIGHT_SHORT_SECONDARY
    val buttonModifier = Modifier.fillMaxWidth(width).fillMaxHeight(height)

    KeypadButtonTransparent(buttonModifier, angleKey, iconHeightSecondary) {
      onRadianModeClick(!radianMode)
    }
    KeypadButtonTransparent(buttonModifier, ModuloKey, iconHeightSecondary, onAddTokenClick)
    KeypadButtonTransparent(buttonModifier, PiKey, iconHeightSecondary, onAddTokenClick)
    KeypadButtonLight(buttonModifier, Key7, iconHeight, onAddTokenClick)
    KeypadButtonLight(buttonModifier, Key8, iconHeight, onAddTokenClick)
    KeypadButtonLight(buttonModifier, Key9, iconHeight, onAddTokenClick)
    MovableKeypadButtons(
      buttonModifier,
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

    KeypadButtonTransparent(buttonModifier, InvKey, iconHeightSecondary) {
      onInverseModeClick(!inverseMode)
    }
    KeypadButtonTransparent(buttonModifier, PowerKey, iconHeightSecondary, onAddTokenClick)
    KeypadButtonTransparent(buttonModifier, FactorialKey, iconHeightSecondary, onAddTokenClick)
    KeypadButtonLight(buttonModifier, Key4, iconHeight, onAddTokenClick)
    KeypadButtonLight(buttonModifier, Key5, iconHeight, onAddTokenClick)
    KeypadButtonLight(buttonModifier, Key6, iconHeight, onAddTokenClick)
    KeypadButtonFilled(buttonModifier, MultiplyKey, iconHeight, onAddTokenClick)
    KeypadButtonFilled(buttonModifier, DivideKey, iconHeight, onAddTokenClick)

    KeypadButtonTransparent(buttonModifier, ArSinKey, iconHeightSecondary, onAddTokenClick)
    KeypadButtonTransparent(buttonModifier, ArCosKey, iconHeightSecondary, onAddTokenClick)
    KeypadButtonTransparent(buttonModifier, AcTanKey, iconHeightSecondary, onAddTokenClick)
    KeypadButtonLight(buttonModifier, Key1, iconHeight, onAddTokenClick)
    KeypadButtonLight(buttonModifier, Key2, iconHeight, onAddTokenClick)
    KeypadButtonLight(buttonModifier, Key3, iconHeight, onAddTokenClick)
    KeypadButtonFilled(buttonModifier, MinusKey, iconHeight, onAddTokenClick)
    KeypadButtonFilled(buttonModifier, PercentKey, iconHeight, onAddTokenClick)

    KeypadButtonTransparent(buttonModifier, EulerKey, iconHeightSecondary, onAddTokenClick)
    KeypadButtonTransparent(buttonModifier, ExKey, iconHeightSecondary, onAddTokenClick)
    KeypadButtonTransparent(buttonModifier, Power10Key, iconHeightSecondary, onAddTokenClick)
    MovableKeypadButtons(
      buttonModifier,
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
    KeypadButtonFilled(buttonModifier, PlusKey, iconHeight, onAddTokenClick)
    KeypadButtonFilledPrimary(buttonModifier, EqualKey, iconHeight, onEqualClick)
  }
}

@Composable
private fun CompactKeyboardDefault(
  modifier: Modifier,
  onAddTokenClick: (String) -> Unit,
  onBracketsClick: () -> Unit,
  onDeleteClick: () -> Unit,
  onClearClick: () -> Unit,
  onEqualClick: () -> Unit,
  radianMode: Boolean,
  onRadianModeClick: (Boolean) -> Unit,
  inverseMode: Boolean,
  onInverseModeClick: (Boolean) -> Unit,
  keypadLayout: KeypadLayout,
  clearKeyLabel: ClearKeyLabel,
  decimalSeparator: String,
  angleKey: KeypadButton.KeypadButtonSimple,
) {
  KeypadFlow(modifier = modifier, rows = 4, columns = 8) { width, height ->
    val iconHeight = KeyboardButtonToken.ICON_HEIGHT_SHORT
    val iconHeightSecondary = KeyboardButtonToken.ICON_HEIGHT_SHORT_SECONDARY
    val buttonModifier = Modifier.fillMaxWidth(width).fillMaxHeight(height)

    KeypadButtonTransparent(buttonModifier, angleKey, iconHeightSecondary) {
      onRadianModeClick(!radianMode)
    }
    KeypadButtonTransparent(buttonModifier, RootKey, iconHeightSecondary, onAddTokenClick)
    KeypadButtonTransparent(buttonModifier, PiKey, iconHeightSecondary, onAddTokenClick)
    KeypadButtonLight(buttonModifier, Key7, iconHeight, onAddTokenClick)
    KeypadButtonLight(buttonModifier, Key8, iconHeight, onAddTokenClick)
    KeypadButtonLight(buttonModifier, Key9, iconHeight, onAddTokenClick)
    MovableKeypadButtons(
      buttonModifier,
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

    KeypadButtonTransparent(buttonModifier, InvKey, iconHeightSecondary) {
      onInverseModeClick(!inverseMode)
    }
    KeypadButtonTransparent(buttonModifier, PowerKey, iconHeightSecondary, onAddTokenClick)
    KeypadButtonTransparent(buttonModifier, FactorialKey, iconHeightSecondary, onAddTokenClick)
    KeypadButtonLight(buttonModifier, Key4, iconHeight, onAddTokenClick)
    KeypadButtonLight(buttonModifier, Key5, iconHeight, onAddTokenClick)
    KeypadButtonLight(buttonModifier, Key6, iconHeight, onAddTokenClick)
    KeypadButtonFilled(buttonModifier, MultiplyKey, iconHeight, onAddTokenClick)
    KeypadButtonFilled(buttonModifier, DivideKey, iconHeight, onAddTokenClick)

    KeypadButtonTransparent(buttonModifier, SinKey, iconHeightSecondary, onAddTokenClick)
    KeypadButtonTransparent(buttonModifier, CosKey, iconHeightSecondary, onAddTokenClick)
    KeypadButtonTransparent(buttonModifier, TanKey, iconHeightSecondary, onAddTokenClick)
    KeypadButtonLight(buttonModifier, Key1, iconHeight, onAddTokenClick)
    KeypadButtonLight(buttonModifier, Key2, iconHeight, onAddTokenClick)
    KeypadButtonLight(buttonModifier, Key3, iconHeight, onAddTokenClick)
    KeypadButtonFilled(buttonModifier, MinusKey, iconHeight, onAddTokenClick)
    KeypadButtonFilled(buttonModifier, PercentKey, iconHeight, onAddTokenClick)

    KeypadButtonTransparent(buttonModifier, EulerKey, iconHeightSecondary, onAddTokenClick)
    KeypadButtonTransparent(buttonModifier, LnKey, iconHeightSecondary, onAddTokenClick)
    KeypadButtonTransparent(buttonModifier, LogKey, iconHeightSecondary, onAddTokenClick)
    MovableKeypadButtons(
      buttonModifier,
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
    KeypadButtonFilled(buttonModifier, PlusKey, iconHeight, onAddTokenClick)
    KeypadButtonFilledPrimary(buttonModifier, EqualKey, iconHeight, onEqualClick)
  }
}

private const val SPACER_HEIGHT_FACTOR = 0.025f
private const val EXPANDED_ADDITIONAL_BUTTON_HEIGHT_FACTOR = 0.09f
private const val EXPANDED_ADDITIONAL_ROWS_COUNT = 3

@Preview(
  device = "spec:width=400dp,height=600dp,dpi=440",
  showSystemUi = false,
  showBackground = false,
)
@Composable
private fun PreviewExpandedKeyboard() = ExpressivePreview {
  var additionalButtons by remember { mutableStateOf(false) }
  ExpandedKeyboard(
    modifier = Modifier.fillMaxHeight(),
    onAddTokenClick = {},
    onBracketsClick = {},
    onDeleteClick = {},
    onClearClick = {},
    onEqualClick = {},
    radianMode = true,
    onRadianModeClick = {},
    additionalButtons = additionalButtons,
    onAdditionalButtonsClick = { additionalButtons = it },
    inverseMode = false,
    onInverseModeClick = {},
    keypadLayout = KeypadLayout.Default,
    clearKeyLabel = ClearKeyLabel.Default,
    decimalSeparator = Token.PERIOD,
  )
}

@Preview(
  device = "spec:width=600dp,height=300dp,dpi=440",
  showSystemUi = false,
  showBackground = false,
)
@Composable
private fun PreviewCompactKeyboard() = ExpressivePreview {
  var inverseMode by remember { mutableStateOf(false) }
  CompactKeyboard(
    modifier = Modifier.fillMaxHeight(),
    onAddTokenClick = {},
    onBracketsClick = {},
    onDeleteClick = {},
    onClearClick = {},
    onEqualClick = {},
    radianMode = true,
    onRadianModeClick = {},
    inverseMode = inverseMode,
    onInverseModeClick = { inverseMode = it },
    keypadLayout = KeypadLayout.Default,
    clearKeyLabel = ClearKeyLabel.Default,
    decimalSeparator = Token.PERIOD,
  )
}
