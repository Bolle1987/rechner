/*
 * Unitto is a calculator for Android
 * Copyright (c) 2022-2025 Elshan Agaev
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

import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.os.SystemClock
import android.text.format.DateFormat
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.eygraber.uri.toKmpUri
import digital.boll.rechner.core.datastore.UserPreferencesRepository
import digital.boll.rechner.core.designsystem.HapticFeedbackManagerImpl
import digital.boll.rechner.core.designsystem.LocalHapticFeedbackManager
import digital.boll.rechner.core.designsystem.LocalIs24Hour
import digital.boll.rechner.core.designsystem.LocalLocale
import digital.boll.rechner.core.designsystem.LocalSquareKeys
import digital.boll.rechner.core.designsystem.LocalWindowSize
import digital.boll.rechner.core.navigation.LocalSettingsEdits
import digital.boll.rechner.core.navigation.Route
import digital.boll.rechner.core.navigation.SettingsStartRoute
import digital.boll.rechner.core.navigation.WidgetCalculations
import digital.boll.rechner.feature.glance.calculator.widgetCalculation
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.back_again_to_exit
import org.jetbrains.compose.resources.getString
import org.koin.core.component.get

internal class MainActivity : AppCompatActivity(), KoinComponent {
  private var is24Hour by mutableStateOf(true)
  private var navigationRequest by mutableIntStateOf(0)
  private var requestedRoute by mutableStateOf<Route?>(null)
  private var stoppedAtMs = 0L
  private var leavingForResult = false
  private var settingsExitDelay = UserPreferencesRepository.Defaults.settingsExitDelay
  private val settingsEdits = mutableSetOf<Any>()
  private var lastBackMs = 0L
  private var backHint: Toast? = null

  // Registered before the content, so every back handler of the screens comes first: this one only sees Back
  // when nothing is left to go back to.
  private val doubleBackToExit =
    object : OnBackPressedCallback(false) {
      override fun handleOnBackPressed() {
        val nowMs = SystemClock.elapsedRealtime()
        if (lastBackMs != 0L && nowMs - lastBackMs < DOUBLE_BACK_INTERVAL_MS) {
          backHint?.cancel()
          finish()
        } else {
          lastBackMs = nowMs
          backHint = Toast.makeText(this@MainActivity, exitHint, Toast.LENGTH_SHORT).also { it.show() }
        }
      }
    }
  private var exitHint = ""

  @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
  override fun onCreate(savedInstanceState: Bundle?) {
    enableEdgeToEdge()
    super.onCreate(savedInstanceState)
    stoppedAtMs = savedInstanceState?.getLong(KEY_STOPPED_AT_MS) ?: 0L
    navigationRequest = savedInstanceState?.getInt(KEY_NAVIGATION_REQUEST) ?: 0
    requestedRoute = if (navigationRequest != 0) routeFromIntent(intent) else null
    val deepLinkRoute = routeFromIntent(intent)
    if (savedInstanceState == null && intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY == 0) {
      openWidgetCalculation(intent)
    }
    val userPrefsRepository by inject<UserPreferencesRepository>()
    onBackPressedDispatcher.addCallback(this, doubleBackToExit)
    val startPrefs = runBlocking { userPrefsRepository.appPrefs.first() }
    settingsExitDelay = startPrefs.settingsExitDelay
    AppMotion.install(this, startPrefs.reduceMotion)
    requestedOrientation = orientation(startPrefs.portraitOnly)

    setContent {
      val prefs = userPrefsRepository.appPrefs.collectAsStateWithLifecycle(startPrefs).value
      SideEffect {
        AppMotion.mode = prefs.reduceMotion
        settingsExitDelay = prefs.settingsExitDelay
      }

      LaunchedEffect(prefs.portraitOnly) {
        requestedOrientation = orientation(prefs.portraitOnly)
      }

      LaunchedEffect(prefs.doubleBackToExit) {
        exitHint = getString(Res.string.back_again_to_exit)
        doubleBackToExit.isEnabled = prefs.doubleBackToExit
      }
      LaunchedEffect(prefs.keepScreenOn) {
        val keepScreenOn = prefs.keepScreenOn
        if (keepScreenOn) {
          this@MainActivity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
          this@MainActivity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
      }
      val view = LocalView.current
      val hapticFeedbackManager =
        remember(prefs.vibrationsEnabled) {
          HapticFeedbackManagerImpl(view, prefs.vibrationsEnabled)
        }

      CompositionLocalProvider(
        LocalSettingsEdits provides settingsEdits,
        LocalSquareKeys provides prefs.squareKeys,
        LocalWindowSize provides calculateWindowSizeClass(this@MainActivity),
        LocalHapticFeedbackManager provides hapticFeedbackManager,
        LocalIs24Hour provides is24Hour,
        LocalLocale provides LocalConfiguration.current.locales[0],
      ) {
        App(deepLinkRoute, prefs, navigationRequest, requestedRoute, userPrefsRepository, onPageChange = { lastBackMs = 0L })
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    val route = routeFromIntent(intent)
    if (route != null) {
      stoppedAtMs = 0L
      requestedRoute = route
      navigationRequest++
    }
    openWidgetCalculation(intent)
  }

  private fun openWidgetCalculation(intent: Intent) {
    lifecycleScope.launch {
      widgetCalculation(this@MainActivity, intent)?.let { get<WidgetCalculations>().send(it) }
    }
  }

  @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
  override fun startActivityForResult(intent: Intent, requestCode: Int, options: Bundle?) {
    super.startActivityForResult(intent, requestCode, options)
    leavingForResult = true
  }

  override fun onStop() {
    super.onStop()
    if (!leavingForResult && !isChangingConfigurations && settingsEdits.isEmpty()) {
      stoppedAtMs = SystemClock.elapsedRealtime()
    }
  }

  override fun onResume() {
    super.onResume()
    is24Hour = DateFormat.is24HourFormat(this)
    if (stoppedAtMs != 0L && settingsExitDelay.elapsed(SystemClock.elapsedRealtime() - stoppedAtMs)) {
      requestedRoute = null
      navigationRequest++
    }
    stoppedAtMs = 0L
    leavingForResult = false
  }

  override fun onSaveInstanceState(outState: Bundle) {
    outState.putLong(KEY_STOPPED_AT_MS, stoppedAtMs)
    outState.putInt(KEY_NAVIGATION_REQUEST, navigationRequest)
    super.onSaveInstanceState(outState)
  }

  private companion object {
    const val KEY_STOPPED_AT_MS = "stopped_at_ms"
    const val KEY_NAVIGATION_REQUEST = "navigation_request"
    const val DOUBLE_BACK_INTERVAL_MS = 2000L
  }

  private fun orientation(portraitOnly: Boolean) =
    if (portraitOnly) ActivityInfo.SCREEN_ORIENTATION_PORTRAIT else ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED

  private fun routeFromIntent(intent: Intent): Route? =
    if (intent.action == Intent.ACTION_APPLICATION_PREFERENCES) SettingsStartRoute
    else intent.data?.let { Route.extractRouteFromDeeplink(it.toKmpUri()) }
}
