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

val Symbols.Shapes: ImageVector
  get() {
    if (_Shapes != null) {
      return _Shapes!!
    }
    _Shapes = ImageVector.Builder(
      name = "Shapes",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 960f,
      viewportHeight = 960f
    ).apply {
      path(fill = SolidColor(Color(0xFFE8EAED)), pathFillType = PathFillType.EvenOdd) {
        moveTo(480f, 80f)
        lineTo(720f, 460f)
        lineTo(240f, 460f)
        close()
        moveTo(480f, 190f)
        lineTo(626f, 420f)
        lineTo(334f, 420f)
        close()
        moveTo(120f, 520f)
        lineTo(440f, 520f)
        lineTo(440f, 840f)
        lineTo(120f, 840f)
        close()
        moveTo(180f, 580f)
        lineTo(380f, 580f)
        lineTo(380f, 780f)
        lineTo(180f, 780f)
        close()
        moveTo(540f, 680f)
        arcToRelative(160f, 160f, 0f, true, false, 320f, 0f)
        arcToRelative(160f, 160f, 0f, true, false, -320f, 0f)
        close()
        moveTo(600f, 680f)
        arcToRelative(100f, 100f, 0f, true, false, 200f, 0f)
        arcToRelative(100f, 100f, 0f, true, false, -200f, 0f)
        close()
      }
    }.build()

    return _Shapes!!
  }

@Suppress("ObjectPropertyName")
private var _Shapes: ImageVector? = null
