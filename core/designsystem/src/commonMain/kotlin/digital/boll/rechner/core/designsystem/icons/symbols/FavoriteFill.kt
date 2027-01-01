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

val Symbols.FavoriteFill: ImageVector
  get() {
    if (_FavoriteFill != null) {
      return _FavoriteFill!!
    }
    _FavoriteFill = ImageVector.Builder(
      name = "FavoriteFill",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 960f,
      viewportHeight = 960f
    ).apply {
      path(fill = SolidColor(Color(0xFFE8EAED))) {
        moveTo(480f, 813f)
        quadToRelative(-14f, 0f, -28.5f, -5f)
        reflectiveQuadTo(426f, 792f)
        lineToRelative(-69f, -63f)
        quadToRelative(-106f, -97f, -191.5f, -192.5f)
        reflectiveQuadTo(80f, 326f)
        quadToRelative(0f, -94f, 63f, -157f)
        reflectiveQuadToRelative(157f, -63f)
        quadToRelative(53f, 0f, 100f, 22.5f)
        reflectiveQuadToRelative(80f, 61.5f)
        quadToRelative(33f, -39f, 80f, -61.5f)
        reflectiveQuadTo(660f, 106f)
        quadToRelative(94f, 0f, 157f, 63f)
        reflectiveQuadToRelative(63f, 157f)
        quadToRelative(0f, 115f, -85f, 211f)
        reflectiveQuadTo(602f, 730f)
        lineToRelative(-68f, 62f)
        quadToRelative(-11f, 11f, -25.5f, 16f)
        reflectiveQuadToRelative(-28.5f, 5f)
        close()
      }
    }.build()

    return _FavoriteFill!!
  }

@Suppress("ObjectPropertyName")
private var _FavoriteFill: ImageVector? = null
