/*
 * Copyright (c) 2027 Bolle - https://github.com/Bolle1987
 * This program is free software: you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation, version 3 of the License.
 * This program is distributed WITHOUT ANY WARRANTY. See <https://www.gnu.org/licenses/>.
 */
package digital.boll.rechner.core.navigation

import digital.boll.rechner.core.common.ShortcutSelection
import org.jetbrains.compose.resources.StringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.settings_title

private const val LAUNCHER_SETTINGS = "launcher_settings"

data class LauncherShortcutAction(val route: TopLevelRoute, val label: StringResource) {
  val id: String get() = if (route == SettingsStartRoute) LAUNCHER_SETTINGS else route.routeId
}

val launcherShortcutActions: List<LauncherShortcutAction> = listOf(
  LauncherShortcutAction(SettingsStartRoute, Res.string.settings_title),
) + listOf(
  CalculatorDrawerItem, ConverterDrawerItem, DateCalculatorDrawerItem, TimeZonesDrawerItem,
  PercentDrawerItem, GeometryDrawerItem, NetworkDrawerItem, BodyMassDrawerItem,
).map { LauncherShortcutAction(it.topLevelRoute, it.name) }

val defaultLauncherShortcuts = ShortcutSelection(
  order = launcherShortcutActions.map { it.id },
  enabled = setOf(LAUNCHER_SETTINGS, CalculatorStartRoute.routeId, ConverterStartRoute().routeId),
)
