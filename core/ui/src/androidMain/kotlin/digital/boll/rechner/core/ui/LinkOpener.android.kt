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

package digital.boll.rechner.core.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.link_open_failed

fun Context.openAppInfo(errorMessage: String) {
  val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
  try {
    startActivity(intent)
  } catch (error: RuntimeException) {
    if (error !is ActivityNotFoundException && error !is SecurityException) throw error
    Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()
  }
}

internal class LinkOpenerImpl(private val context: Context, private val linkError: String) :
  LinkOpener {
  override fun launch(url: String) {
    try {
      CustomTabsIntent.Builder().build().launchUrl(context, url.toUri())
    } catch (_: Exception) {
      Toast.makeText(context, linkError, Toast.LENGTH_SHORT).show()
    }
  }
}

@Composable
actual fun rememberLinkOpener(): LinkOpener {
  val context = LocalContext.current
  val linkError = stringResource(Res.string.link_open_failed)
  return remember(context, linkError) { LinkOpenerImpl(context, linkError) }
}
