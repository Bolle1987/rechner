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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonColors
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal val SegmentShape = RoundedCornerShape(6.dp)

private val SegmentFontSizeMin = 12.sp

private const val SegmentIconShrink = 1f

private class SegmentFit(
  val style: TextStyle,
  val icons: Boolean,
  val lines: Int,
  val weights: List<Float>,
  val height: Int = 0,
)

private fun fitSegments(
  labels: List<String>,
  icons: List<Boolean>,
  width: Int,
  full: TextStyle,
  measurer: TextMeasurer,
  density: Density,
): SegmentFit {
  val padding = with(density) { 24.dp.roundToPx() } + 1
  val space =
    width + (labels.size - 1) * with(density) { SegmentedButtonDefaults.BorderWidth.roundToPx() }
  val icon = with(density) { (SegmentedButtonDefaults.IconSize + 8.dp).roundToPx() }
  fun widths(style: TextStyle, withIcons: Boolean) =
    labels.mapIndexed { index, label ->
      measurer.measure(label, style, maxLines = 1, softWrap = false).size.width +
        padding +
        if (withIcons && icons[index]) icon else 0
    }
  generateSequence(full.fontSize.value) { it - 0.5f }
    .takeWhile { it >= full.fontSize.value - SegmentIconShrink }
    .forEach { size ->
      val style = full.copy(fontSize = size.sp)
      widths(style, true).let { required ->
        if (labels.size == 2 && size == full.fontSize.value && required.all { it <= space / labels.size }) {
          return SegmentFit(style, true, 1, List(labels.size) { 1f })
        }
        if (required.sum() <= space) return SegmentFit(style, true, 1, required.map(Int::toFloat))
      }
    }
  generateSequence(full.fontSize.value) { it - 0.5f }
    .takeWhile { it >= SegmentFontSizeMin.value }
    .forEach { size ->
      val style = full.copy(fontSize = size.sp)
      widths(style, false).let {
        if (it.sum() <= space) return SegmentFit(style, false, 1, it.map(Int::toFloat))
      }
    }
  val small = full.copy(fontSize = SegmentFontSizeMin, lineHeight = 16.sp, lineBreak = LineBreak.Heading)
  fun lay(label: String, room: Int, hyphenate: Boolean): Pair<String, TextLayoutResult> {
    val (shown, style) = if (hyphenate) syllables(label, small, room, measurer) else label to small
    return shown to measurer.measure(shown, style, maxLines = 2, constraints = Constraints(maxWidth = room))
  }
  // Not clean: a break between two letters without a hyphen, as Android makes it in a word it cannot hyphenate ("O|ba").
  fun clean(label: String, room: Int, hyphenate: Boolean): Boolean {
    val (shown, result) = lay(label, room, hyphenate)
    return !result.hasVisualOverflow &&
      (0 until result.lineCount - 1).none { line ->
        val end = result.getLineEnd(line)
        end in 1 until shown.length &&
          shown[end - 1].isLetterOrDigit() &&
          shown[end].isLetterOrDigit() &&
          result.getLineRight(line) - result.getLineLeft(line) <=
            measurer.measure(shown.substring(result.getLineStart(line), end), small).size.width + 1
      }
  }
  fun narrowest(label: String, hyphenate: Boolean): Int {
    var low = 1
    var high = measurer.measure(label, small, maxLines = 1, softWrap = false).size.width + 1
    while (low < high) {
      val middle = (low + high) / 2
      if (clean(label, middle, hyphenate)) high = middle else low = middle + 1
    }
    return low
  }
  val whole = labels.map { narrowest(it, false) }
  val broken = labels.map { narrowest(it, true) }
  val chosen = whole.toMutableList()
  labels.indices
    .sortedByDescending { whole[it] - broken[it] }
    .forEach { index ->
      if (chosen.sum() + padding * labels.size > space) chosen[index] = broken[index]
    }
  var spare = space - padding * labels.size - chosen.sum()
  labels.indices
    .filter { chosen[it] < whole[it] }
    .sortedBy { whole[it] - chosen[it] }
    .forEach { index ->
      val need = whole[index] - chosen[index]
      if (need <= spare) {
        chosen[index] = whole[index]
        spare -= need
      }
    }
  val short = labels.indices.filter { chosen[it] < whole[it] }
  val missing = short.sumOf { whole[it] - chosen[it] }
  short.forEach { chosen[it] += spare.coerceAtLeast(0) * (whole[it] - chosen[it]) / missing }
  val height = labels.indices.maxOf { lay(labels[it], chosen[it], true).second.size.height }
  return SegmentFit(small, false, 2, chosen.map { (it + padding).toFloat() }, height)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SegmentRow(
  labels: List<String>,
  selected: Int,
  onSelect: (Int) -> Unit,
  modifier: Modifier = Modifier,
  icons: List<ImageVector?> = labels.map { null },
  enabled: List<Boolean> = labels.map { true },
  colors: SegmentedButtonColors = SegmentedButtonDefaults.colors(),
  segmentModifier: (Int) -> Modifier = { Modifier },
) {
  val full = MaterialTheme.typography.labelLarge
  val measurer = rememberTextMeasurer()
  val density = LocalDensity.current
  BoxWithConstraints(modifier.fillMaxWidth()) {
    val width = constraints.maxWidth
    val fit =
      remember(labels, icons, width, full, density) {
        fitSegments(labels, icons.map { it != null }, width, full, measurer, density)
      }
    val height = with(density) { fit.height.toDp() }
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
      labels.forEachIndexed { index, label ->
        SegmentedButton(
          selected = index == selected,
          onClick = { onSelect(index) },
          shape = SegmentedButtonDefaults.itemShape(index, labels.size, SegmentShape),
          modifier = Modifier.weight(fit.weights[index]).then(segmentModifier(index)),
          enabled = enabled[index],
          colors = colors,
          icon = {
            if (fit.icons)
              icons[index]?.let { Icon(it, null, Modifier.size(SegmentedButtonDefaults.IconSize)) }
          },
        ) {
          Box(Modifier.heightIn(min = height), contentAlignment = Alignment.Center) {
            SyllableText(
              label,
              fit.style,
              textAlign = TextAlign.Center,
              maxLines = fit.lines,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}
