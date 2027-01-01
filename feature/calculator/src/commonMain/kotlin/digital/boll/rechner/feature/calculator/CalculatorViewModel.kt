/*
 * Unitto is a calculator for Android
 * Copyright (c) 2023-2025 Elshan Agaev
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

package digital.boll.rechner.feature.calculator

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.placeCursorAtEnd
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import digital.boll.rechner.core.common.KBigDecimal
import digital.boll.rechner.core.common.KRoundingMode
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.common.isExpression
import digital.boll.rechner.core.common.isGreaterThan
import digital.boll.rechner.core.common.maxCalculationResult
import digital.boll.rechner.core.common.stateIn
import digital.boll.rechner.core.common.toFormattedString
import digital.boll.rechner.core.data.calculator.CalculatorHistoryRepository
import digital.boll.rechner.core.datastore.CalculatorPreferences
import digital.boll.rechner.core.datastore.UserPreferencesRepository
import digital.boll.rechner.core.expression.Expression
import digital.boll.rechner.core.expression.ExpressionException
import digital.boll.rechner.core.model.calculator.CalculatorHistoryItem
import digital.boll.rechner.core.navigation.WidgetCalculation
import digital.boll.rechner.core.navigation.WidgetCalculations
import digital.boll.rechner.core.ui.textfield.addBracket
import digital.boll.rechner.core.ui.textfield.addTokens
import digital.boll.rechner.core.ui.textfield.deleteTokens
import digital.boll.rechner.core.ui.textfield.getTextFieldState
import digital.boll.rechner.core.ui.textfield.insertedRanges
import digital.boll.rechner.core.ui.textfield.placeCursorAtTheEnd
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val HISTORY_PAGE_SIZE = 100

internal data class HistoryWindow(val items: List<CalculatorHistoryItem>, val hasMore: Boolean) {
  fun firstPage() = if (items.size <= HISTORY_PAGE_SIZE) this else HistoryWindow(items.take(HISTORY_PAGE_SIZE), true)
}

internal fun historyPage(rows: List<CalculatorHistoryItem>, limit: Int = HISTORY_PAGE_SIZE) =
  HistoryWindow(if (rows.size > limit) rows.take(limit) else rows, rows.size > limit)

internal class CalculatorViewModel(
  private val userPrefsRepository: UserPreferencesRepository,
  private val calculatorHistoryRepository: CalculatorHistoryRepository,
  private val savedStateHandle: SavedStateHandle,
  widgetCalculations: WidgetCalculations,
) : ViewModel() {
  private var previewJob: Job? = null
  private var requestedRadianMode: Boolean? = null
  private val _inputKey = "CALCULATOR_INPUT"
  private val _input = savedStateHandle.getTextFieldState(_inputKey)
  private val _result = MutableStateFlow<CalculationResult>(CalculationResult.Empty)
  private val calculation = CalculationState()
  private val inputTransformation = ResultInputTransformation(calculation, ::refreshInput)
  private val _prefs = userPrefsRepository.calculatorPrefs.stateIn(viewModelScope, null)
  private val history = MutableStateFlow<HistoryWindow?>(null)
  private val historyMutex = Mutex()

  init {
    viewModelScope.launch {
      calculatorHistoryRepository.historyChanges.collect {
        historyMutex.withLock {
          val limit = maxOf(HISTORY_PAGE_SIZE, history.value?.items?.size ?: 0)
          val rows = calculatorHistoryRepository.readHistory(limit + 1)
          history.value = historyPage(rows, limit)
        }
      }
    }
    viewModelScope.launch {
      _prefs.first { it != null }
      widgetCalculations.calculations.collect(::openWidgetCalculation)
    }
  }

  private fun openWidgetCalculation(opened: WidgetCalculation) {
    _input.setTextAndPlaceCursorAtEnd(opened.text)
    calculation.invalidate()
    refreshInput()
    if (!opened.isResult) return
    previewJob?.cancel()
    previewJob = null
    calculation.finish(opened.text)
  }

  fun loadOlderHistory(lastLoadedId: Int) {
    viewModelScope.launch {
      historyMutex.withLock {
        val current = history.value ?: return@withLock
        val last = current.items.lastOrNull() ?: return@withLock
        if (!current.hasMore || last.id != lastLoadedId) return@withLock
        val rows = calculatorHistoryRepository.readHistory(HISTORY_PAGE_SIZE + 1, before = last)
        val older = historyPage(rows)
        history.value = HistoryWindow(current.items + older.items, older.hasMore)
      }
    }
  }

  fun historyAtTop() {
    if (!historyMutex.tryLock()) return
    try {
      history.value = history.value?.firstPage()
    } finally {
      historyMutex.unlock()
    }
  }

  val uiState: StateFlow<CalculatorUIState> =
    combine(_result, _prefs, history) { result, prefs, window ->
        if (prefs == null) return@combine CalculatorUIState.Loading

        return@combine CalculatorUIState.Ready(
          input = _input,
          inputTransformation = inputTransformation,
          output = result,
          radianMode = prefs.radianMode,
          formatterSymbols = prefs.formatterSymbols,
          history = window?.items.orEmpty(),
          historyLoaded = window != null,
          hasOlderHistory = window?.hasMore == true,
          keypadLayout = prefs.keypadLayout,
          clearKeyLabel = prefs.clearKeyLabel,
          additionalButtons = prefs.additionalButtons,
          inverseMode = prefs.inverseMode,
          partialHistoryView = prefs.partialHistoryView,
          steppedPartialHistoryView = prefs.steppedPartialHistoryView,
          initialPartialHistoryView = prefs.initialPartialHistoryView,
          openHistoryViewButton = prefs.openHistoryViewButton,
        )
      }
      .stateIn(viewModelScope, CalculatorUIState.Loading)

  suspend fun observeInput() {
    try {
      combine(snapshotFlow { _input.text.toString() }, _prefs) { _, _ -> Unit }
        .collect { refreshInput() }
    } finally {
      previewJob?.cancel()
      previewJob = null
    }
  }

  private fun refreshInput() {
    val text = _input.text.toString()
    if (savedStateHandle.get<String>(_inputKey) != text) savedStateHandle[_inputKey] = text
    val prefs = _prefs.value ?: return
    if (prefs.radianMode == requestedRadianMode) requestedRadianMode = null
    val request = prefs.request(text, requestedRadianMode)
    if (calculation.change(request)) {
      previewJob?.cancel()
      previewJob = null
      _result.value = CalculationResult.Empty
    }
    if (previewJob != null || calculation.confirming || calculation.confirmed || !text.isExpression()) return
    val current = calculation.current ?: return
    previewJob = viewModelScope.launch {
      delay(50)
      val preview = withContext(Dispatchers.Default) {
        previewResult(text, current.radianMode, current.precision) { ensureActive() }
      }
      if (isCurrent(current)) _result.value = preview
    }
  }

  private fun isCurrent(request: CalculationRequest): Boolean =
    calculation.accepts(request, _prefs.value?.request(_input.text.toString(), requestedRadianMode))

  fun addTokens(tokens: String) {
    calculation.addTokens(_input, tokens)
    refreshInput()
  }

  fun addHistoryEntry(text: String) {
    calculation.addHistoryEntry(_input, text)
    refreshInput()
  }

  fun onBackspace(): Boolean {
    refreshInput()
    if (!calculation.confirmed) return false
    deleteTokens()
    return true
  }

  fun addBracket() {
    if (calculation.confirmed) _input.placeCursorAtTheEnd()
    _input.addBracket()
    refreshInput()
  }

  fun deleteTokens() {
    if (calculation.confirmed) _input.clearText() else _input.deleteTokens()
    refreshInput()
  }

  fun clearInput() {
    _input.clearText()
    refreshInput()
  }

  fun updateRadianMode(newValue: Boolean) =
    viewModelScope.launch {
      requestedRadianMode = newValue
      refreshInput()
      userPrefsRepository.updateRadianMode(newValue)
    }

  fun updateAdditionalButtons(newValue: Boolean) =
    viewModelScope.launch { userPrefsRepository.updateAdditionalButtons(newValue) }

  fun updateInverseMode(newValue: Boolean) =
    viewModelScope.launch { userPrefsRepository.updateInverseMode(newValue) }

  fun updateInitialPartialHistoryView(newValue: Boolean) =
    viewModelScope.launch {
      if (_prefs.value?.initialPartialHistoryView != newValue) {
        userPrefsRepository.updateInitialPartialHistoryView(newValue)
      }
    }

  fun clearHistory() = viewModelScope.launch { calculatorHistoryRepository.clear() }

  fun deleteHistoryItem(item: CalculatorHistoryItem) =
    viewModelScope.launch { calculatorHistoryRepository.delete(item.id) }

  fun onEqualClick() =
    viewModelScope.launch {
      refreshInput()
      val request = calculation.begin() ?: return@launch
      val preview = (_result.value as? CalculationResult.Success)?.text
      previewJob?.cancel()
      previewJob = null
      val (calculated, fractional) = try {
        withContext(Dispatchers.Default) {
          val decimal = preview ?: evaluate(request.text, request.radianMode, KRoundingMode.HALF_EVEN) { ensureActive() }
            .toFormattedString(request.precision)
          val fraction = if (request.fractionalOutput) {
            evaluate(request.text, request.radianMode, KRoundingMode.DOWN) { ensureActive() }.toFractionalString()
          } else ""
          decimal.replace("-", Token.Operator.MINUS) to fraction
        }
      } catch (error: CancellationException) {
        throw error
      } catch (error: Exception) {
        if (isCurrent(request)) {
          calculation.fail()
          _result.value = when (error) {
            is ExpressionException.DivideByZero -> CalculationResult.DivideByZeroError
            is ExpressionException.TooBig -> CalculationResult.TooBigError
            else -> CalculationResult.Error
          }
        }
        return@launch
      }

      calculatorHistoryRepository.add(expression = request.text, result = calculated)
      if (!isCurrent(request)) return@launch
      calculation.finish(calculated)
      savedStateHandle[_inputKey] = calculated
      _input.setTextAndPlaceCursorAtEnd(calculated)
      _result.value = CalculationResult.Success(fractional)
    }
}

internal data class CalculationRequest(
  val text: String,
  val radianMode: Boolean,
  val precision: Int,
  val fractionalOutput: Boolean,
)

private fun CalculatorPreferences.request(text: String, requestedRadianMode: Boolean?) =
  CalculationRequest(text, requestedRadianMode ?: radianMode, digitsPrecision, fractionalOutput)

internal class CalculationState {
  var current: CalculationRequest? = null
    private set
  var confirming = false
    private set
  var confirmed = false
    private set

  fun accepts(request: CalculationRequest, live: CalculationRequest?): Boolean =
    current === request && request == live

  fun change(request: CalculationRequest): Boolean {
    if (current == request) return false
    current = request
    confirming = false
    confirmed = false
    return true
  }

  fun invalidate() {
    current = null
    confirming = false
    confirmed = false
  }

  fun begin(): CalculationRequest? {
    val request = current ?: return null
    if (confirmed || confirming || !request.text.isExpression()) return null
    confirming = true
    return request.copy().also { current = it }
  }

  fun fail() {
    confirming = false
  }

  fun finish(text: String) {
    current = current?.copy(text = text)
    confirming = false
    confirmed = true
  }

  fun addTokens(input: TextFieldState, tokens: String) {
    if (!confirmed) {
      input.addTokens(tokens)
      return
    }
    val text = input.text.toString()
    invalidate()
    input.setTextAndPlaceCursorAtEnd(
      if (tokens in Token.Digit.allWithDot) tokens else continueResult(text, tokens)
    )
  }

  fun addHistoryEntry(input: TextFieldState, text: String) {
    if (!confirmed) {
      input.addTokens(text)
      return
    }
    invalidate()
    input.setTextAndPlaceCursorAtEnd(text)
  }
}

internal class ResultInputTransformation(
  private val calculation: CalculationState,
  private val onInsert: () -> Unit,
) : InputTransformation {
  override fun TextFieldBuffer.transformInput() {
    if (!calculation.confirmed) return
    val ranges = insertedRanges().filter { it.length > 0 }
    if (ranges.isEmpty()) return
    val inserted = asCharSequence().substring(ranges.minOf { it.min }, ranges.maxOf { it.max })
    val startsNew = inserted.first().toString() in Token.Digit.allWithDot
    replace(0, length, if (startsNew) inserted else continueResult(originalText.toString(), inserted))
    placeCursorAtEnd()
    calculation.invalidate()
    onInsert()
  }
}

private fun continueResult(result: String, added: String): String =
  if (result.startsWith(Token.Operator.MINUS) && added.startsWith(Token.Operator.POWER)) "($result)$added"
  else result + added

internal fun previewResult(
  input: String,
  radianMode: Boolean,
  precision: Int,
  checkActive: () -> Unit = {},
): CalculationResult =
  try {
    CalculationResult.Success(
      evaluate(input, radianMode, KRoundingMode.HALF_EVEN, checkActive).toFormattedString(precision)
    )
  } catch (e: CancellationException) {
    throw e
  } catch (e: ExpressionException.DivideByZero) {
    CalculationResult.DivideByZeroError
  } catch (e: ExpressionException.TooBig) {
    CalculationResult.TooBigError
  } catch (e: Exception) {
    CalculationResult.Empty
  }

private fun evaluate(
  input: String,
  radianMode: Boolean,
  roundingMode: KRoundingMode,
  checkActive: () -> Unit,
): KBigDecimal =
  Expression(input, radianMode, roundingMode, checkActive).calculate().also {
    if (it.abs().isGreaterThan(maxCalculationResult)) throw ExpressionException.TooBig()
  }
