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

val Symbols.StarFill: ImageVector
  get() {
    if (_StarFill != null) {
      return _StarFill!!
    }
    _StarFill = ImageVector.Builder(
      name = "StarFill",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 960f,
      viewportHeight = 960f
    ).apply {
      path(fill = SolidColor(Color(0xFFE8EAED))) {
        moveTo(233f, 840f)
        lineTo(298f, 559f)
        lineTo(80f, 370f)
        lineTo(368f, 345f)
        lineTo(480f, 80f)
        lineTo(592f, 345f)
        lineTo(880f, 370f)
        lineTo(662f, 559f)
        lineTo(727f, 840f)
        lineTo(480f, 691f)
        close()
      }
    }.build()

    return _StarFill!!
  }

@Suppress("ObjectPropertyName")
private var _StarFill: ImageVector? = null
