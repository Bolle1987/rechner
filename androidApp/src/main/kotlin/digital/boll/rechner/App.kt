/*
 * Unitto is a calculator for Android
 * Copyright (c) 2023-2025 Elshan Agaev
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

package digital.boll.rechner

import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import digital.boll.rechner.core.datastore.AppPreferences
import digital.boll.rechner.core.designsystem.theme.isDark
import digital.boll.rechner.core.navigation.Route
import digital.boll.rechner.core.navigation.SettingsPage
import digital.boll.rechner.core.navigation.SettingsStartRoute
import digital.boll.rechner.core.navigation.launcherShortcutLimit
import digital.boll.rechner.core.navigation.publishLauncherShortcuts
import digital.boll.rechner.core.datastore.UserPreferencesRepository
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import digital.boll.rechner.core.theme.RechnerTheme
import digital.boll.rechner.core.theme.dark
import digital.boll.rechner.feature.glance.common.rememberThemeController

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ComponentActivity.App(
  deepLinkRoute: Route?,
  prefs: AppPreferences,
  navigationRequest: Int,
  requestedRoute: Route?,
  shortcutPreferences: UserPreferencesRepository,
  onPageChange: () -> Unit,
) {
  val themeController = rememberThemeController(prefs)
  RechnerTheme(themeController = themeController, motionScheme = MotionScheme.expressive()) {
    val context = LocalContext.current
    val backgroundColor = MaterialTheme.colorScheme.surfaceContainer
    val isDarkThemeEnabled = prefs.activeOwnColors?.dark ?: backgroundColor.isDark()
    val shortcutGraphite = shortcutPreferences.shortcutGraphitePrefs.collectAsStateWithLifecycle(null).value
    val shortcutSelection = shortcutPreferences.launcherShortcutsPrefs.collectAsStateWithLifecycle(null).value
    val locale = LocalConfiguration.current.locales.toLanguageTags()
    val shortcutIds = shortcutSelection?.activeIds(launcherShortcutLimit(context))
    LaunchedEffect(shortcutIds, shortcutGraphite, locale, prefs.theme, prefs.customColor) {
      if (shortcutGraphite != null) shortcutSelection?.let { publishLauncherShortcuts(context, it, shortcutGraphite) }
    }
    val startRoutes =
      when (deepLinkRoute) {
        null -> arrayOf(prefs.startingScreen)
        is SettingsPage -> arrayOf(prefs.startingScreen, deepLinkRoute)
        else -> arrayOf(deepLinkRoute)
      }
    val backStack = rememberNavBackStack(*startRoutes)
    LaunchedEffect(backStack.lastOrNull()) { onPageChange() }
    var handledNavigationRequest by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(navigationRequest, requestedRoute) {
      if (navigationRequest != handledNavigationRequest) {
        backStack.open(requestedRoute)
        handledNavigationRequest = navigationRequest
      }
    }
    MainAppContent(
      backStack = backStack,
      menuTools = prefs.menuTools,
      menuIcons = prefs.menuIcons,
      titleDivider = prefs.titleDivider,
      pageTitles = prefs.activeOwnColors?.pageTitles ?: prefs.pageTitles,
      themeController = themeController,
    )

    LaunchedEffect(prefs.theme, prefs.background, prefs.activeOwnColors) {
      applyStartWindow(prefs.theme, prefs.background, prefs.activeOwnColors)
    }

    DisposableEffect(isDarkThemeEnabled) {
      applyEdgeToEdgeTheming(isDarkThemeEnabled)
      onDispose {}
    }
  }
}

private fun NavBackStack<NavKey>.open(route: Route?) {
  when (route) {
    null -> while (size > 1 && last() is SettingsPage) removeAt(lastIndex)
    SettingsStartRoute -> if (last() !is SettingsPage) add(route)
    else -> {
      val root = first()
      removeAll { it != root }
      if (root != route) add(route)
    }
  }
}

private fun ComponentActivity.applyEdgeToEdgeTheming(isDarkThemeEnabled: Boolean) {
  val transparent = android.graphics.Color.TRANSPARENT
  val style =
    if (isDarkThemeEnabled) SystemBarStyle.dark(transparent) else SystemBarStyle.light(transparent, transparent)
  enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
}
