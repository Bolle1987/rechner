/*
 * Copyright (c) 2027 Bolle - https://github.com/Bolle1987
 * This program is free software: you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation, version 3 of the License.
 * This program is distributed WITHOUT ANY WARRANTY. See <https://www.gnu.org/licenses/>.
 */

package digital.boll.rechner

import android.app.Activity
import android.content.res.Resources
import digital.boll.rechner.core.theme.AppBackground
import digital.boll.rechner.core.theme.OwnColors
import digital.boll.rechner.core.theme.ThemeMode
import digital.boll.rechner.core.theme.dark

fun Activity.applyStartWindow(theme: ThemeMode, background: AppBackground, own: OwnColors?) {
  splashScreen.setSplashScreenTheme(startWindowStyle(theme, background, own))
}

private fun startWindowStyle(theme: ThemeMode, background: AppBackground, own: OwnColors?): Int {
  val black = own == null && background == AppBackground.BLACK
  val dark = own?.dark ?: when (theme) {
    ThemeMode.SYSTEM -> return if (black) R.style.StartWindow_SystemBlack else Resources.ID_NULL
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
  }
  return when {
    !dark -> R.style.StartWindow_Light
    black -> R.style.StartWindow_Black
    else -> R.style.StartWindow_Dark
  }
}
