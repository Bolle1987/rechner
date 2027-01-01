/*
 * Unitto is a calculator for Android
 * Copyright (c) 2023-2026 Elshan Agaev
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

package digital.boll.rechner.core.ui.textfield

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.then
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.designsystem.theme.NumberTypography
import digital.boll.rechner.core.ui.autosize.AutoSizeTextStyleBox
import kotlinx.coroutines.awaitCancellation

@Composable
fun ExpressionTextField(
  modifier: Modifier,
  state: TextFieldState,
  minRatio: Float = 1f,
  minTextSize: Dp = Dp.Unspecified,
  textColor: Color,
  formatterSymbols: FormatterSymbols,
  readOnly: Boolean = false,
  placeholder: String = "",
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  onKeyboardAction: KeyboardActionHandler? = null,
  additionalTransformation: InputTransformation = InputTransformation,
  scrollState: ScrollState = rememberScrollState(),
  onAddTokens: (String) -> Unit = state::addTokens,
) {
  val systemClipboard = LocalClipboard.current
  val clipboardManager =
    remember(formatterSymbols) { ExpressionClipboardManager(formatterSymbols, systemClipboard) }

  val inputTransformation =
    remember(formatterSymbols, additionalTransformation) {
      ExpressionInputTransformation(formatterSymbols).then(additionalTransformation)
    }

  CompositionLocalProvider(LocalClipboard provides clipboardManager) {
    val displayedText =
      remember(state.text, formatterSymbols) {
        AnnotatedString(state.text.toString().formatExpression(formatterSymbols))
      }

    AutoSizeTextField(
      state = state,
      modifier =
        modifier.onPreviewKeyEvent { event ->
          val isPower = !readOnly && event.type == KeyEventType.KeyDown && event.utf16CodePoint == DEAD_CIRCUMFLEX
          if (isPower) onAddTokens(Token.Operator.POWER)
          isPower
        },
      readOnly = readOnly,
      inputTransformation = inputTransformation,
      textStyle = NumberTypography.displayLarge.copy(textColor),
      cursorBrush = SolidColor(textColor),
      outputTransformation = ExpressionOutputTransformation(formatterSymbols),
      minRatio = minRatio,
      minTextSize = minTextSize,
      placeholder = placeholder,
      displayedText = displayedText,
      scrollState = scrollState,
      keyboardOptions = keyboardOptions,
      onKeyboardAction = onKeyboardAction,
    )
  }
}

@Composable
fun NumberBaseTextField(
  modifier: Modifier,
  state: TextFieldState,
  minRatio: Float = 1f,
  minTextSize: Dp = Dp.Unspecified,
  textColor: Color,
  readOnly: Boolean = false,
  placeholder: String = "",
) {
  AutoSizeTextField(
    state = state,
    modifier = modifier,
    readOnly = readOnly,
    inputTransformation = NumberBaseInputTransformation,
    outputTransformation = NumberBaseOutputTransformation,
    textStyle = NumberTypography.displayLarge.copy(textColor),
    cursorBrush = SolidColor(textColor),
    minRatio = minRatio,
    minTextSize = minTextSize,
    placeholder = placeholder,
  )
}

@Composable
fun SimpleTextField(
  modifier: Modifier,
  state: TextFieldState,
  minRatio: Float = 1f,
  minTextSize: Dp = Dp.Unspecified,
  textColor: Color,
  readOnly: Boolean = false,
  placeholder: String = "",
) {
  AutoSizeTextField(
    state = state,
    modifier = modifier,
    readOnly = readOnly,
    textStyle = NumberTypography.displayLarge.copy(textColor),
    cursorBrush = SolidColor(textColor),
    minRatio = minRatio,
    minTextSize = minTextSize,
    placeholder = placeholder,
  )
}

/**
 * BasicTextField that adapts font size to fit its container.
 *
 * @param placeholder Placeholder text, shown when [TextFieldState.text] is empty.
 * @see [BasicTextField]
 * @see [AutoSizeTextStyleBox]
 * @author https://gist.github.com/inidamleader/b594d35362ebcf3cedf81055df519300
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun AutoSizeTextField(
  state: TextFieldState,
  modifier: Modifier,
  readOnly: Boolean,
  inputTransformation: InputTransformation? = null,
  textStyle: TextStyle,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  onKeyboardAction: KeyboardActionHandler? = null,
  cursorBrush: Brush,
  outputTransformation: OutputTransformation? = null,
  minRatio: Float,
  minTextSize: Dp,
  placeholder: String,
  scrollState: ScrollState = rememberScrollState(),
  displayedText: AnnotatedString = remember(state.text) { AnnotatedString(state.text.toString()) },
) =
  AutoSizeTextStyleBox(
    modifier = modifier,
    text = displayedText,
    maxTextSize = TextUnit.Unspecified,
    lineLimits = TextFieldLineLimits.SingleLine,
    softWrap = false,
    style = textStyle,
    minRatio = minRatio,
    minTextSize = minTextSize,
    alignment = Alignment.BottomEnd,
  ) {
    InterceptPlatformTextInput(
      interceptor = { _, _ -> awaitCancellation() }
    ) {
      val currentTextToolbar = LocalTextToolbar.current
      val style = LocalTextStyle.current
      val focusRequester = remember { FocusRequester() }

      // Request focus so text field can scroll on user input
      LaunchedEffect(state.text, readOnly) {
        if (readOnly) return@LaunchedEffect
        focusRequester.requestFocus()
      }

      BasicTextField(
        scrollState = scrollState,
        state = state,
        modifier =
          Modifier.fillMaxWidth()
            .clickable(
              interactionSource = null,
              indication = null,
              onClick = {
                currentTextToolbar.hide()
                focusRequester.requestFocus()
                state.edit { selection = TextRange.Zero }
                currentTextToolbar.showMenu(Rect(Offset.Zero, 0f))
              },
            )
            .focusRequester(focusRequester),
        readOnly = readOnly,
        inputTransformation = inputTransformation,
        textStyle = style,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction,
        lineLimits = TextFieldLineLimits.SingleLine,
        cursorBrush = cursorBrush,
        outputTransformation = outputTransformation,
        decorator = { innerTextField ->
          if (state.text.isEmpty() and placeholder.isNotEmpty()) {
            Text(
              text = placeholder,
              style =
                style.copy(
                  textAlign = TextAlign.End,
                  color = MaterialTheme.colorScheme.onSurface.copy(TEXT_FIELD_PLACEHOLDER_ALPHA),
                ),
            )
          }
          innerTextField()
        },
      )
    }
  }

private const val TEXT_FIELD_PLACEHOLDER_ALPHA = 0.5f

// Android reports the dead key ^ as U+02C6 with the sign bit set (KeyCharacterMap.COMBINING_ACCENT).
internal const val DEAD_CIRCUMFLEX = 0x02C6 or Int.MIN_VALUE

@Preview
@Composable
private fun ExpressionTextFieldPreview() {
  ExpressionTextField(
    modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outline).height(172.dp),
    state = remember { TextFieldState() },
    formatterSymbols = FormatterSymbols(Token.SPACE, Token.PERIOD, false),
    textColor = MaterialTheme.colorScheme.onSurface,
    minRatio = 0.5f,
  )
}
