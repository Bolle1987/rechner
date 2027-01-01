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

import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import kotlin.math.ceil

// Android hyphenates a word only if all its letters have hyphenation patterns, so this joiner blocks hyphenation.
private const val WORD_JOINER = "⁠"

private const val ZERO_WIDTH_SPACE = "\u200B"

private const val SOFT_HYPHEN = "\u00AD"

private val InnerHyphen = Regex("(?<=\\S)-(?=\\S)")

private val Words = Regex("[^ \\n-]+-?")

private const val DOT_BREAK = "\u00A0· "

internal fun syllables(
  text: String,
  style: TextStyle,
  width: Int,
  measurer: TextMeasurer,
): Pair<String, TextStyle> {
  val whole = style.copy(hyphens = Hyphens.None)
  fun fits(part: String) =
    measurer.measure(part, whole, maxLines = 1, softWrap = false).size.width <= width
  // A non-breaking space before each " · " keeps the dot at the end of a line.
  val dotted = text.replace(" · ", " · ")
  // Android does not always break after a hyphen inside a word ("Ziel-SDK").
  val spaced = if (fits(dotted)) dotted else dotted.replace(InnerHyphen, "-$ZERO_WIDTH_SPACE")
  if (fits(spaced) || Words.findAll(spaced).all { fits(it.value) }) return spaced to whole
  val joined =
    Words.replace(spaced) { match ->
      val word = match.value
      if (!fits(word) && word.endsWith("-"))
        return@replace softHyphens(word.dropLast(1), style, width, measurer) + "-"
      val at = (1 until word.length).firstOrNull { word[it - 1].isLetter() && word[it].isLetter() }
      if (at == null || !fits(word)) word
      else word.substring(0, at) + WORD_JOINER + word.substring(at)
    }
  return joined to style.copy(hyphens = Hyphens.Auto)
}

// Android does not hyphenate a word that contains a hyphen, so the breaks it chooses for the part
// alone become soft hyphens.
// The part is measured without the hyphen that follows it, so its last line leaves room for that hyphen.
private fun softHyphens(
  part: String,
  style: TextStyle,
  width: Int,
  measurer: TextMeasurer,
): String {
  val room =
    (width - measurer.measure("-", style, maxLines = 1, softWrap = false).size.width).coerceAtLeast(1)
  fun breaks(hyphens: Hyphens) =
    measurer
      .measure(part, style.copy(hyphens = hyphens), constraints = Constraints(maxWidth = room))
      .let { layout -> (0 until layout.lineCount - 1).map { layout.getLineEnd(it) } }
  val hyphenated = breaks(Hyphens.Auto)
  if (hyphenated == breaks(Hyphens.None)) return part
  return hyphenated.reversed().fold(part) { text, at ->
    text.substring(0, at) + SOFT_HYPHEN + text.substring(at)
  }
}

private fun AnnotatedString.spannedOnto(shown: String): AnnotatedString {
  if (spanStyles.isEmpty()) return AnnotatedString(shown)
  val at = IntArray(text.length + 1)
  var j = 0
  text.forEachIndexed { i, char ->
    while (shown[j] != char && !(char == ' ' && shown[j] == '\u00A0')) j++
    at[i] = j++
  }
  at[text.length] = shown.length
  return AnnotatedString(
    shown,
    spanStyles.map { AnnotatedString.Range(it.item, at[it.start], at[it.end]) },
  )
}

private fun AnnotatedString.withoutBreakDots(layout: TextLayoutResult): AnnotatedString {
  val breaks =
    (0 until layout.lineCount - 1)
      .map { layout.getLineEnd(it) }
      .filter { text.startsWith(DOT_BREAK, it - DOT_BREAK.length) }
  if (breaks.isEmpty()) return this
  val whole = this
  return buildAnnotatedString {
    var from = 0
    breaks.forEach { at ->
      append(whole.subSequence(from, at - DOT_BREAK.length))
      append('\n')
      from = at
    }
    append(whole.subSequence(from, whole.length))
  }
}

