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

val Symbols.MoreVert: ImageVector
  get() {
    if (_MoreVert != null) {
      return _MoreVert!!
    }
    _MoreVert = ImageVector.Builder(
      name = "MoreVert",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 960f,
      viewportHeight = 960f
    ).apply {
      path(fill = SolidColor(Color(0xFFE8EAED))) {
        moveTo(480f, 800f)
        quadToRelative(-33f, 0f, -56.5f, -23.5f)
        reflectiveQuadTo(400f, 720f)
        quadToRelative(0f, -33f, 23.5f, -56.5f)
        reflectiveQuadTo(480f, 640f)
        quadToRelative(33f, 0f, 56.5f, 23.5f)
        reflectiveQuadTo(560f, 720f)
        quadToRelative(0f, 33f, -23.5f, 56.5f)
        reflectiveQuadTo(480f, 800f)
        close()
        moveTo(480f, 560f)
        quadToRelative(-33f, 0f, -56.5f, -23.5f)
        reflectiveQuadTo(400f, 480f)
        quadToRelative(0f, -33f, 23.5f, -56.5f)
        reflectiveQuadTo(480f, 400f)
        quadToRelative(33f, 0f, 56.5f, 23.5f)
        reflectiveQuadTo(560f, 480f)
        quadToRelative(0f, 33f, -23.5f, 56.5f)
        reflectiveQuadTo(480f, 560f)
        close()
        moveTo(480f, 320f)
        quadToRelative(-33f, 0f, -56.5f, -23.5f)
        reflectiveQuadTo(400f, 240f)
        quadToRelative(0f, -33f, 23.5f, -56.5f)
        reflectiveQuadTo(480f, 160f)
        quadToRelative(33f, 0f, 56.5f, 23.5f)
        reflectiveQuadTo(560f, 240f)
        quadToRelative(0f, 33f, -23.5f, 56.5f)
        reflectiveQuadTo(480f, 320f)
        close()
      }
    }.build()

    return _MoreVert!!
  }

@Suppress("ObjectPropertyName")
private var _MoreVert: ImageVector? = null
