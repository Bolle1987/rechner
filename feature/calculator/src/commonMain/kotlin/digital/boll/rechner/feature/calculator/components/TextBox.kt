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

package digital.boll.rechner.feature.calculator.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.designsystem.LocalWindowSize
import digital.boll.rechner.core.designsystem.icons.symbols.Info
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.ui.dialogBorder
import digital.boll.rechner.core.ui.LabelledIconButton
import digital.boll.rechner.core.ui.textfield.ExpressionTextField
import digital.boll.rechner.core.ui.textfield.SimpleTextField
import digital.boll.rechner.core.ui.textfield.formatExpression
import digital.boll.rechner.feature.calculator.CalculationResult
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.calculator_divide_by_zero_error
import rechner.core.common.generated.resources.calculator_too_big_error
import rechner.core.common.generated.resources.common_close
import rechner.core.common.generated.resources.common_copy
import rechner.core.common.generated.resources.common_error
import rechner.core.common.generated.resources.percent_result

@Composable
fun TextBox(
  modifier: Modifier,
  formatterSymbols: FormatterSymbols,
  state: TextFieldState,
  output: CalculationResult,
  inputTransformation: InputTransformation,
  onEnter: () -> Unit,
  onAddTokens: (String) -> Unit,
  onBackspace: () -> Boolean,
  showHandle: Boolean,
) {
  var expanded by rememberSaveable { mutableStateOf<String?>(null) }
  expanded?.let { value ->
    FullResultDialog(value, formatterSymbols) { expanded = null }
  }
  Column(
    modifier =
      modifier
        .semantics { testTag = "inputBox" }
        .background(
          MaterialTheme.colorScheme.surfaceVariant,
          RoundedCornerShape(
            topStartPercent = 0,
            topEndPercent = 0,
            bottomStartPercent = 20,
            bottomEndPercent = 20,
          ),
        )
        .padding(top = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Row(Modifier.weight(INPUT_WEIGHT).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      val scroll = rememberScrollState()
      ExpressionTextField(
        modifier =
          Modifier.weight(1f).fillMaxHeight()
            .padding(horizontal = 8.dp)
            .onPreviewKeyEvent { event ->
              event.type == KeyEventType.KeyDown && event.key == Key.Backspace && onBackspace()
            },
        state = state,
        scrollState = scroll,
        minRatio = 0.5f,
        formatterSymbols = formatterSymbols,
        textColor = MaterialTheme.colorScheme.onSurfaceVariant,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        onKeyboardAction =
          KeyboardActionHandler {
            onEnter()
            it()
          },
        additionalTransformation = inputTransformation,
        onAddTokens = onAddTokens,
      )
      if (scroll.maxValue in 1 until Int.MAX_VALUE && numericResult.matches(state.text)) {
        FullResultButton { expanded = state.text.toString() }
      }
    }
    if (LocalWindowSize.current.heightSizeClass > WindowHeightSizeClass.Compact) {
      CalculationResultTextField(
        modifier = Modifier.weight(CALCULATION_WEIGHT).fillMaxWidth().padding(horizontal = 8.dp),
        output = output,
        onExpand = { expanded = it },
        formatterSymbols = formatterSymbols,
      )
    }
    if (showHandle) {
      // Handle
      Box(
        Modifier.padding(8.dp)
          .background(MaterialTheme.colorScheme.onSurfaceVariant, RoundedCornerShape(2.dp))
          .size(24.dp, 4.dp)
      )
    }
  }
}

@Composable
private fun CalculationResultTextField(
  modifier: Modifier,
  output: CalculationResult,
  onExpand: (String) -> Unit,
  formatterSymbols: FormatterSymbols,
) {
  when (output) {
    is CalculationResult.Empty -> Spacer(modifier)
    is CalculationResult.Success ->
      Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        val scroll = rememberScrollState()
        ExpressionTextField(
          modifier = Modifier.weight(1f).fillMaxHeight(),
          scrollState = scroll,
          state = remember(output) { TextFieldState(output.text) },
          minRatio = 0.8f,
          textColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(CALCULATION_ALPHA),
          formatterSymbols = formatterSymbols,
          readOnly = true,
        )
        if (scroll.maxValue in 1 until Int.MAX_VALUE && output.text.isNotEmpty()) {
          FullResultButton { onExpand(output.text) }
        }
      }
    is CalculationResult.DivideByZeroError ->
      SimpleTextField(
        modifier = modifier,
        state = TextFieldState(stringResource(Res.string.calculator_divide_by_zero_error)),
        minRatio = 0.4f,
        textColor = MaterialTheme.colorScheme.error,
        readOnly = true,
      )
    is CalculationResult.TooBigError ->
      SimpleTextField(
        modifier = modifier,
        state = TextFieldState(stringResource(Res.string.calculator_too_big_error)),
        minRatio = 0.4f,
        textColor = MaterialTheme.colorScheme.error,
        readOnly = true,
      )
    is CalculationResult.Error ->
      SimpleTextField(
        modifier = modifier,
        state = TextFieldState(stringResource(Res.string.common_error)),
        minRatio = 0.8f,
        textColor = MaterialTheme.colorScheme.error,
        readOnly = true,
      )
  }
}

internal val numericResult = Regex("""[−+-]?[0-9]+(?:[.,][0-9]+)?(?:[Ee][−+-]?[0-9]+)?""")

internal fun String.resultForClipboard(symbols: FormatterSymbols): String =
  replace(Token.PERIOD, symbols.decimalSeparator).replace(Token.Operator.MINUS, "-")

@Composable
private fun FullResultButton(onClick: () -> Unit) {
  val title = stringResource(Res.string.percent_result)
  LabelledIconButton(title, onClick) { Icon(Symbols.Info, title) }
}

@Suppress("DEPRECATION")
@Composable
private fun FullResultDialog(value: String, symbols: FormatterSymbols, onDismiss: () -> Unit) {
  val clipboard = LocalClipboardManager.current
  AlertDialog(
    modifier = Modifier.dialogBorder(),
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    tonalElevation = 0.dp,
    title = { Text(stringResource(Res.string.percent_result)) },
    text = {
      Text(
        value.formatExpression(symbols),
        modifier = Modifier.verticalScroll(rememberScrollState()),
        style = MaterialTheme.typography.bodyLarge,
      )
    },
    confirmButton = {
      TextButton(onClick = {
        clipboard.setText(AnnotatedString(value.resultForClipboard(symbols)))
        onDismiss()
      }) { Text(stringResource(Res.string.common_copy)) }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(stringResource(Res.string.common_close)) }
    },
  )
}

private const val INPUT_WEIGHT = 3f
private const val CALCULATION_WEIGHT = 2f
private const val CALCULATION_ALPHA = 0.6f

@Composable
@Preview
private fun PreviewTextBox() {
  TextBox(
    modifier = Modifier.height(200.dp),
    formatterSymbols = FormatterSymbols(Token.SPACE, Token.COMMA, false),
    state = TextFieldState("123456.789"),
    output = CalculationResult.Success("789012.345"),
    inputTransformation = InputTransformation,
    onEnter = {},
    onAddTokens = {},
    onBackspace = { false },
    showHandle = true,
  )
}

@Composable
@Preview
private fun PreviewTextBoxNoHandle() {
  TextBox(
    modifier = Modifier.height(200.dp),
    formatterSymbols = FormatterSymbols(Token.SPACE, Token.COMMA, false),
    state = TextFieldState("123456.789"),
    output = CalculationResult.Success("789012.345"),
    inputTransformation = InputTransformation,
    onEnter = {},
    onAddTokens = {},
    onBackspace = { false },
    showHandle = false,
  )
}
