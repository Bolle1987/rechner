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

package digital.boll.rechner.feature.settings.display

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs

const val PALETTE_COLUMNS = 6
const val PALETTE_MAIN_SHADE = 2

val PaletteHues: List<List<Int>> = listOf(
  listOf(0xE57373, 0xF44336, 0xD32F2F, 0xC62828, 0xB71C1C),
  listOf(0xF06292, 0xE91E63, 0xC2185B, 0xAD1457, 0x880E4F),
  listOf(0xBA68C8, 0x9C27B0, 0x7B1FA2, 0x6A1B9A, 0x4A148C),
  listOf(0x9575CD, 0x673AB7, 0x512DA8, 0x4527A0, 0x311B92),
  listOf(0x7986CB, 0x3F51B5, 0x303F9F, 0x283593, 0x1A237E),
  listOf(0x64B5F6, 0x2196F3, 0x1976D2, 0x1565C0, 0x0D47A1),
  listOf(0x4FC3F7, 0x03A9F4, 0x0288D1, 0x0277BD, 0x01579B),
  listOf(0x4DD0E1, 0x00BCD4, 0x0097A7, 0x00838F, 0x006064),
  listOf(0x4DB6AC, 0x009688, 0x00796B, 0x00695C, 0x004D40),
  listOf(0x81C784, 0x4CAF50, 0x388E3C, 0x2E7D32, 0x1B5E20),
  listOf(0xAED581, 0x8BC34A, 0x689F38, 0x558B2F, 0x33691E),
  listOf(0xDCE775, 0xCDDC39, 0xAFB42B, 0x9E9D24, 0x827717),
  listOf(0xFFF176, 0xFFEB3B, 0xFBC02D, 0xF9A825, 0xF57F17),
  listOf(0xFFD54F, 0xFFC107, 0xFFA000, 0xFF8F00, 0xFF6F00),
  listOf(0xFFB74D, 0xFF9800, 0xF57C00, 0xEF6C00, 0xE65100),
  listOf(0xFF8A65, 0xFF5722, 0xE64A19, 0xD84315, 0xBF360C),
  listOf(0xA1887F, 0x795548, 0x5D4037, 0x4E342E, 0x3E2723),
  listOf(0xE0E0E0, 0x9E9E9E, 0x616161, 0x424242, 0x212121),
).map { shades -> shades.map { it or (0xFF shl 24) } }

private const val GREY_SPREAD = 24

private class Tone(argb: Int) {
  private val red = argb shr 16 and 0xFF
  private val green = argb shr 8 and 0xFF
  private val blue = argb and 0xFF
  private val brightest = maxOf(red, green, blue)
  private val spread = brightest - minOf(red, green, blue)
  private val hue = when {
    spread == 0 -> 0f
    brightest == red -> (green - blue).toFloat() / spread
    brightest == green -> 2 + (blue - red).toFloat() / spread
    else -> 4 + (red - green).toFloat() / spread
  }
  private val saturation = if (brightest == 0) 0f else spread.toFloat() / brightest

  val grey = spread < GREY_SPREAD && saturation <= 0.5f

  fun distance(other: Tone): Float {
    val apart = abs(hue - other.hue).let { minOf(it, 6 - it) }
    val strength = saturation - other.saturation
    val light = (brightest - other.brightest) / 255f
    return apart * apart + (strength * strength + light * light) / 10
  }
}

fun nearestHue(argb: Int): Int {
  val wanted = Tone(argb)
  if (wanted.grey) return PaletteHues.lastIndex
  return (0 until PaletteHues.lastIndex).minBy { hue -> PaletteHues[hue].minOf { Tone(it).distance(wanted) } }
}

@Composable
fun ColorDots(colors: List<Int>, selected: Int?, size: Dp, modifier: Modifier = Modifier, onPick: (Int) -> Unit) {
  Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    colors.forEach { color ->
      val chosen = color == selected
      val scheme = MaterialTheme.colorScheme
      Box(
        Modifier.size(size).clip(CircleShape).background(Color(color))
          .border(if (chosen) 3.dp else 1.dp, if (chosen) scheme.onSurface else scheme.outlineVariant, CircleShape)
          .clickable { onPick(color) },
      )
    }
    repeat(PALETTE_COLUMNS - colors.size) { Spacer(Modifier.size(size)) }
  }
}
