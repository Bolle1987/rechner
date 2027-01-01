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

import digital.boll.rechner.core.common.KBigDecimal
import digital.boll.rechner.core.common.KRoundingMode
import digital.boll.rechner.core.common.isEqualTo
import digital.boll.rechner.core.common.isGreaterThan
import digital.boll.rechner.core.common.isLessThan

internal sealed interface PercentOutcome<out T> {
  data class Success<T>(val value: T) : PercentOutcome<T>

  data class Failure(val error: PercentError) : PercentOutcome<Nothing>
}

internal enum class PercentError {
  PERCENT_ZERO,
  TOTAL_ZERO,
  OLD_VALUE_ZERO,
  DENOMINATOR_ZERO,
  DEDUCTION_TOO_HIGH,
  DISCOUNT_OUT_OF_RANGE,
  ORIGINAL_PRICE_ZERO,
  ORIGINAL_PRICE_NOT_UNIQUE,
  REDUCED_PRICE_NOT_ZERO,
}

internal data class PercentChange(val difference: KBigDecimal, val percent: KBigDecimal)

internal data class AddSubtractResult(val amount: KBigDecimal, val result: KBigDecimal)

/** [price] is the price after discount or the original price, depending on the calculation. */
internal data class DiscountResult(val price: KBigDecimal, val savings: KBigDecimal)

internal data class DiscountRate(
  val percent: KBigDecimal,
  val difference: KBigDecimal,
  val isIncrease: Boolean,
)

internal data class VatResult(val net: KBigDecimal, val gross: KBigDecimal, val vat: KBigDecimal)

internal data class FractionResult(val percent: KBigDecimal, val decimal: KBigDecimal)

internal fun percentageValue(percent: KBigDecimal, base: KBigDecimal): KBigDecimal =
  base.multiply(percent).divideBy(HUNDRED)

internal fun baseValue(value: KBigDecimal, percent: KBigDecimal): PercentOutcome<KBigDecimal> =
  if (percent.isZero()) PercentOutcome.Failure(PercentError.PERCENT_ZERO)
  else PercentOutcome.Success(value.multiply(HUNDRED).divideBy(percent))

internal fun percentageRate(part: KBigDecimal, total: KBigDecimal): PercentOutcome<KBigDecimal> =
  if (total.isZero()) PercentOutcome.Failure(PercentError.TOTAL_ZERO)
  else PercentOutcome.Success(part.multiply(HUNDRED).divideBy(total))

internal fun percentChange(
  oldValue: KBigDecimal,
  newValue: KBigDecimal,
): PercentOutcome<PercentChange> {
  if (oldValue.isZero()) return PercentOutcome.Failure(PercentError.OLD_VALUE_ZERO)
  val difference = newValue.minus(oldValue)
  return PercentOutcome.Success(
    PercentChange(difference, difference.multiply(HUNDRED).divideBy(oldValue))
  )
}

internal fun addOrSubtractPercent(
  base: KBigDecimal,
  percent: KBigDecimal,
  add: Boolean,
): AddSubtractResult {
  val amount = percentageValue(percent, base)
  return AddSubtractResult(amount, if (add) base.plus(amount) else base.minus(amount))
}

internal fun originalValue(
  current: KBigDecimal,
  percent: KBigDecimal,
  more: Boolean,
): PercentOutcome<KBigDecimal> {
  if (!more && !percent.isLessThan(HUNDRED)) {
    return PercentOutcome.Failure(PercentError.DEDUCTION_TOO_HIGH)
  }
  val factorTimesHundred = if (more) HUNDRED.plus(percent) else HUNDRED.minus(percent)
  return PercentOutcome.Success(current.multiply(HUNDRED).divideBy(factorTimesHundred))
}

internal fun priceAfterDiscount(
  originalPrice: KBigDecimal,
  discount: KBigDecimal,
): PercentOutcome<DiscountResult> {
  if (discount.isGreaterThan(HUNDRED)) {
    return PercentOutcome.Failure(PercentError.DISCOUNT_OUT_OF_RANGE)
  }
  val savings = percentageValue(discount, originalPrice)
  return PercentOutcome.Success(DiscountResult(originalPrice.minus(savings), savings))
}

internal fun discountRate(
  originalPrice: KBigDecimal,
  reducedPrice: KBigDecimal,
): PercentOutcome<DiscountRate> {
  if (originalPrice.isZero()) return PercentOutcome.Failure(PercentError.ORIGINAL_PRICE_ZERO)
  val isIncrease = reducedPrice.isGreaterThan(originalPrice)
  val difference = reducedPrice.minus(originalPrice).abs()
  return PercentOutcome.Success(
    DiscountRate(difference.multiply(HUNDRED).divideBy(originalPrice), difference, isIncrease)
  )
}

internal fun originalPrice(
  reducedPrice: KBigDecimal,
  discount: KBigDecimal,
): PercentOutcome<DiscountResult> {
  if (discount.isGreaterThan(HUNDRED)) {
    return PercentOutcome.Failure(PercentError.DISCOUNT_OUT_OF_RANGE)
  }
  if (discount.isEqualTo(HUNDRED)) {
    return PercentOutcome.Failure(
      if (reducedPrice.isZero()) PercentError.ORIGINAL_PRICE_NOT_UNIQUE
      else PercentError.REDUCED_PRICE_NOT_ZERO
    )
  }
  val original = reducedPrice.multiply(HUNDRED).divideBy(HUNDRED.minus(discount))
  return PercentOutcome.Success(DiscountResult(original, original.minus(reducedPrice)))
}

internal fun vat(amount: KBigDecimal, taxRate: KBigDecimal, amountIsGross: Boolean): VatResult {
  val factorTimesHundred = HUNDRED.plus(taxRate)
  return if (amountIsGross) {
    val net = amount.multiply(HUNDRED).divideBy(factorTimesHundred)
    VatResult(net = net, gross = amount, vat = amount.minus(net))
  } else {
    val gross = amount.multiply(factorTimesHundred).divideBy(HUNDRED)
    VatResult(net = amount, gross = gross, vat = gross.minus(amount))
  }
}

internal fun fractionToPercent(
  numerator: KBigDecimal,
  denominator: KBigDecimal,
): PercentOutcome<FractionResult> =
  if (denominator.isZero()) PercentOutcome.Failure(PercentError.DENOMINATOR_ZERO)
  else
    PercentOutcome.Success(
      FractionResult(
        percent = numerator.multiply(HUNDRED).divideBy(denominator),
        decimal = numerator.divideBy(denominator),
      )
    )

private fun KBigDecimal.divideBy(divisor: KBigDecimal): KBigDecimal =
  divide(divisor, PERCENT_SCALE, KRoundingMode.HALF_EVEN)

private fun KBigDecimal.isZero(): Boolean = isEqualTo(KBigDecimal.ZERO)

private val HUNDRED = KBigDecimal("100")

private const val PERCENT_SCALE = 20
