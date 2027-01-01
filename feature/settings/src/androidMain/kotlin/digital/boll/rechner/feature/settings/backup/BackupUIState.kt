/*
 * Unitto is a calculator for Android
 * Copyright (c) 2024 Elshan Agaev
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

package digital.boll.rechner.feature.settings.backup

internal sealed class BackupUIState {
  data object Loading : BackupUIState()

  data class Ready(val error: BackupError?) : BackupUIState()

  data object InProgress: BackupUIState()
}

internal enum class BackupError {
  BACKUP,
  VERIFICATION,
  INVALID,
  NOTHING_TO_RESTORE,
  RESTORE,
  NO_PICKER_BACKUP,
  NO_PICKER_RESTORE,
  PICKER_DENIED_BACKUP,
  PICKER_DENIED_RESTORE,
}
