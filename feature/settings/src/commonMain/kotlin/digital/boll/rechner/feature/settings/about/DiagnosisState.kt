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

package digital.boll.rechner.feature.settings.about

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.pluralStringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.diagnosis_crashes

internal class DiagnosisState(val unsaved: Int, val save: () -> Unit, val messages: @Composable () -> Unit)

@Composable
internal fun crashCountText(state: DiagnosisState): String? =
  if (state.unsaved > 0) {
    pluralStringResource(Res.plurals.diagnosis_crashes, state.unsaved, state.unsaved).replace(' ', '\u00A0')
  } else null

@Composable internal expect fun rememberDiagnosis(): DiagnosisState
