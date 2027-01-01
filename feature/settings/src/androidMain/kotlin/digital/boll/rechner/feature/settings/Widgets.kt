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

package digital.boll.rechner.feature.settings

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent

internal fun updateWidgets(context: Context) {
  val manager = AppWidgetManager.getInstance(context)
  for (receiver in WIDGET_RECEIVERS) {
    val component = ComponentName(context, receiver)
    val ids = manager.getAppWidgetIds(component)
    if (ids.isEmpty()) continue
    context.sendBroadcast(
      Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
        .setComponent(component)
        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
    )
  }
}

private val WIDGET_RECEIVERS =
  listOf(
    "digital.boll.rechner.feature.glance.converter.ConverterWidgetReceiver",
    "digital.boll.rechner.feature.glance.calculator.CalculatorWidgetReceiver",
  )
