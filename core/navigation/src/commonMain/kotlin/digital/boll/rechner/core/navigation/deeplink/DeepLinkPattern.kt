/*
 * Unitto is a calculator for Android
 * Copyright (c) 2025 Elshan Agaev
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

import androidx.navigation3.runtime.NavKey
import com.eygraber.uri.Uri
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.SerialKind

/**
 * Parses a supported deep link and stores its path and query metadata. Argument names must match
 * the serialized properties of [T].
 *
 * One [DeepLinkPattern] should be created for each supported deeplink. This means if [T] supports
 * two deeplink patterns:
 * ```
 *  val deeplink1 = www.nav3recipes.com/home
 *  val deeplink2 = www.nav3recipes.com/profile/{userId}
 *  ```
 *
 * Then two [DeepLinkPattern] should be created
 *
 * ```
 * val parsedDeeplink1 = DeepLinkPattern(T.serializer(), deeplink1)
 * val parsedDeeplink2 = DeepLinkPattern(T.serializer(), deeplink2)
 * ```
 *
 * This implementation assumes a few things:
 * 1. all path arguments are required/non-nullable - partial path matches will be considered a
 *    non-match
 * 2. all query arguments are optional by way of nullable/has default value
 *
 * @param T the backstack key type that supports the deeplinking of [uriPattern]
 * @param serializer the serializer of [T]
 * @param uriPattern the supported deeplink's uri pattern, i.e. "abc.com/home/{pathArg}"
 */
internal class DeepLinkPattern<T : NavKey>(val serializer: KSerializer<T>, val uriPattern: Uri) {

  private val pathArgument = Regex("""\{([^{}]+)\}""")

  val pathSegments: List<PathSegment> = uriPattern.pathSegments.map { segment ->
    val argument = pathArgument.matchEntire(segment)?.groupValues?.get(1)
    if (argument == null) {
      PathSegment(segment, false, getTypeParser(PrimitiveKind.STRING))
    } else {
      PathSegment(argument, true, argumentParser(argument))
    }
  }

  val queryValueParsers: Map<String, TypeParser> =
    uriPattern.getQueryParameterNames().associateWith(::argumentParser)

  private fun argumentParser(name: String): TypeParser {
    val descriptor = serializer.descriptor
    return getTypeParser(descriptor.getElementDescriptor(descriptor.getElementIndex(name)).kind)
  }

  /** Metadata about a supported path segment */
  class PathSegment(val stringValue: String, val isParamArg: Boolean, val typeParser: TypeParser)
}

/** Parses a String into a Serializable Primitive */
private typealias TypeParser = (String) -> Any

private fun getTypeParser(kind: SerialKind): TypeParser {
  return when (kind) {
    PrimitiveKind.STRING -> Any::toString
    PrimitiveKind.INT -> String::toInt
    PrimitiveKind.BOOLEAN -> String::toBoolean
    PrimitiveKind.BYTE -> String::toByte
    PrimitiveKind.DOUBLE -> String::toDouble
    PrimitiveKind.FLOAT -> String::toFloat
    PrimitiveKind.LONG -> String::toLong
    PrimitiveKind.SHORT -> String::toShort
    else -> throw IllegalArgumentException("Unsupported deep link argument type: $kind")
  }
}
