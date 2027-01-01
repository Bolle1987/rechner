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
import digital.boll.rechner.core.common.isEqualTo
import org.jetbrains.compose.resources.StringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.percent_after_deduction
import rechner.core.common.generated.resources.percent_after_increase
import rechner.core.common.generated.resources.percent_base_value
import rechner.core.common.generated.resources.percent_change
import rechner.core.common.generated.resources.percent_decimal
import rechner.core.common.generated.resources.percent_difference
import rechner.core.common.generated.resources.percent_discount_in_percent
import rechner.core.common.generated.resources.percent_error_deduction_too_high
import rechner.core.common.generated.resources.percent_error_denominator_zero
import rechner.core.common.generated.resources.percent_error_discount_range
import rechner.core.common.generated.resources.percent_error_old_value_zero
import rechner.core.common.generated.resources.percent_error_original_price_not_unique
import rechner.core.common.generated.resources.percent_error_original_price_zero
import rechner.core.common.generated.resources.percent_error_percent_zero
import rechner.core.common.generated.resources.percent_error_reduced_price_not_zero
import rechner.core.common.generated.resources.percent_error_total_zero
import rechner.core.common.generated.resources.percent_gross
import rechner.core.common.generated.resources.percent_increase_in_percent
import rechner.core.common.generated.resources.percent_markup
import rechner.core.common.generated.resources.percent_net
import rechner.core.common.generated.resources.percent_original_before_deduction
import rechner.core.common.generated.resources.percent_original_before_increase
import rechner.core.common.generated.resources.percent_original_price
import rechner.core.common.generated.resources.percent_percentage_value
import rechner.core.common.generated.resources.percent_reduced_price
import rechner.core.common.generated.resources.percent_result
import rechner.core.common.generated.resources.percent_savings
import rechner.core.common.generated.resources.percent_vat_amount
import rechner.core.common.generated.resources.percent_vat_zero_note

internal enum class ValueKind {
  NUMBER,
  SIGNED_NUMBER,
  PERCENT,
  SIGNED_PERCENT,
  MONEY,
}

/** [labelPercent] fills the placeholder of [label], if it has one. */
internal data class PercentLine(
  val label: StringResource,
  val value: KBigDecimal,
  val kind: ValueKind,
  val labelPercent: KBigDecimal? = null,
)

internal sealed interface PercentDisplay {
  data object Empty : PercentDisplay

  data class Error(val message: StringResource) : PercentDisplay

  data class Result(
    val main: PercentLine,
    val details: List<PercentLine> = emptyList(),
    val note: StringResource? = null,
  ) : PercentDisplay
}

internal data class PercentInput(
  val mode: PercentMode,
  val discountMode: DiscountMode,
  val add: Boolean,
  val more: Boolean,
  val amountIsGross: Boolean,
  val values: Map<PercentField, KBigDecimal?>,
)

internal fun PercentInput.toDisplay(): PercentDisplay =
  when (mode) {
    PercentMode.VALUE ->
      withValues(PercentField.VALUE_PERCENT, PercentField.VALUE_BASE) { percent, base ->
        result(Res.string.percent_result, percentageValue(percent, base), ValueKind.NUMBER)
      }
    PercentMode.BASE ->
      withValues(PercentField.BASE_VALUE, PercentField.BASE_PERCENT) { value, percent ->
        baseValue(value, percent).toDisplay {
          result(Res.string.percent_base_value, it, ValueKind.NUMBER)
        }
      }
    PercentMode.RATE ->
      withValues(PercentField.RATE_PART, PercentField.RATE_TOTAL) { part, total ->
        percentageRate(part, total).toDisplay {
          result(Res.string.percent_result, it, ValueKind.PERCENT)
        }
      }
    PercentMode.CHANGE ->
      withValues(PercentField.CHANGE_OLD, PercentField.CHANGE_NEW) { old, new ->
        percentChange(old, new).toDisplay {
          PercentDisplay.Result(
            main = PercentLine(Res.string.percent_change, it.percent, ValueKind.SIGNED_PERCENT),
            details =
              listOf(
                PercentLine(Res.string.percent_difference, it.difference, ValueKind.SIGNED_NUMBER)
              ),
          )
        }
      }
    PercentMode.ADD_SUBTRACT ->
      withValues(PercentField.ADD_BASE, PercentField.ADD_PERCENT) { base, percent ->
        val calculated = addOrSubtractPercent(base, percent, add)
        PercentDisplay.Result(
          main =
            PercentLine(
              if (add) Res.string.percent_after_increase else Res.string.percent_after_deduction,
              calculated.result,
              ValueKind.NUMBER,
            ),
          details =
            listOf(
              PercentLine(Res.string.percent_percentage_value, calculated.amount, ValueKind.NUMBER)
            ),
        )
      }
    PercentMode.ORIGINAL ->
      withValues(PercentField.ORIGINAL_CURRENT, PercentField.ORIGINAL_PERCENT) { current, percent ->
        originalValue(current, percent, more).toDisplay {
          result(
            if (more) Res.string.percent_original_before_increase
            else Res.string.percent_original_before_deduction,
            it,
            ValueKind.NUMBER,
          )
        }
      }
    PercentMode.DISCOUNT -> discountDisplay()
    PercentMode.VAT ->
      withValues(PercentField.VAT_AMOUNT, PercentField.VAT_RATE) { amount, rate ->
        val calculated = vat(amount, rate, amountIsGross)
        val net = PercentLine(Res.string.percent_net, calculated.net, ValueKind.MONEY)
        val gross = PercentLine(Res.string.percent_gross, calculated.gross, ValueKind.MONEY)
        PercentDisplay.Result(
          main = if (amountIsGross) net else gross,
          details =
            listOf(
              if (amountIsGross) gross else net,
              PercentLine(Res.string.percent_vat_amount, calculated.vat, ValueKind.MONEY, rate),
            ),
          note = if (rate.isEqualTo(KBigDecimal.ZERO)) Res.string.percent_vat_zero_note else null,
        )
      }
    PercentMode.FRACTION ->
      withValues(PercentField.FRACTION_NUMERATOR, PercentField.FRACTION_DENOMINATOR) { num, den ->
        fractionToPercent(num, den).toDisplay {
          PercentDisplay.Result(
            main = PercentLine(Res.string.percent_result, it.percent, ValueKind.PERCENT),
            details = listOf(PercentLine(Res.string.percent_decimal, it.decimal, ValueKind.NUMBER)),
          )
        }
      }
  }

