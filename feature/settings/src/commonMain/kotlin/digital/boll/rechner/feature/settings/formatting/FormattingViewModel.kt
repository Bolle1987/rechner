/*
 * Unitto is a calculator for Android
 * Copyright (c) 2023-2026 Elshan Agaev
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

package digital.boll.rechner.feature.settings.formatting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import digital.boll.rechner.core.common.MAX_PRECISION
import digital.boll.rechner.core.common.stateIn
import digital.boll.rechner.core.data.region.RegionRepository
import digital.boll.rechner.core.data.region.TaxRates
import digital.boll.rechner.core.data.region.currencyOf
import digital.boll.rechner.core.data.region.deviceCountry
import digital.boll.rechner.core.data.region.taxRate
import digital.boll.rechner.core.datastore.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class FormattingViewModel(
  private val userPreferencesRepository: UserPreferencesRepository,
  private val regionRepository: RegionRepository,
  private val updateWidgets: () -> Unit,
) : ViewModel() {
  private val prefs = userPreferencesRepository.formattingPrefs
  private val _taxRateUpdate = MutableStateFlow<TaxRateUpdate>(TaxRateUpdate.Idle)
  val taxRateUpdate: StateFlow<TaxRateUpdate> = _taxRateUpdate

  val uiState =
    combine(prefs, userPreferencesRepository.regionPrefs, regionRepository.fetchedRates) {
        mainPrefs,
        region,
        fetched ->
        val country = deviceCountry()
        FormattingUIState(
          precision = mainPrefs.digitsPrecision,
          formatterSymbols = mainPrefs.formatterSymbols,
          region =
            RegionUIState(
              country = country,
              currency = region.regionCurrency,
              autoCurrency = currencyOf(country),
              ownTaxRate = region.regionTaxRate,
              autoTaxRate = taxRate("", country, fetched),
              taxRate = taxRate(region.regionTaxRate, country, fetched),
              isEu = country in TaxRates.euStandardRates,
            ),
        )
      }
      .stateIn(viewModelScope, null)

  /** Empty for the currency of the phone's region. */
  fun updateCurrency(currency: String) =
    viewModelScope.launch { userPreferencesRepository.updateRegionCurrency(currency) }

  /** Empty for the rate of the phone's region. */
  fun updateTaxRate(rate: String) =
    viewModelScope.launch { userPreferencesRepository.updateRegionTaxRate(rate) }

  fun updateTaxRates() {
    if (_taxRateUpdate.value == TaxRateUpdate.Running) return
    _taxRateUpdate.value = TaxRateUpdate.Running
    viewModelScope.launch {
      _taxRateUpdate.value =
        runCatching { regionRepository.updateTaxRates() }
          .fold({ TaxRateUpdate.Done(it) }, { TaxRateUpdate.Failed })
    }
  }

  fun resetTaxRateUpdate() {
    if (_taxRateUpdate.value != TaxRateUpdate.Running) _taxRateUpdate.value = TaxRateUpdate.Idle
  }

  /** @see UserPreferencesRepository.updateDigitsPrecision */
  fun updatePrecision(precision: Int) =
    viewModelScope.launch {
      userPreferencesRepository.updateDigitsPrecision(precision.coerceIn(0, MAX_PRECISION))
      updateWidgets()
    }

  /** @see UserPreferencesRepository.updateFormatterSymbols */
  fun updateFormatterSymbols(groupingSeparator: String, decimalSeparator: String, indianGrouping: Boolean) =
    viewModelScope.launch {
      userPreferencesRepository.updateFormatterSymbols(groupingSeparator, decimalSeparator, indianGrouping)
      updateWidgets()
    }
}
