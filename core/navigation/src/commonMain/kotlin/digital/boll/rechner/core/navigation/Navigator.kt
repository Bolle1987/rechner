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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

val LocalNavigator = staticCompositionLocalOf<Navigator> { error("No LocalNavigator provided") }
val LocalSettingsEdits = staticCompositionLocalOf<MutableSet<Any>?> { null }

@Composable
fun KeepSettingsOpen() {
  val edits = LocalSettingsEdits.current ?: return
  DisposableEffect(edits) {
    val token = Any()
    edits.add(token)
    onDispose { edits.remove(token) }
  }
}

class Navigator(
  val backStack: NavBackStack<NavKey>,
  private val openDrawerAction: () -> Unit = {},
  private val navigateToUnitGroupsAction: () -> Unit = {},
  private val onDoneAction: () -> Unit = {},
) {
  fun goTo(destination: Route) {
    if (destination != backStack.lastOrNull()) backStack.add(destination)
  }

  fun goBack() = backStack.removeLastOrNull()

  fun openDrawer() = openDrawerAction()

  fun navigateToUnitGroups() = navigateToUnitGroupsAction()

  fun onDone() = onDoneAction()
}
