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

package digital.boll.rechner.core.navigation

import androidx.navigation3.runtime.NavKey
import com.eygraber.uri.Uri
import com.eygraber.uri.toKmpUri
import digital.boll.rechner.core.navigation.CalculatorStartRoute.serializer
import digital.boll.rechner.core.navigation.ConverterStartRoute.Companion.DEEP_LINK_PATTERN
import digital.boll.rechner.core.navigation.deeplink.DeepLinkMatcher
import digital.boll.rechner.core.navigation.deeplink.DeepLinkPattern
import digital.boll.rechner.core.navigation.deeplink.DeepLinkRequest
import digital.boll.rechner.core.navigation.deeplink.KeyDecoder
import kotlinx.serialization.Serializable

interface Route : NavKey {
  /** Identifier stored in preferences and launcher shortcuts. */
  val routeId: String

  companion object {
    /**
     * Extract [Route] from [uri]
     *
     * @return matched [Route] (using [DeepLinkPattern]) or null if no matches
     * @author https://github.com/android/nav3-recipes
     */
    fun extractRouteFromDeeplink(uri: Uri): Route? {
      val deepLinkPatterns: List<DeepLinkPattern<out Route>> =
        listOf(
          DeepLinkPattern(serializer(), deepLink(CalculatorStartRoute).toKmpUri()),
          DeepLinkPattern(
            ConverterStartRoute.serializer(),
            deepLink(ConverterStartRoute()).toKmpUri(),
          ),
          DeepLinkPattern(ConverterStartRoute.serializer(), (DEEP_LINK_PATTERN.toKmpUri())),
          DeepLinkPattern(
            DateCalculatorStartRoute.serializer(),
            deepLink(DateCalculatorStartRoute).toKmpUri(),
          ),
          DeepLinkPattern(TimeZoneStartRoute.serializer(), deepLink(TimeZoneStartRoute).toKmpUri()),
          DeepLinkPattern(BodyMassStartRoute.serializer(), deepLink(BodyMassStartRoute).toKmpUri()),
          DeepLinkPattern(PercentStartRoute.serializer(), deepLink(PercentStartRoute).toKmpUri()),
          DeepLinkPattern(GeometryStartRoute.serializer(), deepLink(GeometryStartRoute).toKmpUri()),
          DeepLinkPattern(NetworkStartRoute.serializer(), deepLink(NetworkStartRoute).toKmpUri()),
          DeepLinkPattern(SettingsStartRoute.serializer(), deepLink(SettingsStartRoute).toKmpUri()),
          DeepLinkPattern(InfoStartRoute.serializer(), deepLink(InfoStartRoute).toKmpUri()),
        )
      val request = DeepLinkRequest(uri)
      val match =
        deepLinkPatterns.firstNotNullOfOrNull { pattern ->
          DeepLinkMatcher(request, pattern).match()
        } ?: return null
      // leverage kotlinx.serialization's Decoder to decode
      // match result into a backstack key
      val deepLinkRoute = KeyDecoder(match.args).decodeSerializableValue(match.serializer)
      return deepLinkRoute
    }
  }
}

/** Special marker for top level routes */
interface TopLevelRoute : Route

interface SettingsPage : Route

@Serializable
data object CalculatorStartRoute : TopLevelRoute {
  override val routeId = "calculator_route"
}

@Serializable
data class ConverterStartRoute(val unitFromId: String = "", val unitToId: String = "") :
  TopLevelRoute {
  companion object {
    private const val ROUTE_ID = "converter_route"

    // parameter names must match with constructor
    fun generateRoute(unitFromId: String?, unitToId: String?) =
      "$NAVIGATION_BASE_URI/$ROUTE_ID?unitFromId=$unitFromId&unitToId=$unitToId"

    val DEEP_LINK_PATTERN =
      "$NAVIGATION_BASE_URI/$ROUTE_ID" +
        "?${ConverterStartRoute::unitFromId.name}={${ConverterStartRoute::unitFromId.name}}" +
        "&${ConverterStartRoute::unitToId.name}={${ConverterStartRoute::unitToId.name}}"
  }

  override val routeId = ROUTE_ID
}

@Serializable
data object DateCalculatorStartRoute : TopLevelRoute {
  override val routeId = "date_calculator_route"
}

@Serializable
data object TimeZoneStartRoute : TopLevelRoute {
  override val routeId = "time_zone_route"
}

@Serializable
data object BodyMassStartRoute : TopLevelRoute {
  override val routeId = "body_mass_route"
}

@Serializable
data object PercentStartRoute : TopLevelRoute {
  override val routeId = "percent_route"
}

@Serializable
data object GeometryStartRoute : TopLevelRoute {
  override val routeId = "geometry_route"
}

@Serializable
data object NetworkStartRoute : TopLevelRoute {
  override val routeId = "network_route"
}

@Serializable
data object SettingsStartRoute : TopLevelRoute, SettingsPage {
  override val routeId = "settings_route"
}

@Serializable
data object InfoStartRoute : TopLevelRoute, SettingsPage {
  override val routeId = "info_route"
}

val graphRoutes = (mainDrawerItems + additionalDrawerItems).map { it.topLevelRoute }

fun deepLink(graphRoute: TopLevelRoute): String = "$NAVIGATION_BASE_URI/${graphRoute.routeId}"

private const val NAVIGATION_BASE_URI = "app://digital.boll.rechner"
