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

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp

/** Smallest share of its full size a page title in the header shrinks to; below it the title ends with "…". */
private const val HEADER_TITLE_SHRINK_MIN = 0.7f

@Composable
fun HeaderTitle(
  title: String,
  modifier: Modifier = Modifier,
  short: String? = null,
  color: Color = Color.Unspecified,
) {
  val style = LocalTextStyle.current
  val measurer = rememberTextMeasurer()
  BoxWithConstraints(modifier) {
    val width = constraints.maxWidth
    val (text, fitted) = remember(title, short, style, width) {
      fun fits(text: String, size: TextStyle) =
        measurer.measure(text, size, maxLines = 1, softWrap = false).size.width <= width
      val shown = if (short == null || fits(title, style)) title else short
      val sizes = generateSequence(style.fontSize.value) { it - 0.5f }
        .takeWhile { it >= style.fontSize.value * HEADER_TITLE_SHRINK_MIN }
        .map { style.copy(fontSize = it.sp) }
        .toList()
      shown to (sizes.firstOrNull { fits(shown, it) } ?: sizes.last())
    }
    Text(text, color = color, style = fitted, maxLines = 1, overflow = TextOverflow.Ellipsis)
  }
}