@Composable
fun SyllableText(
  text: String,
  style: TextStyle,
  modifier: Modifier = Modifier,
  color: Color = Color.Unspecified,
  textAlign: TextAlign? = null,
  maxLines: Int = Int.MAX_VALUE,
  overflow: TextOverflow = TextOverflow.Clip,
) {
  SyllableText(AnnotatedString(text), style, modifier, color, textAlign, maxLines, overflow)
}

// Lays itself out instead of choosing a Text per width, as segmented buttons ask for intrinsic measurements.
@Composable
fun SyllableText(
  text: AnnotatedString,
  style: TextStyle,
  modifier: Modifier = Modifier,
  color: Color = Color.Unspecified,
  textAlign: TextAlign? = null,
  maxLines: Int = Int.MAX_VALUE,
  overflow: TextOverflow = TextOverflow.Clip,
) {
  val measurer = rememberTextMeasurer()
  val contentColor = LocalContentColor.current
  val colored = style.copy(color = color.takeOrElse { style.color.takeOrElse { contentColor } })
  val full = if (textAlign == null) colored else colored.copy(textAlign = textAlign)
  val shown = remember(text, full) { HashMap<Int, Pair<AnnotatedString, TextStyle>>() }
  var laidOut by remember { mutableStateOf<TextLayoutResult?>(null) }
  var shift by remember { mutableFloatStateOf(0f) }
  fun measure(words: AnnotatedString, wordStyle: TextStyle, width: Int) =
    measurer.measure(
      words,
      wordStyle,
      overflow,
      maxLines = maxLines,
      constraints = Constraints(maxWidth = width),
    )
  fun lay(width: Int): TextLayoutResult {
    val (words, wordStyle) =
      shown.getOrPut(width) {
        val (letters, letterStyle) = syllables(text.text, full, width, measurer)
        val spanned = text.spannedOnto(letters)
        spanned.withoutBreakDots(measure(spanned, letterStyle, width)) to letterStyle
      }
    return measure(words, wordStyle, width)
  }
  Layout(
    modifier.semantics { this.text = text }.drawBehind { laidOut?.let { translate(-shift) { drawText(it) } } },
    object : MeasurePolicy {
      override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints,
      ): MeasureResult {
        val result = lay(constraints.maxWidth)
        val lines = 0 until result.lineCount
        val left = lines.minOf { result.getLineLeft(it) }
        val widest = ceil(lines.maxOf { result.getLineRight(it) } - left).toInt()
        val narrow =
          result.lineCount > 1 &&
            widest < result.size.width &&
            constraints.constrainWidth(widest) == widest
        laidOut = result
        shift = if (narrow) left else 0f
        val width = if (narrow) widest else result.size.width
        return layout(
          constraints.constrainWidth(width),
          constraints.constrainHeight(result.size.height),
        ) {}
      }

      override fun IntrinsicMeasureScope.minIntrinsicWidth(
        measurables: List<IntrinsicMeasurable>,
        height: Int,
      ) = ceil(lay(Constraints.Infinity).multiParagraph.intrinsics.minIntrinsicWidth).toInt()

      override fun IntrinsicMeasureScope.maxIntrinsicWidth(
        measurables: List<IntrinsicMeasurable>,
        height: Int,
      ) = ceil(lay(Constraints.Infinity).multiParagraph.intrinsics.maxIntrinsicWidth).toInt()

      override fun IntrinsicMeasureScope.minIntrinsicHeight(
        measurables: List<IntrinsicMeasurable>,
        width: Int,
      ) = lay(width).size.height

      override fun IntrinsicMeasureScope.maxIntrinsicHeight(
        measurables: List<IntrinsicMeasurable>,
        width: Int,
      ) = lay(width).size.height
    },
  )
}
