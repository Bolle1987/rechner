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

val Symbols.Undo: ImageVector
  get() {
    if (_Undo != null) {
      return _Undo!!
    }
    _Undo = ImageVector.Builder(
      name = "Undo",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 960f,
      viewportHeight = 960f
    ).apply {
      path(fill = SolidColor(Color(0xFFE8EAED))) {
        moveTo(280f, 760f)
        verticalLineToRelative(-80f)
        horizontalLineToRelative(284f)
        quadToRelative(63f, 0f, 109.5f, -40f)
        reflectiveQuadTo(720f, 540f)
        quadToRelative(0f, -60f, -46.5f, -100f)
        reflectiveQuadTo(564f, 400f)
        lineTo(312f, 400f)
        lineToRelative(104f, 104f)
        lineToRelative(-56f, 56f)
        lineToRelative(-200f, -200f)
        lineToRelative(200f, -200f)
        lineToRelative(56f, 56f)
        lineToRelative(-104f, 104f)
        horizontalLineToRelative(252f)
        quadToRelative(97f, 0f, 166.5f, 63f)
        reflectiveQuadTo(800f, 540f)
        quadToRelative(0f, 94f, -69.5f, 157f)
        reflectiveQuadTo(564f, 760f)
        lineTo(280f, 760f)
        close()
      }
    }.build()

    return _Undo!!
  }

@Suppress("ObjectPropertyName")
private var _Undo: ImageVector? = null
