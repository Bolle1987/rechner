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

val Symbols.Code: ImageVector
  get() {
    if (_Code != null) {
      return _Code!!
    }
    _Code = ImageVector.Builder(
      name = "Code",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 960f,
      viewportHeight = 960f
    ).apply {
      path(fill = SolidColor(Color(0xFFE8EAED))) {
        moveToRelative(193f, 481f)
        lineToRelative(155f, 155f)
        quadToRelative(11f, 11f, 11f, 28f)
        reflectiveQuadToRelative(-11f, 28f)
        quadToRelative(-11f, 11f, -28f, 11f)
        reflectiveQuadToRelative(-28f, -11f)
        lineTo(108f, 508f)
        quadToRelative(-6f, -6f, -8.5f, -13f)
        reflectiveQuadTo(97f, 480f)
        quadToRelative(0f, -8f, 2.5f, -15f)
        reflectiveQuadToRelative(8.5f, -13f)
        lineToRelative(184f, -184f)
        quadToRelative(12f, -12f, 28.5f, -12f)
        reflectiveQuadToRelative(28.5f, 12f)
        quadToRelative(12f, 12f, 12f, 28.5f)
        reflectiveQuadTo(349f, 325f)
        lineTo(193f, 481f)
        close()
        moveTo(767f, 479f)
        lineTo(612f, 324f)
        quadToRelative(-11f, -11f, -11f, -28f)
        reflectiveQuadToRelative(11f, -28f)
        quadToRelative(11f, -11f, 28f, -11f)
        reflectiveQuadToRelative(28f, 11f)
        lineToRelative(184f, 184f)
        quadToRelative(6f, 6f, 8.5f, 13f)
        reflectiveQuadToRelative(2.5f, 15f)
        quadToRelative(0f, 8f, -2.5f, 15f)
        reflectiveQuadToRelative(-8.5f, 13f)
        lineTo(668f, 692f)
        quadToRelative(-12f, 12f, -28f, 11.5f)
        reflectiveQuadTo(612f, 691f)
        quadToRelative(-12f, -12f, -12f, -28.5f)
        reflectiveQuadToRelative(12f, -28.5f)
        lineToRelative(155f, -155f)
        close()
      }
    }.build()

    return _Code!!
  }

@Suppress("ObjectPropertyName")
private var _Code: ImageVector? = null
