/*
 * Rechner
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

package digital.boll.rechner.core.designsystem.icons.symbols

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Symbols.ChevronRight: ImageVector
  get() {
    if (_ChevronRight != null) {
      return _ChevronRight!!
    }
    _ChevronRight = ImageVector.Builder(
      name = "ChevronRight",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 960f,
      viewportHeight = 960f
    ).apply {
      path(fill = SolidColor(Color(0xFFE8EAED))) {
        moveTo(504f, 480f)
        lineTo(320f, 296f)
        lineToRelative(56f, -56f)
        lineToRelative(240f, 240f)
        lineToRelative(-240f, 240f)
        lineToRelative(-56f, -56f)
        lineToRelative(184f, -184f)
        close()
      }
    }.build()

    return _ChevronRight!!
  }

@Suppress("ObjectPropertyName")
private var _ChevronRight: ImageVector? = null
