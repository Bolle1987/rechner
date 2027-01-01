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

import org.json.JSONException
import org.json.JSONObject

fun OwnScheme.encode(): String =
  JSONObject()
    .put("name", name)
    .put("background", colors.background)
    .put("textSource", colors.textSource.code)
    .put("text", colors.text)
    .put("primarySource", colors.primarySource.code)
    .put("primary", colors.primary)
    .put("subtitleSource", colors.subtitleSource.code)
    .put("subtitle", colors.subtitle)
    .put("titles", colors.titles)
    .put("pageTitles", colors.pageTitles)
    .toString()

fun OwnScheme.Companion.decode(text: String): OwnScheme? =
  try {
    val json = JSONObject(text)
    fun color(key: String) = json.getInt(key).takeIf(::isOpaque) ?: throw JSONException(key)
    fun source(key: String) =
      json.getString(key).let { code -> ColorSource.entries.find { it.code == code } } ?: throw JSONException(key)
    OwnScheme(
      json.getString("name").trim().take(NAME_MAX_LENGTH).ifEmpty { throw JSONException("name") },
      OwnColors(
        color("background"),
        source("textSource"),
        color("text"),
        source("primarySource"),
        color("primary"),
        source("subtitleSource"),
        color("subtitle"),
        json.getBoolean("titles"),
        json.optBoolean("pageTitles"),
      ),
    )
  } catch (_: JSONException) {
    null
  }
