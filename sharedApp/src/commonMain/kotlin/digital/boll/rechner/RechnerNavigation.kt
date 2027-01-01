/*
 * Unitto is a calculator for Android
 * Copyright (c) 2025-2026 Elshan Agaev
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

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import digital.boll.rechner.core.navigation.DrawerItem
import digital.boll.rechner.core.navigation.LocalNavigator
import digital.boll.rechner.core.navigation.Navigator
import digital.boll.rechner.core.navigation.SettingsPage
import digital.boll.rechner.core.navigation.TopLevelRoute
import digital.boll.rechner.core.navigation.additionalDrawerItems
import digital.boll.rechner.core.theme.ThemeController
import digital.boll.rechner.core.ui.LocalMenuIcons
import digital.boll.rechner.core.ui.LocalPageTitles
import digital.boll.rechner.core.ui.LocalTitleDivider
import digital.boll.rechner.core.ui.BackHandler
import digital.boll.rechner.core.ui.NavigationDrawer
import digital.boll.rechner.core.ui.RechnerDrawerState
import digital.boll.rechner.core.ui.RechnerDrawerValue
import digital.boll.rechner.core.ui.rememberRechnerDrawerState
import digital.boll.rechner.feature.settings.components.settingsPageColor
import digital.boll.rechner.feature.settings.navigation.LocalThemeController
import digital.boll.rechner.feature.settings.navigation.navigateToUnitGroups
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import org.koin.compose.navigation3.koinEntryProvider
import org.koin.core.annotation.KoinExperimentalAPI

@Composable
fun MainAppContent(
  backStack: NavBackStack<NavKey>,
  menuTools: List<DrawerItem>,
  menuIcons: Boolean,
  titleDivider: Boolean,
  pageTitles: Boolean,
  themeController: ThemeController,
) {
  val drawerScope = rememberCoroutineScope()
  val drawerState = rememberRechnerDrawerState(RechnerDrawerValue.CLOSED)

  LaunchedEffect(backStack, drawerState) {
    snapshotFlow { backStack.lastOrNull() }.drop(1).collect { drawerState.close() }
  }

  val currentRoute = backStack.lastOrNull()
  val currentTopLevelRoute = remember(currentRoute) { backStack.currentTopLevelRoute() }
  // allow opening drawer only when at top level route
  val gesturesEnabled = remember(currentRoute) { currentRoute is TopLevelRoute }
  // Descendant scaffolds see these insets as consumed; union lets the keyboard and the
  // navigation bar share their maximum instead of adding up.
  val contentInsets = WindowInsets.safeDrawing.union(WindowInsets.ime)
    .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
  val pageColor = if (currentRoute is SettingsPage) settingsPageColor() else MaterialTheme.colorScheme.surfaceContainer

  CompositionLocalProvider(
    LocalMenuIcons provides menuIcons,
    LocalPageTitles provides pageTitles,
    LocalTitleDivider provides titleDivider,
  ) {
    NavigationDrawer(
      modifier = Modifier.background(pageColor).windowInsetsPadding(contentInsets),
      state = drawerState,
      gesturesEnabled = gesturesEnabled,
      mainTabs = menuTools,
      additionalTabs = additionalDrawerItems,
      currentDestination = currentTopLevelRoute,
      onItemClick = { destination ->
        drawerScope.launch { drawerState.close() }
        navigateToTab(destination, backStack)
      },
    ) {
      RechnerNavigation(
        backStack = backStack,
        themeController = themeController,
        drawerState = drawerState,
        pageColor = pageColor,
      )
    }
  }
}

@OptIn(KoinExperimentalAPI::class)
@Composable
private fun RechnerNavigation(
  backStack: NavBackStack<NavKey>,
  themeController: ThemeController,
  drawerState: RechnerDrawerState,
  pageColor: Color,
) {
  val drawerScope = rememberCoroutineScope()
  val navigator =
    remember(backStack, drawerState) {
      Navigator(
        backStack = backStack,
        openDrawerAction = { drawerScope.launch { drawerState.open() } },
        navigateToUnitGroupsAction = backStack::navigateToUnitGroups,
      )
    }
  CompositionLocalProvider(
    LocalNavigator provides navigator,
    LocalThemeController provides themeController,
  ) {
    NavDisplay(
      modifier = Modifier.background(pageColor),
      backStack = backStack,
      popTransitionSpec = { fadeIn() togetherWith fadeOut() },
      transitionSpec = { fadeIn() togetherWith fadeOut() },
      predictivePopTransitionSpec = { fadeIn() togetherWith fadeOut() },
      entryDecorators =
        listOf(
          rememberSaveableStateHolderNavEntryDecorator(),
          rememberViewModelStoreNavEntryDecorator(),
          rememberDrawerCloseGestureNavEntryDecorator(drawerState, drawerScope),
        ),
      entryProvider = koinEntryProvider(),
    )
  }
}

private fun NavBackStack<NavKey>.currentTopLevelRoute(): TopLevelRoute? =
  this.lastOrNull { it is TopLevelRoute } as? TopLevelRoute

@Composable
private fun <T : Any> rememberDrawerCloseGestureNavEntryDecorator(
  drawerState: RechnerDrawerState,
  coroutineScope: CoroutineScope,
): DrawerCloseGestureNavEntryDecorator<T> =
  remember(drawerState, coroutineScope) {
    DrawerCloseGestureNavEntryDecorator(drawerState, coroutineScope)
  }

private class DrawerCloseGestureNavEntryDecorator<T : Any>(
  drawerState: RechnerDrawerState,
  coroutineScope: CoroutineScope,
) :
  NavEntryDecorator<T>(
    decorate = { entry ->
      entry.Content()
      // must be composed after Content to override any BackHandler that was composed before it
      BackHandler(drawerState.isOpen) { coroutineScope.launch { drawerState.close() } }
    }
  )
