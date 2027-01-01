/*
 * Unitto is a calculator for Android
 * Copyright (c) 2022-2026 Elshan Agaev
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

package digital.boll.rechner.feature.converter

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import digital.boll.rechner.core.common.stateIn
import digital.boll.rechner.core.data.converter.ConverterResult
import digital.boll.rechner.core.data.converter.UnitConverterRepository
import digital.boll.rechner.core.data.region.currencyOf
import digital.boll.rechner.core.data.region.deviceCountry
import digital.boll.rechner.core.datastore.ConverterPreferences
import digital.boll.rechner.core.datastore.UserPreferencesRepository
import digital.boll.rechner.core.expression.ExpressionException
import digital.boll.rechner.core.model.converter.unit.BasicUnit
import digital.boll.rechner.core.navigation.ConverterStartRoute
import digital.boll.rechner.core.ui.textfield.getTextFieldState
import digital.boll.rechner.core.ui.textfield.observe
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class ConverterViewModel(
  private val userPrefsRepository: UserPreferencesRepository,
  private val unitsRepo: UnitConverterRepository,
  private val args: ConverterStartRoute,
  private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
  private var _conversionJob: Job? = null
  private val _converterMainInputKey = "CONVERTER_INPUT_1"
  private val _converterSecondaryInputKey = "CONVERTER_INPUT_2"
  private val _mainInput = savedStateHandle.getTextFieldState(_converterMainInputKey)
  private val _secondaryInput = savedStateHandle.getTextFieldState(_converterSecondaryInputKey)
  private val _output = MutableStateFlow<ConverterResult>(ConverterResult.Loading)
  private val _currencyRateUpdateState = unitsRepo.currencyRateUpdateState
  private val _unitFromId = MutableStateFlow<String?>(null)
  private val _unitToId = MutableStateFlow<String?>(null)
  private val _unitFrom =
    _unitFromId
      .mapLatest { it?.let { unitsRepo.getById(it) } }
      .flowOn(Dispatchers.Default)
      .stateIn(viewModelScope, null)

  private val _unitTo =
    _unitToId
      .mapLatest { it?.let { unitsRepo.getById(it) } }
      .flowOn(Dispatchers.Default)
      .stateIn(viewModelScope, null)

  val uiState: StateFlow<ConverterUIState> =
    combine(
        _output,
        _unitFrom,
        _unitTo,
        _currencyRateUpdateState,
        userPrefsRepository.converterPrefs,
      ) { outputValue, unitFromValue, unitToValue, currencyRateUpdateState, prefs ->
        if (unitFromValue == null) return@combine ConverterUIState.Loading
        if (unitToValue == null) return@combine ConverterUIState.Loading

        whenBothAre<BasicUnit.Default>(unitFromValue, unitToValue) { unitFrom, unitTo ->
          return@combine ConverterUIState.Default(
            mainInput = _mainInput,
            secondaryInput = _secondaryInput,
            result = outputValue,
            unitFrom = unitFrom,
            unitTo = unitTo,
            keypadLayout = prefs.keypadLayout,
            formatterSymbols = prefs.formatterSymbols,
            scale = prefs.digitsPrecision,
            currencyRateUpdateState = currencyRateUpdateState,
            clearKeyLabel = prefs.clearKeyLabel,
          )
        }

        whenBothAre<BasicUnit.NumberBase>(unitFromValue, unitToValue) { unitFrom, unitTo ->
          return@combine ConverterUIState.NumberBase(
            input = _mainInput,
            result = outputValue,
            unitFrom = unitFrom,
            unitTo = unitTo,
          )
        }

        return@combine ConverterUIState.Loading
      }
      .stateIn(viewModelScope, ConverterUIState.Loading)

  init {
    loadInitialUnits()
  }

  suspend fun observeInput() {
    val mainInputFlow =
      _mainInput.observe().onEach { savedStateHandle[_converterMainInputKey] = _mainInput.text }
    val secondaryInputFlow =
      _secondaryInput.observe().onEach { savedStateHandle[_converterSecondaryInputKey] = _secondaryInput.text }

    combine(mainInputFlow, secondaryInputFlow, _unitFromId, _unitToId, userPrefsRepository.converterPrefs) {
        mainInputValue,
        secondaryInputValue,
        unitFromIdValue,
        unitToIdValue,
        converterPrefsValue ->
        convert(
          mainInputValue = mainInputValue.toString(),
          secondaryInputValue = secondaryInputValue.toString(),
          unitFromIdValue = unitFromIdValue,
          unitToIdValue = unitToIdValue,
          prefs = converterPrefsValue,
        )
      }
      .collectLatest {}
  }

  fun retryConvert() {
    viewModelScope.launch {
      val prefs = userPrefsRepository.converterPrefs.first()
      convert(
        mainInputValue = _mainInput.text.toString(),
        secondaryInputValue = _secondaryInput.text.toString(),
        unitFromIdValue = _unitFromId.value,
        unitToIdValue = _unitToId.value,
        prefs = prefs,
      )
    }
  }

  fun updateUnitFromId(id: String) =
    viewModelScope.launch {
      val own =
        userPrefsRepository.regionPrefs.first().regionCurrency.ifEmpty { currencyOf(deviceCountry()) }
      val pairId = unitsRepo.getPairId(id, own)

      _unitFromId.update { id }
      _unitToId.update { pairId }

      unitsRepo.incrementCounter(id)
      updateLatestPairOfUnits()
    }

  fun updateUnitToId(id: String) =
    viewModelScope.launch {
      _unitToId.update { id }
      unitsRepo.incrementCounter(id)
      setPair()
      updateLatestPairOfUnits()
    }

  fun swapUnits(newUnitFromId: String, newInputToId: String) =
    viewModelScope.launch {
      _unitFromId.update { newUnitFromId }
      _unitToId.update { newInputToId }
      setPair()
      updateLatestPairOfUnits()
    }

  fun convert(
    mainInputValue: String,
    secondaryInputValue: String,
    unitFromIdValue: String?,
    unitToIdValue: String?,
    prefs: ConverterPreferences,
  ) {
    _conversionJob?.cancel()
    _conversionJob =
      viewModelScope.launch {
        _output.updateConversion {
          unitsRepo.convert(
            unitFromId = unitFromIdValue ?: return@launch,
            unitToId = unitToIdValue ?: return@launch,
            mainValue = mainInputValue,
            secondaryValue = secondaryInputValue,
            formatTime = prefs.unitConverterFormatTime,
          )
        }
      }
  }

  private fun loadInitialUnits() =
    viewModelScope.launch {
      if (canUseUnitIdsFromArgs()) {
        _unitFromId.update { args.unitFromId }
        _unitToId.update { args.unitToId }
      } else {
        val prefs = userPrefsRepository.converterPrefs.first()
        _unitFromId.update { prefs.latestLeftSide }
        _unitToId.update { prefs.latestRightSide }
      }
    }

  private fun setPair() =
    viewModelScope.launch {
      unitsRepo.setPair(
        id = _unitFromId.value ?: return@launch,
        pairId = _unitToId.value ?: return@launch,
      )
    }

  private fun updateLatestPairOfUnits() =
    viewModelScope.launch {
      userPrefsRepository.updateLatestPairOfUnits(
        unitFrom = _unitFromId.value ?: return@launch,
        unitTo = _unitToId.value ?: return@launch,
      )
    }

  private suspend fun canUseUnitIdsFromArgs(): Boolean {
    if (args.unitFromId.isBlank() || args.unitToId.isBlank()) return false
    try {
      // if this fails, this unit id pair is not valid
      unitsRepo.getById(args.unitFromId)
      unitsRepo.getById(args.unitToId)
      return true
    } catch (e: NoSuchElementException) {
      Logger.e(e, tag = TAG) { "Failed to extract unit ids from args" }
      return false
    }
  }

  private inline fun <reified T> whenBothAre(
    mainValue: Any?,
    secondaryValue: Any?,
    block: (v1: T, v2: T) -> Unit,
  ) {
    if ((mainValue is T) and (secondaryValue is T)) block(mainValue as T, secondaryValue as T)
  }

  override fun onCleared() {
    super.onCleared()
    viewModelScope.cancel()
  }
}

internal suspend inline fun MutableStateFlow<ConverterResult>.updateConversion(convert: () -> ConverterResult) {
  val result =
    try {
      convert()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (e !is ExpressionException && e !is NumberFormatException) {
        Logger.w(e, tag = TAG) { "Failed to convert" }
      }
      ConverterResult.Empty
    }
  currentCoroutineContext().ensureActive()
  value = result
}

private const val TAG = "ConverterViewModel"
