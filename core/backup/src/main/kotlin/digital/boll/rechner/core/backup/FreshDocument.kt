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

package digital.boll.rechner.core.backup

import android.content.ContentResolver
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.SystemClock
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import android.util.Log
import java.io.FileNotFoundException
import java.io.IOException
import java.io.OutputStream
import java.util.concurrent.CancellationException

@PublishedApi
internal inline fun <T : Any> writeFreshDocument(
    target: T,
    size: (T) -> Long?,
    write: (T) -> Unit,
    delete: (T) -> Unit,
): T {
    val wasEmpty = size(target) == 0L
    return runCatching {
        write(target)
        target
    }.onFailure { error ->
        if (wasEmpty) runCatching { delete(target) }.exceptionOrNull()?.let(error::addSuppressed)
    }.getOrThrow()
}

inline fun ContentResolver.writeFreshDocument(
    existing: Set<Uri> = emptySet(),
    create: () -> Uri?,
    mode: String = "wt",
    verify: (Uri) -> Unit = {},
    write: (OutputStream) -> Unit,
): Uri {
    val candidate = create()
    val target = candidate?.takeUnless { it in existing }
        ?: throw IOException(if (candidate == null) "Document could not be created" else "Document already exists")
    return withFreshDocument(target) { uri ->
        openOutputStream(uri, mode)?.use(write) ?: throw FileNotFoundException("Document unavailable")
        verify(uri)
    }
}

inline fun ContentResolver.withFreshDocument(
    target: Uri,
    write: (Uri) -> Unit,
): Uri = writeFreshDocument(
    target,
    { uri ->
        runCatching {
            query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                val column = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (column >= 0 && cursor.moveToFirst() &&
                    cursor.getType(column) == Cursor.FIELD_TYPE_INTEGER
                ) {
                    cursor.getLong(column)
                } else {
                    null
                }
            }
        }.getOrNull()
    },
    write,
    { uri -> DocumentsContract.deleteDocument(this, uri) },
)

class BackupVerificationException(cause: Throwable) : IOException(cause)

private const val BACKUP_NANOS_PER_MILLISECOND = 1_000_000.0

@Suppress("TooGenericExceptionCaught")
internal inline fun <T> verifyBackup(context: Context, action: () -> T): T {
    val started = SystemClock.elapsedRealtimeNanos()
    var status = "FAILED"
    try {
        return action().also { status = "OK" }
    } catch (error: CancellationException) {
        status = "CANCELED"
        throw error
    } catch (error: Exception) {
        throw BackupVerificationException(error)
    } finally {
        val elapsed = (SystemClock.elapsedRealtimeNanos() - started) / BACKUP_NANOS_PER_MILLISECOND
        Log.i("BackupVerification", "${context.packageName} $status $elapsed ms")
    }
}
