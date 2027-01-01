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

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

sealed interface KeyLabel {
  data class Symbol(val vector: ImageVector) : KeyLabel

  data class Text(val text: AnnotatedString, val scale: Float = 1f) : KeyLabel {
    constructor(text: String, scale: Float = 1f) : this(AnnotatedString(text), scale)
  }

  companion object {
    const val OPERATOR_SCALE = 38f / 30f

    fun operator(text: String) = Text(text, OPERATOR_SCALE)

    fun superscript(base: String, exponent: String) =
      Text(
        buildAnnotatedString {
          append(base)
          withStyle(SpanStyle(fontSize = 0.6.em, baselineShift = BaselineShift.Superscript)) {
            append(exponent)
          }
        }
      )
  }
}

@Composable
fun KeyLabelContent(
  label: KeyLabel,
  contentDescription: String?,
  contentHeight: Float,
  color: Color,
  modifier: Modifier = Modifier,
) {
  when (label) {
    is KeyLabel.Symbol ->
      Icon(
        imageVector = label.vector,
        contentDescription = contentDescription,
        modifier =
          modifier.aspectRatio(1f).fillMaxWidth().graphicsLayer {
            scaleX = contentHeight
            scaleY = contentHeight
          },
        tint = color,
      )
    is KeyLabel.Text -> {
      val measurer = rememberTextMeasurer()
      val described =
        if (contentDescription == null) modifier
        else modifier.semantics { this.contentDescription = contentDescription }
      Spacer(
        described.fillMaxSize().drawWithCache {
          val placed = placeKeyText(measurer, label, size, contentHeight)
          onDrawBehind { drawText(placed.layout, color, placed.topLeft) }
        }
      )
    }
  }
}

private class PlacedText(val layout: TextLayoutResult, val topLeft: Offset)

internal expect fun systemDigitBounds(fontPx: Float): Rect

private const val REFERENCE_SIZE = 1000f
private const val DIGIT_HEIGHT = 0.305f
private const val MAX_WIDTH = 0.9f
private val PixelDensity = Density(1f)

private fun TextMeasurer.measurePx(text: AnnotatedString, fontPx: Float): TextLayoutResult =
  measure(
    text = text,
    style = TextStyle(fontFamily = FontFamily.Default, fontSize = fontPx.sp),
    softWrap = false,
    maxLines = 1,
    density = PixelDensity,
  )

private fun placeKeyText(
  measurer: TextMeasurer,
  label: KeyLabel.Text,
  size: Size,
  contentHeight: Float,
): PlacedText {
  val digit = systemDigitBounds(REFERENCE_SIZE)
  val digitHeight = size.minDimension * contentHeight * DIGIT_HEIGHT
  var fontPx = REFERENCE_SIZE * digitHeight / digit.height * label.scale
  var layout = measurer.measurePx(label.text, fontPx)
  val maxWidth = size.width * MAX_WIDTH
  if (layout.size.width > maxWidth) {
    fontPx *= maxWidth / layout.size.width
    layout = measurer.measurePx(label.text, fontPx)
  }
  val digitCenterAboveBaseline = -digit.center.y * fontPx / REFERENCE_SIZE
  return PlacedText(
    layout = layout,
    topLeft =
      Offset(
        x = (size.width - layout.size.width) / 2,
        y = size.height / 2 - layout.firstBaseline + digitCenterAboveBaseline,
      ),
  )
}
