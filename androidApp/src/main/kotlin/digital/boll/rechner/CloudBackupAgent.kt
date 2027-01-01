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

package digital.boll.rechner

import android.app.backup.BackupAgent
import android.app.backup.BackupDataInput
import android.app.backup.BackupDataOutput
import android.app.backup.FullBackupDataOutput
import android.os.ParcelFileDescriptor
import digital.boll.rechner.core.backup.discardUnreadableDatabase
import digital.boll.rechner.core.datastore.cloudBackupEnabled

class CloudBackupAgent : BackupAgent() {
  override fun onBackup(oldState: ParcelFileDescriptor?, data: BackupDataOutput?, newState: ParcelFileDescriptor?) = Unit

  override fun onRestore(data: BackupDataInput?, appVersionCode: Int, newState: ParcelFileDescriptor?) = Unit

  override fun onFullBackup(data: FullBackupDataOutput) {
    val transfer = data.transportFlags and FLAG_DEVICE_TO_DEVICE_TRANSFER != 0
    if (transfer || cloudBackupEnabled(this)) super.onFullBackup(data)
  }

  override fun onRestoreFinished() = discardUnreadableDatabase(this)
}
