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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Symbols.CloudUpload: ImageVector
  get() {
    if (_CloudUpload != null) {
      return _CloudUpload!!
    }
    _CloudUpload = ImageVector.Builder(
      name = "CloudUpload",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 960f,
      viewportHeight = 960f
    ).apply {
      path(fill = SolidColor(Color(0xFFE8EAED))) {
        moveTo(260f, 800f)
        quadToRelative(-91f, 0f, -155.5f, -63f)
        reflectiveQuadTo(40f, 583f)
        quadToRelative(0f, -78f, 47f, -139f)
        reflectiveQuadToRelative(123f, -78f)
        quadToRelative(25f, -92f, 100f, -149f)
        reflectiveQuadToRelative(170f, -57f)
        quadToRelative(117f, 0f, 198.5f, 81.5f)
        reflectiveQuadTo(760f, 440f)
        quadToRelative(69f, 8f, 114.5f, 59.5f)
        reflectiveQuadTo(920f, 620f)
        quadToRelative(0f, 75f, -52.5f, 127.5f)
        reflectiveQuadTo(740f, 800f)
        horizontalLineTo(520f)
        quadToRelative(-33f, 0f, -56.5f, -23.5f)
        reflectiveQuadTo(440f, 720f)
        verticalLineToRelative(-206f)
        lineToRelative(-64f, 62f)
        lineToRelative(-56f, -56f)
        lineToRelative(160f, -160f)
        lineToRelative(160f, 160f)
        lineToRelative(-56f, 56f)
        lineToRelative(-64f, -62f)
        verticalLineToRelative(206f)
        horizontalLineToRelative(220f)
        quadToRelative(42f, 0f, 71f, -29f)
        reflectiveQuadToRelative(29f, -71f)
        quadToRelative(0f, -42f, -29f, -71f)
        reflectiveQuadToRelative(-71f, -29f)
        horizontalLineToRelative(-60f)
        verticalLineToRelative(-80f)
        quadToRelative(0f, -83f, -58.5f, -141.5f)
        reflectiveQuadTo(480f, 240f)
        quadToRelative(-83f, 0f, -141.5f, 58.5f)
        reflectiveQuadTo(280f, 440f)
        horizontalLineToRelative(-20f)
        quadToRelative(-58f, 0f, -99f, 41f)
        reflectiveQuadToRelative(-41f, 99f)
        quadToRelative(0f, 58f, 41f, 99f)
        reflectiveQuadToRelative(99f, 41f)
        horizontalLineToRelative(100f)
        verticalLineToRelative(80f)
        horizontalLineTo(260f)
        close()
      }
    }.build()

    return _CloudUpload!!
  }

@Suppress("ObjectPropertyName")
private var _CloudUpload: ImageVector? = null
