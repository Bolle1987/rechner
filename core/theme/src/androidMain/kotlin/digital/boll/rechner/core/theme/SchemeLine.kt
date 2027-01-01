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

private const val MARKER = "bcolor"
private const val STANDARD = "standard"
private const val SYSTEM = "system"
private const val PRIMARY = "primary"

private val SPACES = Regex("\\s+")
private val START = Regex("\\b$MARKER(?=\\s*;)", RegexOption.IGNORE_CASE)
private val NAME = Regex("\\s*;([^;]*)")
private val VALUE = Regex("\\s*;\\s*([a-z]+)\\s*=\\s*#?([0-9a-z]*)", RegexOption.IGNORE_CASE)

private val WORDS = mapOf(
  "text" to setOf(STANDARD),
  "background" to emptySet<String>(),
  PRIMARY to setOf(SYSTEM),
  "subtitle" to setOf(STANDARD, PRIMARY),
  "titles" to setOf("on", "off"),
  "pagetitles" to setOf("on", "off"),
)

private fun colorOf(code: String): Int? =
  code.takeIf { it.length == 6 || it.length == 8 }?.toLongOrNull(16)?.let { it.toInt() or 0xFF000000.toInt() }

private fun valid(key: String, value: String) = value in WORDS.getValue(key) || key != "titles" && key != "pagetitles" && colorOf(value) != null

fun OwnScheme.toLine(): String {
  fun code(source: ColorSource, argb: Int, standard: String) = when (source) {
    ColorSource.STANDARD -> standard
    ColorSource.PRIMARY -> PRIMARY
    ColorSource.OWN -> "%06X".format(argb and 0xFFFFFF)
  }
  return listOf(
    MARKER,
    name.replace(';', ',').replace(SPACES, " "),
    "text=" + code(colors.textSource, colors.text, STANDARD),
    "background=" + code(ColorSource.OWN, colors.background, STANDARD),
    "$PRIMARY=" + code(colors.primarySource, colors.primary, SYSTEM),
    "subtitle=" + code(colors.subtitleSource, colors.subtitle, STANDARD),
    "titles=" + if (colors.titles) "on" else "off",
    "pageTitles=" + if (colors.pageTitles) "on" else "off",
  ).joinToString(";")
}

class SchemeLine private constructor(val text: String, val name: String, private val values: Map<String, String>) {
  val complete: Boolean get() = values.keys == WORDS.keys

  fun colors(current: OwnColors): OwnColors {
    fun color(key: String, old: Int) = values[key]?.let(::colorOf) ?: old
    fun source(key: String, old: ColorSource) = when (values[key]) {
      null -> old
      STANDARD, SYSTEM -> ColorSource.STANDARD
      PRIMARY -> ColorSource.PRIMARY
      else -> ColorSource.OWN
    }
    return OwnColors(
      color("background", current.background),
      source("text", current.textSource), color("text", current.text),
      source(PRIMARY, current.primarySource), color(PRIMARY, current.primary),
      source("subtitle", current.subtitleSource), color("subtitle", current.subtitle),
      values["titles"]?.let { it == "on" } ?: current.titles,
      values["pagetitles"]?.let { it == "on" } ?: current.pageTitles,
    )
  }

  companion object {
    fun find(text: String): SchemeLine? = START.findAll(text).firstNotNullOfOrNull { read(text, it.range.first, it.range.last + 1) }

    private fun read(text: String, start: Int, afterMarker: Int): SchemeLine? {
      var end = afterMarker
      var name = ""
      if (VALUE.matchAt(text, end)?.groupValues?.get(1)?.lowercase() !in WORDS) {
        val match = NAME.matchAt(text, end) ?: return null
        name = match.groupValues[1].replace(SPACES, " ").trim().take(OwnScheme.NAME_MAX_LENGTH).trim()
        end = match.range.last + 1
      }
      val values = HashMap<String, String>()
      while (true) {
        val match = VALUE.matchAt(text, end) ?: break
        val (key, value) = match.groupValues.drop(1).map { it.lowercase() }
        if (key in WORDS && valid(key, value)) values[key] = value
        end = match.range.last + 1
      }
      return if (values.isEmpty()) null else SchemeLine(text.substring(start, end), name, values)
    }
  }
}

fun freeName(name: String, taken: List<String>): String {
  fun free(candidate: String) = taken.none { it.equals(candidate, ignoreCase = true) }
  return generateSequence(1) { it + 1 }
    .map { number -> if (number == 1) name else " ($number)".let { name.take(OwnScheme.NAME_MAX_LENGTH - it.length).trim() + it } }
    .first(::free)
}
