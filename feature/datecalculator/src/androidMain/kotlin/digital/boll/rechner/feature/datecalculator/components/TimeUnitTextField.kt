/*
 * Unitto is a calculator for Android
 * Copyright (c) 2023-2024 Elshan Agaev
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

package digital.boll.rechner.feature.datecalculator.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.sp
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.ui.textfield.ExpressionOutputTransformation
import digital.boll.rechner.core.ui.textfield.OutlinedDecimalTextField
import digital.boll.rechner.core.ui.textfield.UnexpectedDigitsInputTransformation

@Composable
internal fun TimeUnitTextField(
  modifier: Modifier,
  state: TextFieldState,
  label: String,
  formatterSymbols: FormatterSymbols,
  maxValue: Double,
  imeAction: ImeAction = ImeAction.Next,
  allowFraction: Boolean = true,
) {
  OutlinedDecimalTextField(
    modifier = modifier,
    state = state,
    label = {
      AnimatedContent(label, label = "Text field label") { FittedLabel(it) }
    },
    colors =
      OutlinedTextFieldDefaults.colors(
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
      ),
    outputTransformation = ExpressionOutputTransformation(formatterSymbols),
    inputTransformation = UnexpectedDigitsInputTransformation(maxValue, allowFraction),
    imeAction = imeAction,
  )
}

private val LabelFontSizeMin = 12.sp

@Composable
private fun FittedLabel(text: String) {
  val measurer = rememberTextMeasurer()
  val contentColor = LocalContentColor.current
  val style = LocalTextStyle.current.let { it.copy(color = it.color.takeOrElse { contentColor }) }
  var laidOut by remember { mutableStateOf<TextLayoutResult?>(null) }
  fun lay(width: Int): TextLayoutResult {
    val fitted =
      generateSequence(style.fontSize.value) { it - 0.5f }
        .takeWhile { it >= LabelFontSizeMin.value }
        .map { style.copy(fontSize = it.sp) }
        .firstOrNull { measurer.measure(text, it, maxLines = 1, softWrap = false).size.width <= width }
    return if (fitted != null) {
      measurer.measure(text, fitted, maxLines = 1, softWrap = false)
    } else {
      val size = if (style.fontSize.value < LabelFontSizeMin.value) style.fontSize else LabelFontSizeMin
      val smallest = style.copy(fontSize = size, hyphens = Hyphens.Auto)
      measurer.measure(text, smallest, constraints = Constraints(maxWidth = width))
    }
  }
  Layout(
    Modifier.semantics { this.text = AnnotatedString(text) }.drawBehind { laidOut?.let { drawText(it) } }
  ) { _, constraints ->
    val result = lay(constraints.maxWidth)
    laidOut = result
    layout(constraints.constrainWidth(result.size.width), constraints.constrainHeight(result.size.height)) {}
  }
}
