/*
 * Unitto is a calculator for Android
 * Copyright (c) 2023-2025 Elshan Agaev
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

package digital.boll.rechner.core.backup

import android.content.Context
import android.net.Uri
import digital.boll.rechner.core.database.RechnerDatabaseAndroid
import java.io.ByteArrayOutputStream
import java.io.FileNotFoundException
import java.io.InputStream
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

class BackupManager(private val preferences: androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences>? = null) {
  fun recoverInterruptedRestore(context: Context) {
    recoverJsonRestore(context)
  }

  suspend fun checkExport(context: Context, database: RechnerDatabaseAndroid): BackupContents = withContext(Dispatchers.IO) {
    BackupContents(JsonBackup(context, requireNotNull(preferences), database).current())
  }

  suspend fun backup(
    context: Context,
    uri: Uri,
    database: RechnerDatabaseAndroid,
    parts: Set<BackupPart> = BackupPart.entries.toSet(),
    progress: BackupProgress? = null,
  ) {
    withContext(Dispatchers.IO) {
      val scope = currentCoroutineContext()
      val check: () -> Unit = {
        scope.ensureActive()
        progress?.checkCancelled()
      }
      context.contentResolver.withFreshDocument(uri) { target ->
        check()
        val bytes = JsonBackup(context, requireNotNull(preferences), database).export(parts, check)
        check()
        verifyBackup(context) { JsonBackupFormat.decode(bytes, check) }
        check()
        progress?.update(0, bytes.size)
        val stream = context.contentResolver.openOutputStream(target, "wt") ?: throw FileNotFoundException("Document unavailable")
        stream.use { output ->
          var offset = 0
          while (offset < bytes.size) {
            check()
            val length = minOf(BUFFER_BYTES, bytes.size - offset)
            output.write(bytes, offset, length)
            offset += length
            progress?.update(offset, bytes.size)
          }
        }
        check()
        progress?.finish()
      }
    }
  }

  suspend fun read(context: Context, uri: Uri): BackupContents = withContext(Dispatchers.IO) {
    val input = context.contentResolver.openInputStream(uri) ?: throw FileNotFoundException()
    val bytes = input.use { it.readBackupBytes(MAX_JSON_BYTES) }
    ensureActive()
    try {
      BackupContents(JsonBackupFormat.decode(bytes) { ensureActive() })
    } catch (error: CancellationException) {
      throw error
    } catch (error: Exception) {
      throw InvalidBackup(error)
    }
  }

  suspend fun restore(context: Context, contents: BackupContents, database: RechnerDatabaseAndroid, parts: Set<BackupPart>, approvedApp: String? = null) =
    withContext(Dispatchers.IO) {
      JsonBackup(context, requireNotNull(preferences), database).restore(contents.json, parts, approvedApp)
    }
}

/** [RATES] holds both exchange and tax rates. */
enum class BackupPart(val code: String) {
  SETTINGS("SETTINGS"),
  HISTORY("HISTORY"),
  UNITS("UNITS"),
  TIME_ZONES("TIME_ZONES"),
  WIDGETS("WIDGETS"),
  RATES("RATES"),
}

class BackupContents internal constructor(internal val json: JsonContents) {
  val sourceApp: String get() = json.sourceApp

  val parts: Set<BackupPart> = json.parts

  fun count(part: BackupPart): Int? = json.count(part)
}

class BackupAppMismatch : IllegalArgumentException("Backup belongs to another app")

class InvalidBackup(cause: Throwable) : IllegalArgumentException("Not a valid backup", cause)

internal suspend fun InputStream.readBackupBytes(limit: Int): ByteArray {
  val scope = currentCoroutineContext()
  val buffer = ByteArray(BUFFER_BYTES)
  val bytes = ByteArrayOutputStream()
  while (true) {
    scope.ensureActive()
    val count = read(buffer, 0, minOf(buffer.size, limit - bytes.size() + 1))
    scope.ensureActive()
    if (count < 0) return bytes.toByteArray()
    if (count > limit - bytes.size()) throw InvalidBackup(IllegalArgumentException("Backup too large"))
    bytes.write(buffer, 0, count)
  }
}

private const val BUFFER_BYTES = 64 * 1024
