/*
 * Unitto is a calculator for Android
 * Copyright (c) 2023-2026 Elshan Agaev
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

package digital.boll.rechner.feature.settings.navigation

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.NavDisplay
import digital.boll.rechner.core.designsystem.stackedTransition
import digital.boll.rechner.core.navigation.LocalNavigator
import digital.boll.rechner.core.navigation.SettingsPage
import digital.boll.rechner.core.navigation.SettingsStartRoute
import digital.boll.rechner.feature.settings.SettingsRoute
import digital.boll.rechner.feature.settings.calculator.CalculatorSettingsRoute
import digital.boll.rechner.feature.settings.components.SettingsLook
import digital.boll.rechner.feature.settings.keyboard.KeyboardRoute
import digital.boll.rechner.feature.settings.converter.ConverterSettingsRoute
import digital.boll.rechner.feature.settings.formatting.FormattingRoute
import digital.boll.rechner.feature.settings.startingscreen.StartingScreenRoute
import digital.boll.rechner.feature.settings.unitgroups.UnitGroupsRoute
import digital.boll.rechner.core.theme.ThemeController
import kotlinx.serialization.Serializable
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.module.Module
import org.koin.dsl.navigation3.navigation

fun NavBackStack<NavKey>.navigateToUnitGroups() = add(UnitGroupRoute)

val LocalThemeController =
  staticCompositionLocalOf<ThemeController> { error("LocalThemeController not provided") }

@OptIn(KoinExperimentalAPI::class)
fun Module.settingNavigation() {
  navigation<SettingsStartRoute> {
    val navigator = LocalNavigator.current
    SettingsLook {
      SettingsRoute(openDrawer = navigator::openDrawer, navControllerAction = navigator::goTo)
    }
  }
  navigation<StartingScreenRoute>(metadata = NavDisplay.stackedTransition()) {
    val navigator = LocalNavigator.current
    SettingsLook { StartingScreenRoute(navigateUp = navigator::goBack) }
  }
  navigation<FormattingRoute>(metadata = NavDisplay.stackedTransition()) {
    val navigator = LocalNavigator.current
    SettingsLook { FormattingRoute(navigateUpAction = navigator::goBack) }
  }
  navigation<KeyboardRoute>(metadata = NavDisplay.stackedTransition()) {
    val navigator = LocalNavigator.current
    SettingsLook { KeyboardRoute(navigateUp = navigator::goBack) }
  }
  navigation<CalculatorSettingsRoute>(metadata = NavDisplay.stackedTransition()) {
    val navigator = LocalNavigator.current
    SettingsLook { CalculatorSettingsRoute(navigateUpAction = navigator::goBack) }
  }
  navigation<ConverterSettingsRoute>(metadata = NavDisplay.stackedTransition()) {
    val navigator = LocalNavigator.current
    SettingsLook {
      ConverterSettingsRoute(
        navigateUpAction = navigator::goBack,
        navigateToUnitsGroup = { navigator.goTo(UnitGroupRoute) },
      )
    }
  }
  navigation<UnitGroupRoute>(metadata = NavDisplay.stackedTransition()) {
    val navigator = LocalNavigator.current
    SettingsLook { UnitGroupsRoute(navigateUpAction = navigator::goBack) }
  }
  backupNavigation()
}

internal expect fun Module.backupNavigation()

@Serializable
internal data object DisplayRoute : SettingsPage {
  override val routeId = "display_route"
}

@Serializable
internal data object KeyboardRoute : SettingsPage {
  override val routeId = "keyboard_route"
}

@Serializable
internal data object StartingScreenRoute : SettingsPage {
  override val routeId = "starting_screen_route"
}

@Serializable
internal data object FormattingRoute : SettingsPage {
  override val routeId = "formatting_route"
}

@Serializable
internal data object CalculatorSettingsRoute : SettingsPage {
  override val routeId = "calculator_settings_route"
}

@Serializable
internal data object ConverterSettingsRoute : SettingsPage {
  override val routeId = "converter_settings_route"
}

@Serializable
internal data object UnitGroupRoute : SettingsPage {
  override val routeId = "unit_group_route"
}

@Serializable
internal data object BackupRoute : SettingsPage {
  override val routeId = "backup_route"
}

@Serializable
internal data object LauncherShortcutsRoute : SettingsPage {
  override val routeId = "launcher_shortcuts_route"
}
