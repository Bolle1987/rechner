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

package digital.boll.rechner.feature.glance.common

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import digital.boll.rechner.core.ui.KeyLabel
import kotlin.math.roundToInt

@Composable
internal fun keyText(text: String): ImageProvider = keyText(text, 1f)

@Composable
internal fun keyOperator(text: String): ImageProvider = keyText(text, KeyLabel.OPERATOR_SCALE)

@Composable
private fun keyText(text: String, scale: Float): ImageProvider {
  val side = (KEY_SIDE_DP * LocalContext.current.resources.displayMetrics.density).roundToInt()
  return ImageProvider(keyTextBitmap(text, scale, side))
}

private const val KEY_SIDE_DP = 24f
private const val REFERENCE = "0"
private const val REFERENCE_SIZE = 1000f
private const val DIGIT_HEIGHT = 0.56f
private const val MAX_WIDTH = 0.9f

private fun keyTextBitmap(text: String, scale: Float, side: Int): Bitmap {
  val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Typeface.DEFAULT }
  val digit = Rect()
  paint.textSize = REFERENCE_SIZE
  paint.getTextBounds(REFERENCE, 0, REFERENCE.length, digit)
  paint.textSize = REFERENCE_SIZE * side * DIGIT_HEIGHT / digit.height() * scale
  val maxWidth = side * MAX_WIDTH
  val width = paint.measureText(text)
  if (width > maxWidth) paint.textSize *= maxWidth / width
  val digitCenterAboveBaseline = -digit.exactCenterY() * paint.textSize / REFERENCE_SIZE
  val bitmap = Bitmap.createBitmap(side, side, Bitmap.Config.ALPHA_8)
  Canvas(bitmap)
    .drawText(
      text,
      (side - paint.measureText(text)) / 2,
      side / 2f + digitCenterAboveBaseline,
      paint,
    )
  return bitmap
}
