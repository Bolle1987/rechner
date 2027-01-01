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

object TaxRates {
  /** 2026-10-14 12:00 UTC */
  const val BUILT_IN_AS_OF_MS = 1_791_979_200_000L

  val euStandardRates: Map<String, String> =
    mapOf(
      "AT" to "20",
      "BE" to "21",
      "BG" to "20",
      "CY" to "19",
      "CZ" to "21",
      "DE" to "19",
      "DK" to "25",
      "EE" to "24",
      "ES" to "21",
      "FI" to "25.5",
      "FR" to "20",
      "GR" to "24",
      "HR" to "25",
      "HU" to "27",
      "IE" to "23",
      "IT" to "22",
      "LT" to "21",
      "LU" to "17",
      "LV" to "21",
      "MT" to "18",
      "NL" to "21",
      "PL" to "23",
      "PT" to "23",
      "RO" to "21",
      "SE" to "25",
      "SI" to "22",
      "SK" to "23",
    )

  val others: Map<String, String> =
    mapOf("CH" to "8.1", "LI" to "8.1", "GB" to "20", "NO" to "25", "IS" to "24")

  val builtIn: Map<String, String> = euStandardRates + others

  /** TEDB names Greece EL instead of GR. */
  fun tedbCode(country: String): String = if (country == "GR") "EL" else country

  fun fromTedbCode(code: String): String = if (code == "EL") "GR" else code
}

fun plainRate(rate: String): String =
  if ('.' in rate) rate.trimEnd('0').trimEnd('.') else rate

enum class TaxRateSource {
  /** Entered in the settings. */
  OWN,

  /** Fetched with "Update now", not the built-in table. */
  EU,

  APP,

  NONE,
}

/** [rate] uses a period and no trailing zeros. */
data class TaxRate(val country: String, val rate: String?, val source: TaxRateSource, val dateMs: Long?)

fun taxRate(own: String, country: String, fetched: Map<String, Pair<String, Long>>): TaxRate {
  if (own.isNotEmpty()) return TaxRate(country, own, TaxRateSource.OWN, null)
  fetched[country]?.let { (rate, dateMs) -> return TaxRate(country, rate, TaxRateSource.EU, dateMs) }
  TaxRates.builtIn[country]?.let {
    return TaxRate(country, it, TaxRateSource.APP, TaxRates.BUILT_IN_AS_OF_MS)
  }
  return TaxRate(country, null, TaxRateSource.NONE, null)
}
