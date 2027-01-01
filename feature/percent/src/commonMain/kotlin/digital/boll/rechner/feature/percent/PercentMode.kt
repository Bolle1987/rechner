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

package digital.boll.rechner.feature.percent

internal enum class PercentMode {
  VALUE,
  BASE,
  RATE,
  CHANGE,
  ADD_SUBTRACT,
  ORIGINAL,
  DISCOUNT,
  VAT,
  FRACTION,
}

internal enum class DiscountMode {
  AFTER_DISCOUNT,
  DISCOUNT_RATE,
  ORIGINAL_PRICE,
}

internal enum class PercentField(val isPercent: Boolean = false) {
  VALUE_PERCENT(isPercent = true),
  VALUE_BASE,
  BASE_VALUE,
  BASE_PERCENT(isPercent = true),
  RATE_PART,
  RATE_TOTAL,
  CHANGE_OLD,
  CHANGE_NEW,
  ADD_BASE,
  ADD_PERCENT(isPercent = true),
  ORIGINAL_CURRENT,
  ORIGINAL_PERCENT(isPercent = true),
  DISCOUNT_PRICE,
  DISCOUNT_PERCENT(isPercent = true),
  DISCOUNT_RATE_ORIGINAL,
  DISCOUNT_RATE_REDUCED,
  ORIGINAL_PRICE_REDUCED,
  ORIGINAL_PRICE_PERCENT(isPercent = true),
  VAT_AMOUNT,
  VAT_RATE(isPercent = true),
  FRACTION_NUMERATOR,
  FRACTION_DENOMINATOR,
}
