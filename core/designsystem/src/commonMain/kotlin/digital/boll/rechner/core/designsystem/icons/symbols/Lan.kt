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

package digital.boll.rechner.core.designsystem.icons.symbols

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Symbols.Lan: ImageVector
  get() {
    if (_Lan != null) {
      return _Lan!!
    }
    _Lan = ImageVector.Builder(
      name = "Lan",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 960f,
      viewportHeight = 960f
    ).apply {
      path(fill = SolidColor(Color(0xFFE8EAED)), pathFillType = PathFillType.EvenOdd) {
        box(360f, 120f, 240f)
        rect(450f, 360f, 510f, 450f)
        rect(180f, 450f, 780f, 510f)
        rect(180f, 510f, 240f, 600f)
        rect(720f, 510f, 780f, 600f)
        box(90f, 600f, 240f)
        box(630f, 600f, 240f)
      }
    }.build()

    return _Lan!!
  }

private fun androidx.compose.ui.graphics.vector.PathBuilder.box(left: Float, top: Float, size: Float) {
  rect(left, top, left + size, top + size)
  moveTo(left + 40f, top + 40f)
  lineTo(left + 40f, top + size - 40f)
  lineTo(left + size - 40f, top + size - 40f)
  lineTo(left + size - 40f, top + 40f)
  close()
}

private fun androidx.compose.ui.graphics.vector.PathBuilder.rect(
  left: Float,
  top: Float,
  right: Float,
  bottom: Float,
) {
  moveTo(left, top)
  lineTo(right, top)
  lineTo(right, bottom)
  lineTo(left, bottom)
  close()
}

@Suppress("ObjectPropertyName")
private var _Lan: ImageVector? = null
