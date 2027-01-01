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

package digital.boll.rechner.feature.settings.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import digital.boll.rechner.core.common.collectAsStateWithLifecycleKMP
import digital.boll.rechner.core.common.stateIn
import digital.boll.rechner.core.datastore.UserPreferencesRepository
import digital.boll.rechner.core.ui.LocalChoiceSheet
import org.jetbrains.compose.resources.StringResource
import org.koin.compose.viewmodel.koinViewModel
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.accent_blue
import rechner.core.common.generated.resources.accent_green
import rechner.core.common.generated.resources.accent_orange
import rechner.core.common.generated.resources.accent_pink
import rechner.core.common.generated.resources.accent_red
import rechner.core.common.generated.resources.accent_system
import rechner.core.common.generated.resources.accent_teal
import rechner.core.common.generated.resources.accent_violet

/** A null [seed] takes the accent from the wallpaper. */
enum class AccentColor(val label: StringResource, val seed: Color?) {
  SYSTEM(Res.string.accent_system, null),
  VIOLET(Res.string.accent_violet, Color(0xFF6C4FFF)),
  BLUE(Res.string.accent_blue, Color(0xFF1E63E9)),
  TEAL(Res.string.accent_teal, Color(0xFF00838F)),
  GREEN(Res.string.accent_green, Color(0xFF2E7D32)),
  ORANGE(Res.string.accent_orange, Color(0xFFE65100)),
  RED(Res.string.accent_red, Color(0xFFC62828)),
  PINK(Res.string.accent_pink, Color(0xFFC2185B));

  companion object {
    fun of(dynamic: Boolean, customColor: Long): AccentColor =
      if (dynamic) SYSTEM
      else entries.firstOrNull { it.seed?.value?.toLong() == customColor } ?: VIOLET
  }
}

internal class SettingsLookViewModel(userPrefsRepository: UserPreferencesRepository) : ViewModel() {
  val look = userPrefsRepository.settingsLookPrefs.stateIn(viewModelScope, null)
}

@Composable
internal fun SettingsLook(content: @Composable () -> Unit) {
  val viewModel: SettingsLookViewModel = koinViewModel()
  val look = viewModel.look.collectAsStateWithLifecycleKMP().value ?: return
  CompositionLocalProvider(
    LocalRowStyle provides RowStyle(cards = !look.settingsList, icons = look.settingsIcons),
    LocalChoiceSheet provides look.choiceSheet,
    content = content,
  )
}

@Composable
fun settingsPageColor(): Color {
  val viewModel: SettingsLookViewModel = koinViewModel()
  val look = viewModel.look.collectAsStateWithLifecycleKMP().value
  return pageColor(cards = look?.settingsList != true)
}
