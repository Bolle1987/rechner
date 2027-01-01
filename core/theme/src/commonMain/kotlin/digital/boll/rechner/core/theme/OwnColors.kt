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

package digital.boll.rechner.core.theme

enum class ColorSource(val code: String) {
  STANDARD("STANDARD"),
  PRIMARY("PRIMARY"),
  OWN("OWN"),
}

data class OwnColors(
  val background: Int,
  val textSource: ColorSource = ColorSource.STANDARD,
  val text: Int = 0xFFE3E2E8.toInt(),
  val primarySource: ColorSource = ColorSource.STANDARD,
  val primary: Int = 0xFF9E8BFF.toInt(),
  val subtitleSource: ColorSource = ColorSource.STANDARD,
  val subtitle: Int = 0xFFA1A1A1.toInt(),
  val titles: Boolean = false,
  val pageTitles: Boolean = false,
) {
  fun looksLike(other: OwnColors): Boolean = visible() == other.visible()

  private fun visible() =
    copy(
      text = if (textSource == ColorSource.OWN) text else 0,
      primary = if (primarySource == ColorSource.OWN) primary else 0,
      subtitle = if (subtitleSource == ColorSource.OWN) subtitle else 0,
    )

  companion object {
    val LIGHT = OwnColors(0xFFF3F3F3.toInt())
    val DARK = OwnColors(0xFF121318.toInt())
  }
}

data class OwnScheme(val name: String, val colors: OwnColors) {
  companion object {
    const val NAME_MAX_LENGTH = 40
  }
}

const val RECENT_COLORS = 5

fun recentColors(text: String?): List<Int> =
  text.orEmpty().split(',').filter(::isRecentColor).map { it.toInt(16) or 0xFF000000.toInt() }.distinct().take(RECENT_COLORS)

fun isRecentColor(code: String): Boolean = code.length == 6 && code.all { it in '0'..'9' || it in 'A'..'F' }

fun isOpaque(argb: Int): Boolean = argb ushr 24 == 0xFF
