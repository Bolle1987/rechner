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

package digital.boll.rechner.feature.datecalculator.addsubtract

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import digital.boll.rechner.core.common.combineBig
import digital.boll.rechner.core.common.stateIn
import digital.boll.rechner.core.datastore.UserPreferencesRepository
import digital.boll.rechner.core.ui.textfield.observe
import digital.boll.rechner.core.ui.textfield.toPlainDecimalOrNull
import java.time.ZonedDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update

internal const val MAX_YEARS_AND_MONTHS = 9_999.0
internal const val MAX_WEEKS_AND_DAYS = 99_999.0
internal const val MAX_HOURS = 9_999_999.0
internal const val MAX_MINUTES = 99_999_999.0

private fun CharSequence.amount(max: Double): Long? =
  if (isEmpty()) 0 else toPlainDecimalOrNull()?.toLongOrNull()?.takeIf { it in 0..max.toLong() }

internal class AddSubtractViewModel(userPreferencesRepository: UserPreferencesRepository) :
  ViewModel() {
  private val _initialDateTime = ZonedDateTime.now()
  private val _result = MutableStateFlow<ZonedDateTime?>(_initialDateTime)
  private val _start = MutableStateFlow(_initialDateTime)
  private val _addition = MutableStateFlow(true)
  private val _years = TextFieldState()
  private val _months = TextFieldState()
  private val _weeks = TextFieldState()
  private val _days = TextFieldState()
  private val _hours = TextFieldState()
  private val _minutes = TextFieldState()

  val uiState: StateFlow<AddSubtractUIState> =
    combine(_result, _start, _addition, userPreferencesRepository.addSubtractPrefs) {
        resultValue,
        startValue,
        additionValue,
        userPrefs ->
        return@combine AddSubtractUIState.Ready(
          addition = additionValue,
          start = startValue,
          result = resultValue,
          years = _years,
          months = _months,
          weeks = _weeks,
          days = _days,
          hours = _hours,
          minutes = _minutes,
          formatterSymbols = userPrefs.formatterSymbols,
        )
      }
      .stateIn(viewModelScope, AddSubtractUIState.Loading)

  suspend fun observeInput() {
    val yearsFlow = _years.observe()
    val monthsFlow = _months.observe()
    val weeksFlow = _weeks.observe()
    val daysFlow = _days.observe()
    val hoursFlow = _hours.observe()
    val minutesFlow = _minutes.observe()

    combineBig(
        _addition,
        _start,
        yearsFlow,
        monthsFlow,
        weeksFlow,
        daysFlow,
        hoursFlow,
        minutesFlow,
      ) {
        additionValue,
        startValue,
        yearsValue,
        monthsValue,
        weeksValue,
        daysValue,
        hoursValue,
        minutesValue ->
        calculate(
          additionValue,
          startValue,
          yearsValue.amount(MAX_YEARS_AND_MONTHS),
          monthsValue.amount(MAX_YEARS_AND_MONTHS),
          weeksValue.amount(MAX_WEEKS_AND_DAYS),
          daysValue.amount(MAX_WEEKS_AND_DAYS),
          hoursValue.amount(MAX_HOURS),
          minutesValue.amount(MAX_MINUTES),
        )
      }
      .collectLatest {}
  }

  fun updateStart(newValue: ZonedDateTime) = _start.update { newValue }

  fun updateAddition(newValue: Boolean) = _addition.update { newValue }

  private fun calculate(
    addition: Boolean,
    start: ZonedDateTime,
    years: Long?,
    months: Long?,
    weeks: Long?,
    days: Long?,
    hours: Long?,
    minutes: Long?,
  ) {
    if (years == null || months == null || weeks == null || days == null || hours == null || minutes == null) {
      _result.value = null
      return
    }
    _result.value =
      if (addition) {
        start
          .plusYears(years)
          .plusMonths(months)
          .plusWeeks(weeks)
          .plusDays(days)
          .plusHours(hours)
          .plusMinutes(minutes)
      } else {
        start
          .minusYears(years)
          .minusMonths(months)
          .minusWeeks(weeks)
          .minusDays(days)
          .minusHours(hours)
          .minusMinutes(minutes)
      }
  }
}