private fun PercentInput.discountDisplay(): PercentDisplay =
  when (discountMode) {
    DiscountMode.AFTER_DISCOUNT ->
      withValues(PercentField.DISCOUNT_PRICE, PercentField.DISCOUNT_PERCENT) { price, discount ->
        priceAfterDiscount(price, discount).toDisplay {
          PercentDisplay.Result(
            main = PercentLine(Res.string.percent_reduced_price, it.price, ValueKind.MONEY),
            details = listOf(PercentLine(Res.string.percent_savings, it.savings, ValueKind.MONEY)),
          )
        }
      }
    DiscountMode.DISCOUNT_RATE ->
      withValues(PercentField.DISCOUNT_RATE_ORIGINAL, PercentField.DISCOUNT_RATE_REDUCED) {
        original,
        reduced ->
        discountRate(original, reduced).toDisplay {
          PercentDisplay.Result(
            main =
              PercentLine(
                if (it.isIncrease) Res.string.percent_increase_in_percent
                else Res.string.percent_discount_in_percent,
                it.percent,
                ValueKind.PERCENT,
              ),
            details =
              listOf(
                PercentLine(
                  if (it.isIncrease) Res.string.percent_markup else Res.string.percent_savings,
                  it.difference,
                  ValueKind.MONEY,
                )
              ),
          )
        }
      }
    DiscountMode.ORIGINAL_PRICE ->
      withValues(PercentField.ORIGINAL_PRICE_REDUCED, PercentField.ORIGINAL_PRICE_PERCENT) {
        reduced,
        discount ->
        originalPrice(reduced, discount).toDisplay {
          PercentDisplay.Result(
            main = PercentLine(Res.string.percent_original_price, it.price, ValueKind.MONEY),
            details = listOf(PercentLine(Res.string.percent_savings, it.savings, ValueKind.MONEY)),
          )
        }
      }
  }

private inline fun PercentInput.withValues(
  first: PercentField,
  second: PercentField,
  block: (KBigDecimal, KBigDecimal) -> PercentDisplay,
): PercentDisplay {
  val firstValue = values[first] ?: return PercentDisplay.Empty
  val secondValue = values[second] ?: return PercentDisplay.Empty
  return block(firstValue, secondValue)
}

private fun result(label: StringResource, value: KBigDecimal, kind: ValueKind) =
  PercentDisplay.Result(PercentLine(label, value, kind))

private inline fun <T> PercentOutcome<T>.toDisplay(block: (T) -> PercentDisplay): PercentDisplay =
  when (this) {
    is PercentOutcome.Success -> block(value)
    is PercentOutcome.Failure -> PercentDisplay.Error(error.message)
  }

private val PercentError.message: StringResource
  get() =
    when (this) {
      PercentError.PERCENT_ZERO -> Res.string.percent_error_percent_zero
      PercentError.TOTAL_ZERO -> Res.string.percent_error_total_zero
      PercentError.OLD_VALUE_ZERO -> Res.string.percent_error_old_value_zero
      PercentError.DENOMINATOR_ZERO -> Res.string.percent_error_denominator_zero
      PercentError.DEDUCTION_TOO_HIGH -> Res.string.percent_error_deduction_too_high
      PercentError.DISCOUNT_OUT_OF_RANGE -> Res.string.percent_error_discount_range
      PercentError.ORIGINAL_PRICE_ZERO -> Res.string.percent_error_original_price_zero
      PercentError.ORIGINAL_PRICE_NOT_UNIQUE -> Res.string.percent_error_original_price_not_unique
      PercentError.REDUCED_PRICE_NOT_ZERO -> Res.string.percent_error_reduced_price_not_zero
    }
