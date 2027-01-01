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

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.common.stateIn
import digital.boll.rechner.core.data.region.RegionRepository
import digital.boll.rechner.core.data.region.deviceCountry
import digital.boll.rechner.core.data.region.taxRate
import digital.boll.rechner.core.datastore.UserPreferencesRepository
import digital.boll.rechner.core.ui.textfield.toPlainDecimalOrNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class PercentViewModel(
  private val userPreferencesRepository: UserPreferencesRepository,
  private val regionRepository: RegionRepository,
) : ViewModel() {
  private val fields: Map<PercentField, TextFieldState> =
    PercentField.entries.associateWith { TextFieldState() }
  private val options = MutableStateFlow(PercentOptions())

  init {
    viewModelScope.launch {
      val region = userPreferencesRepository.regionPrefs.first()
      val fetched = regionRepository.fetchedRates.first()
      val decimalSeparator = userPreferencesRepository.formattingPrefs.first().formatterSymbols.decimalSeparator
      val rate =
        region.percentTaxRate.ifEmpty {
          taxRate(region.regionTaxRate, deviceCountry(), fetched).rate.orEmpty()
        }
      val state = fields.getValue(PercentField.VAT_RATE)
      state.setTextAndPlaceCursorAtEnd(rate.replace(".", decimalSeparator))
      snapshotFlow { state.text.toString() }
        .drop(1)
        .collect { text ->
          val value = text.taxRateToStore() ?: return@collect
          userPreferencesRepository.updatePercentTaxRate(value)
        }
    }
  }

  val uiState =
    combine(
        userPreferencesRepository.formattingPrefs,
        userPreferencesRepository.settingsLookPrefs,
        options,
      ) { prefs, look, options ->
        PercentUIState.Ready(
          options = options,
          fields = fields,
          formatterSymbols = prefs.formatterSymbols,
          choiceSheet = look.choiceSheet,
        )
      }
      .stateIn(viewModelScope, PercentUIState.Loading)

  fun updateOptions(block: (PercentOptions) -> PercentOptions) = options.update(block)
}

internal fun String.taxRateToStore(): String? = if (isEmpty()) "" else toPlainDecimalOrNull()

internal data class PercentOptions(
  val mode: PercentMode = PercentMode.VALUE,
  val discountMode: DiscountMode = DiscountMode.AFTER_DISCOUNT,
  val add: Boolean = true,
  val more: Boolean = true,
  val amountIsGross: Boolean = true,
)

internal sealed interface PercentUIState {
  data object Loading : PercentUIState

  data class Ready(
    val options: PercentOptions,
    val fields: Map<PercentField, TextFieldState>,
    val formatterSymbols: FormatterSymbols,
    val choiceSheet: Boolean,
  ) : PercentUIState
}
