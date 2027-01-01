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
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.common.KBigDecimal

internal sealed class BodyMassUIState {
  data object Loading : BodyMassUIState()

  data class Ready(
    val isMetric: Boolean,
    val mainHeight: TextFieldState,
    val secondaryHeight: TextFieldState,
    val weight: TextFieldState,
    val normalWeightRange: Pair<KBigDecimal, KBigDecimal>,
    val result: KBigDecimal,
    val formatterSymbols: FormatterSymbols,
  ) : BodyMassUIState()
}
