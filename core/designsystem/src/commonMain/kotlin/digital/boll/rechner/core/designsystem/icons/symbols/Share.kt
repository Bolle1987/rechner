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

val Symbols.Share: ImageVector by lazy {
  ImageVector.Builder("Share", 24.dp, 24.dp, 24f, 24f).apply {
    path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f) {
      moveTo(7.16f, 10.74f)
      lineTo(16.34f, 5.38f)
      moveTo(7.16f, 13.26f)
      lineTo(16.34f, 18.62f)
      for ((x, y) in listOf(5f to 12f, 18.5f to 4.12f, 18.5f to 19.88f)) {
        moveTo(x + 2.5f, y)
        curveToRelative(0f, 1.38f, -1.12f, 2.5f, -2.5f, 2.5f)
        curveToRelative(-1.38f, 0f, -2.5f, -1.12f, -2.5f, -2.5f)
        curveToRelative(0f, -1.38f, 1.12f, -2.5f, 2.5f, -2.5f)
        curveToRelative(1.38f, 0f, 2.5f, 1.12f, 2.5f, 2.5f)
        close()
      }
    }
  }.build()
}
