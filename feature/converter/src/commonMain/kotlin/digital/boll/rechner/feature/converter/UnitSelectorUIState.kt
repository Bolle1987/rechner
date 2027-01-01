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

package digital.boll.rechner.feature.converter

import androidx.compose.foundation.text.input.TextFieldState
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.data.converter.UnitSearchResultItem
import digital.boll.rechner.core.model.converter.UnitGroup
import digital.boll.rechner.core.model.converter.unit.BasicUnit

internal sealed class UnitSelectorUIState {
  data object Loading : UnitSelectorUIState()

  data class UnitFrom(
    val query: TextFieldState,
    val unitFromId: String,
    val shownUnitGroups: List<UnitGroup>,
    val showFavoritesOnly: Boolean,
    val units: Map<UnitGroup, List<UnitSearchResultItem>>?,
    val unitsQuery: String,
    val selectedUnitGroup: UnitGroup?,
  ) : UnitSelectorUIState()

  data class UnitTo(
    val query: TextFieldState,
    val unitTo: BasicUnit,
    val showFavoritesOnly: Boolean,
    val units: Map<UnitGroup, List<UnitSearchResultItem>>?,
    val unitsQuery: String,
    val scale: Int,
    val formatterSymbols: FormatterSymbols,
  ) : UnitSelectorUIState()
}
