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

package digital.boll.rechner.feature.settings.display

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import digital.boll.rechner.feature.settings.R
import java.util.Locale

@Composable
internal actual fun rememberAppLanguage(): AppLanguage {
  val context = LocalContext.current
  val locale = AppCompatDelegate.getApplicationLocales()[0] ?: Locale.getDefault()
  return remember(context, locale) {
    AppLanguage(
      name = locale.getDisplayLanguage(locale).replaceFirstChar { it.titlecase(locale) },
      openLanguageSettings = {
        runCatching {
          context.startActivity(
            Intent(
              Settings.ACTION_APP_LOCALE_SETTINGS,
              Uri.fromParts("package", context.packageName, null),
            )
          )
        }.onFailure {
          Toast.makeText(context, R.string.open_settings_failed, Toast.LENGTH_SHORT).show()
        }
      },
    )
  }
}
