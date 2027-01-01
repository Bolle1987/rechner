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

package digital.boll.rechner.core.data.region

import android.app.LocaleManager
import android.content.Context
import java.text.DateFormat
import java.time.LocalDate
import java.util.Currency
import java.util.Date
import java.util.Locale
import org.koin.mp.KoinPlatform

// The configuration of the process follows the app language; the system locales do not.
actual fun deviceCountry(): String =
  KoinPlatform.getKoin()
    .get<Context>()
    .getSystemService(LocaleManager::class.java)
    .systemLocales
    .get(0)
    ?.country
    .orEmpty()
    .uppercase(Locale.ROOT)

private fun regionLocale(country: String): Locale? =
  runCatching { Locale.Builder().setRegion(country).build() }.getOrNull()

actual fun countryName(country: String): String =
  regionLocale(country)?.getDisplayCountry(Locale.getDefault())?.ifEmpty { null } ?: country

actual fun currencyOf(country: String): String? =
  regionLocale(country)
    ?.let { runCatching { Currency.getInstance(it) }.getOrNull() }
    ?.currencyCode
    ?.lowercase(Locale.ROOT)

actual fun isIsoCurrency(id: String): Boolean =
  runCatching { Currency.getInstance(id.uppercase(Locale.ROOT)) }.isSuccess

actual fun today(): String = LocalDate.now().toString()

actual fun nowMs(): Long = System.currentTimeMillis()

actual fun formatDay(millis: Long): String =
  DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault()).format(Date(millis))
