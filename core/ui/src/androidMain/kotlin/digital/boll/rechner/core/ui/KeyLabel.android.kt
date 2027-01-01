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

package digital.boll.rechner.core.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.Rect

internal actual fun systemDigitBounds(fontPx: Float): Rect {
  val paint = Paint().apply {
    typeface = Typeface.DEFAULT
    textSize = fontPx
  }
  val bounds = android.graphics.Rect()
  paint.getTextBounds("0", 0, 1, bounds)
  return Rect(
    bounds.left.toFloat(),
    bounds.top.toFloat(),
    bounds.right.toFloat(),
    bounds.bottom.toFloat(),
  )
}
