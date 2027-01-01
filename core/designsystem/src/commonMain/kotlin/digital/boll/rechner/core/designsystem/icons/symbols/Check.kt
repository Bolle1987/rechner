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

val Symbols.Check: ImageVector
  get() {
    if (_Check != null) {
      return _Check!!
    }
    _Check = ImageVector.Builder(
      name = "Check",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 960f,
      viewportHeight = 960f
    ).apply {
      path(fill = SolidColor(Color(0xFFE8EAED))) {
        moveToRelative(382f, 606f)
        lineToRelative(339f, -339f)
        quadToRelative(12f, -12f, 28f, -12f)
        reflectiveQuadToRelative(28f, 12f)
        quadToRelative(12f, 12f, 12f, 28.5f)
        reflectiveQuadTo(777f, 324f)
        lineTo(410f, 692f)
        quadToRelative(-12f, 12f, -28f, 12f)
        reflectiveQuadToRelative(-28f, -12f)
        lineTo(182f, 520f)
        quadToRelative(-12f, -12f, -11.5f, -28.5f)
        reflectiveQuadTo(183f, 463f)
        quadToRelative(12f, -12f, 28.5f, -12f)
        reflectiveQuadToRelative(28.5f, 12f)
        lineToRelative(142f, 143f)
        close()
      }
    }.build()

    return _Check!!
  }

@Suppress("ObjectPropertyName")
private var _Check: ImageVector? = null
