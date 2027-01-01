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

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import digital.boll.rechner.core.common.KBigDecimal
import digital.boll.rechner.core.common.stateIn
import digital.boll.rechner.core.datastore.UserPreferencesRepository
import digital.boll.rechner.core.ui.textfield.observe
import digital.boll.rechner.core.ui.textfield.toPlainDecimalOrNull
import digital.boll.rechner.feature.bodymass.components.MAX_BODY_MASS_INPUT_VALUE
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class BodyMassViewModel(userPreferencesRepository: UserPreferencesRepository) :
  ViewModel() {
  private var _calculateJob: Job? = null
  private val _isMetric = MutableStateFlow(getInitialIsMetric())
  private val _mainHeight = TextFieldState()
  private val _secondaryHeight = TextFieldState()
  private val _weight = TextFieldState()
  private val _result = MutableStateFlow(KBigDecimal.ZERO)
  private val _normalWeightRange = MutableStateFlow(KBigDecimal.ZERO to KBigDecimal.ZERO)

  val uiState =
    combine(userPreferencesRepository.bodyMassPrefs, _isMetric, _result, _normalWeightRange) {
        userPrefs,
        isMetric,
        result,
        normalWeightRange ->
        BodyMassUIState.Ready(
          isMetric = isMetric,
          mainHeight = _mainHeight,
          secondaryHeight = _secondaryHeight,
          weight = _weight,
          result = result,
          normalWeightRange = normalWeightRange,
          formatterSymbols = userPrefs.formatterSymbols,
        )
      }
      .stateIn(viewModelScope, BodyMassUIState.Loading)

  suspend fun observeInput() {
    val mainHeightFlow = _mainHeight.observe()
    val secondaryHeightFlow = _secondaryHeight.observe()
    val weightFlow = _weight.observe()

    combine(mainHeightFlow, secondaryHeightFlow, weightFlow, _isMetric) {
        mainHeightFlowValue,
        secondaryHeightFlowValue,
        weightFlowValue,
        isMetricValue ->
        calculate(
          mainHeightFlowValue.toString(),
          secondaryHeightFlowValue.toString(),
          weightFlowValue.toString(),
          isMetricValue,
        )
      }
      .collectLatest {}
  }

  fun updateIsMetric(isMetric: Boolean) {
    if (_isMetric.value == isMetric) return
    val mainHeight = _mainHeight.decimalOrNull()
    val weight = _weight.decimalOrNull()
    if (isMetric) {
      val secondaryHeight = _secondaryHeight.decimalOrNull()
      if (mainHeight != null || secondaryHeight != null) {
        _mainHeight.setDecimal(
          feetAndInchesToCentimeters(mainHeight ?: KBigDecimal.ZERO, secondaryHeight ?: KBigDecimal.ZERO)
        )
      }
      _secondaryHeight.clearText()
      if (weight != null) _weight.setDecimal(poundsToKilograms(weight))
    } else {
      if (mainHeight != null) {
        val (feet, inches) = centimetersToFeetAndInches(mainHeight)
        _mainHeight.setDecimal(feet)
        _secondaryHeight.setDecimal(inches)
      }
      if (weight != null) _weight.setDecimal(kilogramsToPounds(weight))
    }
    _isMetric.update { isMetric }
  }

  private fun calculate(
    mainHeightInput: String,
    secondaryHeightInput: String,
    weightInput: String,
    isMetric: Boolean,
  ) {
    _calculateJob?.cancel()
    _calculateJob =
      viewModelScope.launch(Dispatchers.Default) {
        try {
          val mainHeight = mainHeightInput.ifEmpty { "0" }.bodyMassValue()
          val weight = weightInput.ifEmpty { "0" }.bodyMassValue()

          if (isMetric) {
            _result.update { calculateMetric(mainHeight, weight) }
            _normalWeightRange.update { calculateNormalWeightMetric(mainHeight) }
          } else {
            val secondaryHeight = secondaryHeightInput.ifEmpty { "0" }.bodyMassValue()

            _result.update { calculateImperial(mainHeight, secondaryHeight, weight) }
            _normalWeightRange.update { calculateNormalWeightImperial(mainHeight, secondaryHeight) }
          }
        } catch (e: Exception) {
          _result.update { KBigDecimal.ZERO }
          _normalWeightRange.update { KBigDecimal.ZERO to KBigDecimal.ZERO }
        }
      }
  }
}

private fun String.bodyMassValue(): KBigDecimal {
  if ('E' !in this && 'e' !in this) return KBigDecimal(this)
  val plain = toPlainDecimalOrNull() ?: throw NumberFormatException()
  if (plain.toDouble() > MAX_BODY_MASS_INPUT_VALUE) throw NumberFormatException()
  return KBigDecimal(plain)
}

private fun TextFieldState.decimalOrNull(): KBigDecimal? {
  val value = text.toString()
  if (value.isEmpty()) return null
  return try {
    value.bodyMassValue()
  } catch (e: NumberFormatException) {
    null
  }
}

private fun TextFieldState.setDecimal(value: KBigDecimal) =
  setTextAndPlaceCursorAtEnd(value.stripTrailingZeros().toPlainString())

internal expect fun getInitialIsMetric(): Boolean
