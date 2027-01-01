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

package digital.boll.rechner.feature.geometry

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.common.stateIn
import digital.boll.rechner.core.datastore.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update

internal class GeometryViewModel(userPreferencesRepository: UserPreferencesRepository) :
  ViewModel() {
  private val fields: Map<GeometryShape, List<TextFieldState>> =
    GeometryShape.entries.associateWith { shape -> shape.inputs.map { TextFieldState() } }
  private val shape = MutableStateFlow(GeometryShape.CIRCLE)

  val uiState =
    combine(userPreferencesRepository.formattingPrefs, shape) { prefs, shape ->
        GeometryUIState.Ready(
          shape = shape,
          fields = fields.getValue(shape),
          formatterSymbols = prefs.formatterSymbols,
        )
      }
      .stateIn(viewModelScope, GeometryUIState.Loading)

  fun selectShape(shape: GeometryShape) = this.shape.update { shape }
}

internal sealed interface GeometryUIState {
  data object Loading : GeometryUIState

  data class Ready(
    val shape: GeometryShape,
    val fields: List<TextFieldState>,
    val formatterSymbols: FormatterSymbols,
  ) : GeometryUIState
}
