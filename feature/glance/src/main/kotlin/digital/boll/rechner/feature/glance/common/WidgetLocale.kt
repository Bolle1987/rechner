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

package digital.boll.rechner.feature.glance.common

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.LocaleList
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import digital.boll.rechner.feature.glance.calculator.CalculatorWidget
import digital.boll.rechner.feature.glance.converter.ConverterWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private const val WIDGET_LOCALE_PREFS = "widget_locale"
private const val KEY_WIDGET_LOCALES = "locales"

internal val KEY_REDRAW_AT_MS = longPreferencesKey("redraw_at_ms")

private fun storedLocales(context: Context) =
  context.getSharedPreferences(WIDGET_LOCALE_PREFS, Context.MODE_PRIVATE)

suspend fun redrawWidgetsIfLocaleChanged(context: Context) {
  if (storedLocales(context).getString(KEY_WIDGET_LOCALES, null) != LocaleList.getDefault().toLanguageTags()) {
    redrawWidgets(context)
  }
}

private suspend fun redrawWidgets(context: Context) {
  storedLocales(context).edit().putString(KEY_WIDGET_LOCALES, LocaleList.getDefault().toLanguageTags()).apply()
  val manager = GlanceAppWidgetManager(context)
  val redrawAtMs = System.currentTimeMillis()
  for (widget in listOf(CalculatorWidget(), ConverterWidget())) {
    for (id in manager.getGlanceIds(widget.javaClass)) {
      updateAppWidgetState(context, id) { it[KEY_REDRAW_AT_MS] = redrawAtMs }
      widget.update(context, id)
    }
  }
}

class WidgetLocaleReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != Intent.ACTION_LOCALE_CHANGED) return
    val result = goAsync()
    val appContext = context.applicationContext
    CoroutineScope(Dispatchers.IO).launch {
      try {
        redrawWidgets(appContext)
      } finally {
        result.finish()
      }
    }
  }
}
