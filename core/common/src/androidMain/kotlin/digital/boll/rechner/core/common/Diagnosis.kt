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

package digital.boll.rechner.core.common

import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.content.Context
import android.database.sqlite.SQLiteDatabaseLockedException
import android.database.sqlite.SQLiteTableLockedException
import android.os.Build
import android.os.DeadObjectException
import android.system.ErrnoException
import android.system.OsConstants
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.InterruptedIOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.CountDownLatch
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive

object Diagnosis {
  private val hangsCollected = CountDownLatch(1)
  private const val KEEP = 3
  private const val TRACE_LIMIT = 20_000
  private const val DIRECTORY = "crashes"
  private const val PREFS = "diagnosis"
  private const val SAVED_UNTIL = "saved_until"
  private const val EXITS_CHECKED = "exits_checked"

  class Report(val bytes: ByteArray, val newest: Long)

  fun install(context: Context) {
    val app = context.applicationContext
    val previous = Thread.getDefaultUncaughtExceptionHandler()
    Thread.setDefaultUncaughtExceptionHandler { thread, error ->
      runCatching { record(app, System.currentTimeMillis(), "Crash in thread \"${thread.name}\"", error.stackTraceToString()) }
            .exceptionOrNull()?.let(error::addSuppressed)
      previous?.uncaughtException(thread, error)
    }
    Thread {
        if (runCatching { collectHangs(app) }.isFailure) android.util.Log.w("Diagnosis", "Cannot read exit history")
      hangsCollected.countDown()
    }.start()
  }

  fun header(context: Context, title: String, versionName: String): String = buildString {
    appendLine(title)
    appendLine("Created: " + time(System.currentTimeMillis()))
    appendLine("App: $versionName (${context.packageName})")
    appendLine("Android: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
    appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
  }

  fun unsaved(context: Context): Int {
    hangsCollected.await()
    val saved = prefs(context).getLong(SAVED_UNTIL, 0)
    return entries(context).count { stamp(it) > saved }
  }

  suspend fun collect(context: Context, details: suspend () -> String): Report {
    suspend fun read(): Report {
      currentCoroutineContext().ensureActive()
      hangsCollected.await()
      val header = details()
      val files = entries(context, strict = true)
      val text = buildString {
        appendLine(header)
        appendLine("Recent crashes: " + if (files.isEmpty()) "none" else files.size)
        files.forEach { file ->
          appendLine()
          append(file.readText())
        }
      }
      currentCoroutineContext().ensureActive()
      return Report(text.toByteArray(), files.maxOfOrNull(::stamp) ?: 0)
    }

    return try {
      read()
    } catch (error: Exception) {
      if (error is InterruptedIOException) throw error
      val cause = if (error is IOException) error.cause else error
      val busy = cause is ErrnoException && (cause.errno == OsConstants.EAGAIN || cause.errno == OsConstants.EBUSY)
      if (!busy && error !is SQLiteDatabaseLockedException && error !is SQLiteTableLockedException &&
        error !is DeadObjectException
      ) throw error
      delay(150)
      read()
    }
  }

  fun markSaved(context: Context, newest: Long) {
    val prefs = prefs(context)
    if (newest > prefs.getLong(SAVED_UNTIL, 0)) prefs.edit().putLong(SAVED_UNTIL, newest).apply()
  }

  @Synchronized
  private fun record(context: Context, at: Long, kind: String, trace: String) {
    val directory = File(context.filesDir, DIRECTORY).apply { mkdirs() }
    val info = context.packageManager.getPackageInfo(context.packageName, 0)
    File(directory, "$at.txt").writeText(buildString {
      appendLine("--- " + time(at) + " ---")
      appendLine("Build ${info.longVersionCode} · " + time(Config.BUILD_TIME))
      appendLine(kind)
      appendLine(trace.trimEnd())
    })
    entries(context).drop(KEEP).forEach { it.delete() }
  }

  private fun collectHangs(context: Context) {
    val prefs = prefs(context)
    val checked = prefs.getLong(EXITS_CHECKED, 0)
    val exits = context.getSystemService(ActivityManager::class.java).getHistoricalProcessExitReasons(null, 0, 0)
    exits.filter { it.reason == ApplicationExitInfo.REASON_ANR && it.timestamp > checked }.forEach { exit ->
      val trace = runCatching { exit.traceInputStream?.use(::readLimited) }.getOrNull().orEmpty()
      record(context, exit.timestamp, "App not responding" + (exit.description?.let { ": $it" } ?: ""), trace)
    }
    exits.maxOfOrNull { it.timestamp }?.takeIf { it > checked }?.let { prefs.edit().putLong(EXITS_CHECKED, it).apply() }
  }

  private fun readLimited(input: InputStream): String {
    val reader = input.bufferedReader()
    val buffer = CharArray(TRACE_LIMIT)
    var length = 0
    while (length < TRACE_LIMIT) {
      val read = reader.read(buffer, length, TRACE_LIMIT - length)
      if (read < 0) break
      length += read
    }
    return String(buffer, 0, length)
  }

  private fun entries(context: Context, strict: Boolean = false): List<File> {
    val directory = File(context.filesDir, DIRECTORY)
    val files = directory.listFiles { file -> file.name.removeSuffix(".txt").toLongOrNull() != null }
    if (strict && files == null && directory.exists()) throw IOException("Cannot list crash reports")
    return files.orEmpty().sortedByDescending(::stamp)
  }

  private fun stamp(file: File) = file.name.removeSuffix(".txt").toLong()

  private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

  private fun time(millis: Long) = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT).format(Date(millis))
}
