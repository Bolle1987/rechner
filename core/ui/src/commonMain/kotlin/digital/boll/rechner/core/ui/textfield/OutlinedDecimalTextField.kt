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

package digital.boll.rechner.core.ui.textfield

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import digital.boll.rechner.core.designsystem.icons.symbols.Close
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.ui.Labelled
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.common_clear_input_description

@Composable
fun OutlinedDecimalTextField(
  modifier: Modifier,
  state: TextFieldState,
  label: @Composable () -> Unit,
  colors: TextFieldColors = OutlinedTextFieldDefaults.colors(),
  inputTransformation: InputTransformation,
  outputTransformation: OutputTransformation?,
  imeAction: ImeAction = ImeAction.Next,
) {
  OutlinedTextField(
    shape = MaterialTheme.shapes.large,
    modifier = modifier,
    state = state,
    // An empty slot would still take width from the label.
    trailingIcon =
      if (state.text.isBlank()) null
      else {
        {
          val clear = stringResource(Res.string.common_clear_input_description)
          Labelled(clear) {
            IconButton(onClick = state::clearText, shapes = IconButtonDefaults.shapes()) {
              Icon(Symbols.Close, clear)
            }
          }
        }
      },
    label = { label() },
    lineLimits = TextFieldLineLimits.SingleLine,
    inputTransformation = inputTransformation,
    outputTransformation = outputTransformation,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = imeAction),
    colors = colors,
  )
}
