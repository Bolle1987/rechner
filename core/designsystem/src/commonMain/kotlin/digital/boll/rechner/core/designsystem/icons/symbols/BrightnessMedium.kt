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
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

// Vector path: Material Icons BrightnessMedium (Apache-2.0).
val Symbols.BrightnessMedium: ImageVector
  get() {
    if (_BrightnessMedium == null) {
      _BrightnessMedium = ImageVector.Builder(
        name = "BrightnessMedium",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
      ).addPath(
        addPathNodes(
        "M20.0,15.31 L23.31,12.0 L20.0,8.69 L20.0,4.0 h-4.69 L12.0,0.69 L8.69,4.0 L4.0,4.0 v4.69 " +
        "L0.69,12.0 L4.0,15.31 L4.0,20.0 h4.69 L12.0,23.31 L15.31,20.0 L20.0,20.0 v-4.69 Z " +
        "M18.0,14.48 L18.0,18.0 h-3.52 L12.0,20.48 L9.52,18.0 L6.0,18.0 v-3.52 L3.52,12.0 L6.0,9.52 " +
        "L6.0,6.0 h3.52 L12.0,3.52 L14.48,6.0 L18.0,6.0 v3.52 L20.48,12.0 L18.0,14.48 Z " +
        "M12.0,6.0 v12.0 c3.31,0.0 6.0,-2.69 6.0,-6.0 s-2.69,-6.0 -6.0,-6.0 Z"
        ),
        fill = SolidColor(Color.White),
      ).build()
    }
    return _BrightnessMedium!!
  }

@Suppress("ObjectPropertyName")
private var _BrightnessMedium: ImageVector? = null
