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

package digital.boll.rechner.feature.settings.startingscreen

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import digital.boll.rechner.core.navigation.addShortcut
import kotlinx.coroutines.launch

@Composable
internal actual fun rememberToolShortcuts(): ToolShortcuts {
  val coroutineScope = rememberCoroutineScope()
  val context = LocalContext.current
  val repository: digital.boll.rechner.core.datastore.UserPreferencesRepository = org.koin.compose.koinInject()
  val graphite = repository.shortcutGraphitePrefs.collectAsStateWithLifecycle(true).value
  return remember(context, coroutineScope, graphite) {
    ToolShortcuts(
      pin = { tool -> coroutineScope.launch { tool.addShortcut(context, graphite) } },
    )
  }
}
