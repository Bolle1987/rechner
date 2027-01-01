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

package digital.boll.rechner.feature.settings.about

import androidx.compose.runtime.SideEffect
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.view.Gravity
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import digital.boll.rechner.core.common.Config
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.external_open_denied
import rechner.core.common.generated.resources.feedback_address
import rechner.core.common.generated.resources.feedback_no_mail_app
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
internal actual fun DialogAtBottom() {
  val window = (LocalView.current.parent as? DialogWindowProvider)?.window
  SideEffect { window?.setGravity(Gravity.BOTTOM) }
}

@Composable
internal actual fun rememberFeedbackSender(): () -> Unit {
  val context = LocalContext.current
  val address = stringResource(Res.string.feedback_address)
  val noMailApp = stringResource(Res.string.feedback_no_mail_app)
  val denied = stringResource(Res.string.external_open_denied)
  return remember(context, address, noMailApp, denied) {
    {
      val intent =
        Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))
          .putExtra(Intent.EXTRA_EMAIL, arrayOf(address))
          .putExtra(Intent.EXTRA_SUBJECT, "Rechner · Build ${Config.VERSION_CODE} · Android ${Build.VERSION.RELEASE}")
      try {
        context.startActivity(intent)
      } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, noMailApp, Toast.LENGTH_SHORT).show()
      } catch (_: SecurityException) {
        Toast.makeText(context, denied, Toast.LENGTH_SHORT).show()
      }
    }
  }
}

internal actual fun formatBuildTime(epochMillis: Long): String {
  val locale = Locale.getDefault()
  val pattern = when {
    locale.language in setOf("de", "pl", "ru", "tr") -> "dd.MM.yyyy · HH:mm"
    locale.language == "nl" -> "dd-MM-yyyy · HH:mm"
    locale.language == "hu" -> "yyyy.MM.dd. · HH:mm"
    locale.language == "zh" -> "yyyy/MM/dd · HH:mm"
    locale.language in setOf("fr", "it", "es", "pt") || locale.country == "GB" -> "dd/MM/yyyy · HH:mm"
    else -> "MM/dd/yyyy · h:mm a"
  }
  val format = SimpleDateFormat(pattern, Locale.US)
  format.timeZone = TimeZone.getTimeZone("Europe/Berlin")
  return format.format(Date(epochMillis))
}

@Composable
internal actual fun launcherAccent(): Color = Color(LocalContext.current.getColor(android.R.color.system_accent1_300))

@Composable
internal actual fun installedVersion(): String {
  val context = LocalContext.current
  return remember(context) { context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty() }
}
