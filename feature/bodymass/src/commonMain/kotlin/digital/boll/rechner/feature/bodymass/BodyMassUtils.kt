/*
 * Unitto is a calculator for Android
 * Copyright (c) 2024-2025 Elshan Agaev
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

package digital.boll.rechner.feature.bodymass

import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.common.KBigDecimal
import digital.boll.rechner.core.common.KRoundingMode
import digital.boll.rechner.core.common.MAX_SCALE
import digital.boll.rechner.core.common.isEqualTo
import digital.boll.rechner.core.common.isLessThan
import digital.boll.rechner.core.common.toFormattedString
import digital.boll.rechner.core.common.trimZeros
import digital.boll.rechner.core.ui.textfield.formatExpression

/**
 * Calculates BMI value for metric system.
 *
 * @param heightCm Height in centimeters.
 * @param weightKg Weight in kilograms.
 * @return BMI Value with [MAX_SCALE].
 */
internal fun calculateMetric(heightCm: KBigDecimal, weightKg: KBigDecimal): KBigDecimal {
  if (heightCm.isLessThan(KBigDecimal.ZERO)) return KBigDecimal.ZERO
  if (weightKg.isLessThan(KBigDecimal.ZERO)) return KBigDecimal.ZERO
  if (heightCm.isEqualTo(KBigDecimal.ZERO)) return KBigDecimal.ZERO
  if (weightKg.isEqualTo(KBigDecimal.ZERO)) return KBigDecimal.ZERO

  val heightMeters = heightCm.divide(cmToMFactor, MAX_SCALE, KRoundingMode.HALF_EVEN)

  return weightKg.divide(heightMeters.pow(2), MAX_SCALE, KRoundingMode.HALF_EVEN)
}

/**
 * Calculates BMI value for imperial system.
 *
 * @param heightFt Height in feet.
 * @param heightIn Height in inches.
 * @param weightLbs Weight in pounds.
 * @return BMI, or zero for a negative component, zero total height, or zero weight.
 */
internal fun calculateImperial(
  heightFt: KBigDecimal,
  heightIn: KBigDecimal,
  weightLbs: KBigDecimal,
): KBigDecimal {
  if (heightFt.isLessThan(KBigDecimal.ZERO)) return KBigDecimal.ZERO
  if (heightIn.isLessThan(KBigDecimal.ZERO)) return KBigDecimal.ZERO
  if (weightLbs.isLessThan(KBigDecimal.ZERO)) return KBigDecimal.ZERO
  if (heightFt.isEqualTo(KBigDecimal.ZERO) && heightIn.isEqualTo(KBigDecimal.ZERO))
    return KBigDecimal.ZERO
  if (weightLbs.isEqualTo(KBigDecimal.ZERO)) return KBigDecimal.ZERO

  val heightInches = heightFt.multiply(footToInchFactor).plus(heightIn)

  return weightLbs
    .divide(heightInches.pow(2), MAX_SCALE, KRoundingMode.HALF_EVEN)
    .multiply(metricToImperialFactor) // Approximate lbs/inch^2 to kg/m^2
}

/**
 * Calculates weight (kilograms) range for normal BMI values.
 *
 * @param heightCm Height in centimeters.
 * @return [Pair] of [KBigDecimal]. First value is lowest weight. Second value is highest value. If
 *   input is negative or zero, will return range of zeros.
 */
internal fun calculateNormalWeightMetric(heightCm: KBigDecimal): Pair<KBigDecimal, KBigDecimal> {
  if (heightCm.isLessThan(KBigDecimal.ZERO) || heightCm.isEqualTo(KBigDecimal.ZERO))
    return KBigDecimal.ZERO to KBigDecimal.ZERO

  val heightMetres2 = heightCm.divide(cmToMFactor, MAX_SCALE, KRoundingMode.HALF_EVEN).pow(2)

  val lowest = lowestNormalIndex.multiply(heightMetres2)
  val highest = highestNormalIndex.multiply(heightMetres2)

  return lowest to highest
}

/**
 * Calculates weight (pounds) range for normal BMI values.
 *
 * @param heightFt Height in feet.
 * @param heightIn Height in inches.
 * @return Lower and upper weights, or zeros for a negative height component or zero total height.
 */
internal fun calculateNormalWeightImperial(
  heightFt: KBigDecimal,
  heightIn: KBigDecimal,
): Pair<KBigDecimal, KBigDecimal> {
  if (heightFt.isLessThan(KBigDecimal.ZERO)) return KBigDecimal.ZERO to KBigDecimal.ZERO
  if (heightIn.isLessThan(KBigDecimal.ZERO)) return KBigDecimal.ZERO to KBigDecimal.ZERO
  if (heightFt.isEqualTo(KBigDecimal.ZERO) && heightIn.isEqualTo(KBigDecimal.ZERO))
    return KBigDecimal.ZERO to KBigDecimal.ZERO

  val heightInches2 =
    heightFt
      .multiply(footToInchFactor)
      .plus(heightIn)
      .pow(2)
      .divide(metricToImperialFactor, MAX_SCALE, KRoundingMode.HALF_EVEN)

  val lowest = lowestNormalIndex.multiply(heightInches2)
  val highest = highestNormalIndex.multiply(heightInches2)

  return lowest to highest
}

internal fun roundBodyMass(value: KBigDecimal): KBigDecimal = value.setScale(1, KRoundingMode.HALF_EVEN)

internal fun formatNormalWeightRange(
  range: Pair<KBigDecimal, KBigDecimal>,
  suffix: String,
  formatterSymbols: FormatterSymbols,
): String {
  val (low, high) =
    range.toList().map {
      it.toFormattedString(NORMAL_WEIGHT_SCALE).formatExpression(formatterSymbols)
    }
  val rounded = range.toList().any { it.trimZeros().scale() > NORMAL_WEIGHT_SCALE }
  val approximation = if (rounded) "≈ " else ""
  return "$approximation$low – <$high $suffix"
}

private const val NORMAL_WEIGHT_SCALE = 1

internal fun centimetersToFeetAndInches(heightCm: KBigDecimal): Pair<KBigDecimal, KBigDecimal> {
  val inches = heightCm.divide(cmPerInch, MAX_SCALE, KRoundingMode.HALF_EVEN).setScale(0, KRoundingMode.HALF_EVEN)
  val feet = inches.divide(footToInchFactor, 0, KRoundingMode.DOWN)
  return feet to inches.minus(feet.multiply(footToInchFactor))
}

internal fun feetAndInchesToCentimeters(heightFt: KBigDecimal, heightIn: KBigDecimal): KBigDecimal =
  heightFt.multiply(footToInchFactor).plus(heightIn).multiply(cmPerInch).setScale(0, KRoundingMode.HALF_EVEN)

internal fun kilogramsToPounds(weightKg: KBigDecimal): KBigDecimal =
  weightKg.divide(kgPerPound, 1, KRoundingMode.HALF_EVEN)

internal fun poundsToKilograms(weightLbs: KBigDecimal): KBigDecimal =
  weightLbs.multiply(kgPerPound).setScale(1, KRoundingMode.HALF_EVEN)

private val cmToMFactor = KBigDecimal("100")
private val footToInchFactor = KBigDecimal("12")
private val metricToImperialFactor = KBigDecimal("703")
private val cmPerInch = KBigDecimal("2.54")
private val kgPerPound = KBigDecimal("0.45359237")

private val lowestNormalIndex = KBigDecimal("18.5")
private val highestNormalIndex = KBigDecimal("25")
