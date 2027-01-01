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

package digital.boll.rechner.feature.settings.backup

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import digital.boll.rechner.core.backup.BackupCancelledException
import digital.boll.rechner.core.backup.BackupContents
import digital.boll.rechner.core.backup.BackupManager
import digital.boll.rechner.core.backup.BackupPart
import digital.boll.rechner.core.backup.BackupProgress
import digital.boll.rechner.core.backup.BackupVerificationException
import digital.boll.rechner.core.backup.InvalidBackup
import digital.boll.rechner.core.common.stateIn
import digital.boll.rechner.core.database.RechnerDatabaseAndroid
import digital.boll.rechner.feature.settings.updateWidgets
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class BackupViewModel(
  private val database: RechnerDatabaseAndroid,
  private val preferences: androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences>,
) : ViewModel() {
  private val _isInProgress = MutableStateFlow(false)
  private val _reading = MutableStateFlow(false)
  val reading = _reading.asStateFlow()
  private val _saving = MutableStateFlow(false)
  val saving = _saving.asStateFlow()
  val backupProgress = BackupProgress()
  private val _error = MutableStateFlow<BackupError?>(null)
  private var backupJob: Job? = null

  val uiState =
    combine(_isInProgress, _error) { isInProgress, error ->
        if (isInProgress) BackupUIState.InProgress else BackupUIState.Ready(error)
      }
      .stateIn(viewModelScope, BackupUIState.Loading)

  val backupChoice = MutableStateFlow<BackupContents?>(null)

  val restoreChoice = MutableStateFlow<BackupContents?>(null)

  private val busy get() = backupJob?.isCompleted == false || backupChoice.value != null || restoreChoice.value != null

  fun checkBackup(context: Context) {
    if (busy) return
    backupJob = viewModelScope.launch {
      try {
        backupChoice.value = BackupManager(preferences).checkExport(context, database)
      } catch (e: Exception) {
        Logger.e(e, tag = TAG) { "Failed to read the data to back up" }
        _error.update { BackupError.BACKUP }
      }
    }
  }

  fun backup(context: Context, uri: Uri, parts: Set<BackupPart>, cancelMessage: String) {
    if (busy) return
    backupJob = viewModelScope.launch {
      _saving.value = true
      try {
        backupProgress.run {
          BackupManager(preferences).backup(context, uri, database, parts, backupProgress)
        }
        Toast.makeText(context, digital.boll.rechner.core.common.R.string.saved, Toast.LENGTH_SHORT).show()
      } catch (_: BackupCancelledException) {
        Toast.makeText(context, cancelMessage, Toast.LENGTH_SHORT).show()
      } catch (e: CancellationException) {
        throw e
      } catch (e: BackupVerificationException) {
        Logger.e(e, tag = TAG) { "Failed to verify the prepared backup" }
        _error.update { BackupError.VERIFICATION }
      } catch (e: Exception) {
        Logger.e(e, tag = TAG) { "Failed to back up data to file" }
        _error.update { BackupError.BACKUP }
      } finally {
        _saving.value = false
      }
    }
  }

  fun read(context: Context, uri: Uri) {
    if (busy) return
    backupJob = viewModelScope.launch {
      _reading.value = true
      try {
        val contents = BackupManager(preferences).read(context.applicationContext, uri)
        if (contents.parts.isEmpty()) _error.update { BackupError.NOTHING_TO_RESTORE }
        else restoreChoice.value = contents
      } catch (e: CancellationException) {
        throw e
      } catch (e: InvalidBackup) {
        ensureActive()
        Logger.e(e, tag = TAG) { "Not a valid backup file" }
        _error.update { BackupError.INVALID }
      } catch (e: Exception) {
        ensureActive()
        Logger.e(e, tag = TAG) { "Failed to read backup file" }
        _error.update { BackupError.RESTORE }
      } finally {
        _reading.value = false
      }
    }
  }

  fun cancelRead() {
    if (_reading.value) backupJob?.cancel()
  }

  /** The restore dialog names a backup of another app, so confirming it approves that app. */
  fun restore(context: Context, contents: BackupContents, parts: Set<BackupPart>) {
    if (backupJob?.isCompleted == false || restoreChoice.value !== contents) return
    restoreChoice.value = null
    _isInProgress.value = true
    backupJob =
      viewModelScope.launch(Dispatchers.IO) {
        try {
          BackupManager(preferences).restore(context, contents, database, parts, approvedApp = contents.sourceApp)
          updateWidgets(context)
          kotlinx.coroutines.withContext(Dispatchers.Main) {
            android.widget.Toast.makeText(context, digital.boll.rechner.core.common.R.string.restore_done,
              android.widget.Toast.LENGTH_SHORT).show()
          }
        } catch (e: Exception) {
          Logger.e(e, tag = TAG) { "Failed to restore data from backup file" }
          _error.update { BackupError.RESTORE }
        }
        _isInProgress.update { false }
      }
  }

  fun pickerFailed(error: BackupError) {
    _error.update { error }
  }

  fun dismissError() {
    _error.update { null }
  }
}

private const val TAG = "BackupViewModel"
