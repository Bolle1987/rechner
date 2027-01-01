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

import android.content.Context
import androidx.room.Room
import digital.boll.rechner.core.database.DATABASE_NAME
import digital.boll.rechner.core.database.RechnerDatabaseAndroid

fun discardUnreadableDatabase(context: Context) {
  if (!context.getDatabasePath(DATABASE_NAME).exists()) return
  val database = Room.databaseBuilder(context, RechnerDatabaseAndroid::class.java, DATABASE_NAME).build()
  val readable = try {
    database.openHelper.readableDatabase
    true
  } catch (_: IllegalStateException) {
    false
  } finally {
    database.close()
  }
  if (!readable) context.deleteDatabase(DATABASE_NAME)
}
