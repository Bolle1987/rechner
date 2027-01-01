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

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BackupCancelledException : CancellationException("Backup canceled")

class BackupProgress {
    data class Status(val completed: Int, val total: Int, val canCancel: Boolean)

    private val lock = Any()
    private val visible = MutableStateFlow<Status?>(null)
    val status = visible.asStateFlow()
    private var current = Status(0, 0, true)
    private var canceled = false
    private var running = false
    private var shownAt: Long? = null

    suspend fun <T> run(action: suspend () -> T): T = coroutineScope {
        synchronized(lock) {
            check(!running)
            running = true
            canceled = false
            current = Status(0, 0, true)
        }
        val timer = launch {
            delay(1_000)
            synchronized(lock) {
                if (current.canCancel) {
                    shownAt = System.nanoTime() / 1_000_000
                    visible.value = current
                }
            }
        }
        try {
            action()
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            checkCancelled()
            throw error
        } finally {
            synchronized(lock) {
                current = current.copy(canCancel = false)
                if (shownAt != null) visible.value = current
            }
            withContext(NonCancellable) {
                timer.cancelAndJoin()
                val remaining = synchronized(lock) { shownAt?.let { 500 - (System.nanoTime() / 1_000_000 - it) } ?: 0 }
                if (remaining > 0) delay(remaining)
                synchronized(lock) {
                    visible.value = null
                    shownAt = null
                    running = false
                }
            }
        }
    }

    fun update(completed: Int, total: Int) = synchronized(lock) {
        current = current.copy(completed = completed, total = total)
        if (shownAt != null) visible.value = current
    }

    fun cancel() = synchronized(lock) {
        if (running && current.canCancel) {
            canceled = true
            current = current.copy(canCancel = false)
            if (shownAt != null) visible.value = current
        }
    }

    fun checkCancelled() = synchronized(lock) {
        if (canceled) throw BackupCancelledException()
    }

    fun finish() = synchronized(lock) {
        if (canceled) throw BackupCancelledException()
        current = current.copy(canCancel = false)
        if (shownAt != null) visible.value = current
    }
}
