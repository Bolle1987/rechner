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

package digital.boll.rechner.feature.timezone

import android.icu.util.TimeZone
import android.icu.util.ULocale
import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import digital.boll.rechner.core.common.stateIn
import digital.boll.rechner.core.data.timezone.TimeZonesRepository
import digital.boll.rechner.core.model.timezone.SearchResultZone
import digital.boll.rechner.core.ui.textfield.observe
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AddTimeZoneViewModel(private val timezonesRepository: TimeZonesRepository) : ViewModel() {
  private var _searchJob: Job? = null
  private val _query = TextFieldState()
  private val _result = MutableStateFlow("" to emptyList<SearchResultZone>())

  val uiState =
    _result
      .mapLatest { (resultsQuery, zones) -> AddTimeZoneUIState.Ready(_query, zones, resultsQuery) }
      .stateIn(viewModelScope, AddTimeZoneUIState.Loading)

  suspend fun observeSearchFilters(locale: ULocale) {
    val queryFlow = _query.observe()

    combine(queryFlow, timezonesRepository.favoriteTimeZones) { queryFlowValue, _ ->
        search(queryFlowValue.toString(), locale)
      }
      .collectLatest {}
  }

  fun addToFavorites(timeZone: TimeZone) =
    viewModelScope.launch { timezonesRepository.addToFavorites(timeZone) }

  private fun search(query: String, locale: ULocale) {
    _searchJob?.cancel()
    _searchJob =
      viewModelScope.launch {
        val timezones = timezonesRepository.filter(query, locale)
        _result.update { query to timezones }
      }
  }
}
