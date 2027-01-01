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

package digital.boll.rechner.feature.settings.navigation

import androidx.navigation3.ui.NavDisplay
import android.app.Activity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import digital.boll.rechner.core.navigation.InfoStartRoute
import digital.boll.rechner.core.designsystem.stackedTransition
import digital.boll.rechner.core.navigation.LocalNavigator
import digital.boll.rechner.feature.settings.backup.BackupRoute
import digital.boll.rechner.feature.settings.components.SettingsLook
import digital.boll.rechner.feature.settings.components.pageColor
import digital.boll.rechner.feature.settings.about.AboutDialog
import digital.boll.rechner.feature.settings.about.rememberDiagnosis
import digital.boll.rechner.feature.settings.display.DisplayRoute
import digital.boll.rechner.feature.settings.shortcuts.LauncherShortcutsRoute
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.module.Module
import org.koin.dsl.navigation3.navigation

@OptIn(KoinExperimentalAPI::class)
internal actual fun Module.backupNavigation() {
  navigation<DisplayRoute>(metadata = NavDisplay.stackedTransition()) {
    val navigator = LocalNavigator.current
    SettingsLook {
      DisplayRoute(navigateUp = navigator::goBack, themeController = LocalThemeController.current)
    }
  }
  navigation<BackupRoute>(metadata = NavDisplay.stackedTransition()) {
    val navigator = LocalNavigator.current
    SettingsLook { BackupRoute(navigateUpAction = navigator::goBack) }
  }
  navigation<LauncherShortcutsRoute>(metadata = NavDisplay.stackedTransition()) {
    val navigator = LocalNavigator.current
    SettingsLook { LauncherShortcutsRoute(navigateUp = navigator::goBack) }
  }
  navigation<InfoStartRoute>(metadata = NavDisplay.stackedTransition()) {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    SettingsLook {
      Box(Modifier.fillMaxSize().background(pageColor()))
      val diagnosis = rememberDiagnosis()
      AboutDialog(diagnosis, onDismiss = {
        if (navigator.backStack.size > 1) navigator.goBack() else (context as? Activity)?.finish()
      })
      diagnosis.messages()
    }
  }
}
