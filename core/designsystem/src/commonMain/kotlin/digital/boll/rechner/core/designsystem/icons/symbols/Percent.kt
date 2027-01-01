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

val Symbols.Percent: ImageVector
  get() {
    if (_Percent != null) {
      return _Percent!!
    }
    _Percent = ImageVector.Builder(
      name = "Percent",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 960f,
      viewportHeight = 960f
    ).apply {
      path(fill = SolidColor(Color(0xFFE8EAED)), pathFillType = PathFillType.EvenOdd) {
        moveTo(180f, 300f)
        arcToRelative(120f, 120f, 0f, true, false, 240f, 0f)
        arcToRelative(120f, 120f, 0f, true, false, -240f, 0f)
        close()
        moveTo(240f, 300f)
        arcToRelative(60f, 60f, 0f, true, false, 120f, 0f)
        arcToRelative(60f, 60f, 0f, true, false, -120f, 0f)
        close()
        moveTo(540f, 660f)
        arcToRelative(120f, 120f, 0f, true, false, 240f, 0f)
        arcToRelative(120f, 120f, 0f, true, false, -240f, 0f)
        close()
        moveTo(600f, 660f)
        arcToRelative(60f, 60f, 0f, true, false, 120f, 0f)
        arcToRelative(60f, 60f, 0f, true, false, -120f, 0f)
        close()
        moveTo(216f, 800f)
        lineTo(160f, 744f)
        lineTo(744f, 160f)
        lineTo(800f, 216f)
        close()
      }
    }.build()

    return _Percent!!
  }

@Suppress("ObjectPropertyName")
private var _Percent: ImageVector? = null
