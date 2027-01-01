/*
 * Rechner
 * Copyright (c) 2027 Bolle (changes) - https://github.com/Bolle1987
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package digital.boll.rechner.core.navigation.deeplink

import com.eygraber.uri.Uri

internal class DeepLinkRequest(val uri: Uri) {
  /** A list of path segments */
  val pathSegments: List<String> = uri.pathSegments

  /** A map of query name to query value */
  val queries = buildMap {
    uri.getQueryParameterNames().forEach { argName ->
      this[argName] = uri.getQueryParameter(argName)!!
    }
  }
}
