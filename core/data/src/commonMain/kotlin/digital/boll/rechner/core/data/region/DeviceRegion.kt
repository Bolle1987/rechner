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

/** Region of the phone, not of the app language; empty when not set. */
expect fun deviceCountry(): String

expect fun countryName(country: String): String

/** Lowercase, as the converter names currencies. */
expect fun currencyOf(country: String): String?

expect fun isIsoCurrency(id: String): Boolean

expect fun today(): String

expect fun nowMs(): Long

expect fun formatDay(millis: Long): String
