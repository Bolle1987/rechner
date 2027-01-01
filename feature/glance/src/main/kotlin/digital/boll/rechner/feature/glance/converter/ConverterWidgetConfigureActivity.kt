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

package digital.boll.rechner.feature.glance.converter

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.rememberNavBackStack
import digital.boll.rechner.core.datastore.UserPreferencesRepository
import digital.boll.rechner.core.designsystem.theme.isDark
import digital.boll.rechner.core.theme.RechnerTheme
import digital.boll.rechner.core.theme.dark
import digital.boll.rechner.feature.glance.common.rememberThemeController
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

internal class ConverterWidgetConfigureActivity : AppCompatActivity(), KoinComponent {
  private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

  @OptIn(ExperimentalMaterial3ExpressiveApi::class)
  override fun onCreate(savedInstanceState: Bundle?) {
    enableEdgeToEdge()
    super.onCreate(savedInstanceState)

    setCancellationResult()
    appWidgetId = extractAppWidgetId()
    if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
      finish()
      return
    }

    val userPrefsRepository by inject<UserPreferencesRepository>()
    val startPrefs = runBlocking { userPrefsRepository.appPrefs.first() }
    requestedOrientation = orientation(startPrefs.portraitOnly)

    setContent {
      val prefs = userPrefsRepository.appPrefs.collectAsStateWithLifecycle(startPrefs).value
      RechnerTheme(rememberThemeController(prefs)) {
        val dark = prefs.activeOwnColors?.dark ?: MaterialTheme.colorScheme.surfaceContainer.isDark()
        LaunchedEffect(dark) {
          val bars =
            if (dark) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
          enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        }
        val backStack = rememberNavBackStack(ConverterWidgetConfigureStartRoute(appWidgetId))
        val coroutineScope = rememberCoroutineScope()
        ConverterWidgetConfigureNavigation(
          backStack = backStack,
          onDone = {
            val context = this
            val manager = GlanceAppWidgetManager(this)
            val glanceId = manager.getGlanceIdBy(appWidgetId)
            val widget = ConverterWidget()
            coroutineScope.launch { widget.update(context, glanceId) }
            val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            setResult(RESULT_OK, resultValue)
            finish()
          },
        )
      }
    }
  }

  private fun orientation(portraitOnly: Boolean) =
    if (portraitOnly) ActivityInfo.SCREEN_ORIENTATION_PORTRAIT else ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED

  private fun setCancellationResult() {
    // Cancel widget placement in case user leaves this activity
    val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
    setResult(RESULT_CANCELED, resultValue)
  }

  private fun extractAppWidgetId(): Int {
    return intent
      ?.extras
      ?.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
      ?: AppWidgetManager.INVALID_APPWIDGET_ID
  }
}
