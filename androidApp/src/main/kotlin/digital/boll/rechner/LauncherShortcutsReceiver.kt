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

package digital.boll.rechner

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import digital.boll.rechner.core.datastore.UserPreferencesRepository
import digital.boll.rechner.core.navigation.publishLauncherShortcuts
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class LauncherShortcutsReceiver : BroadcastReceiver(), KoinComponent {
  private val preferences by inject<UserPreferencesRepository>()

  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != Intent.ACTION_LOCALE_CHANGED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
    val result = goAsync()
    val appContext = context.applicationContext
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val selection = preferences.launcherShortcutsPrefs.first()
        val graphite = preferences.shortcutGraphitePrefs.first()
        publishLauncherShortcuts(appContext, selection, graphite)
      } finally {
        result.finish()
      }
    }
  }
}
