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

package digital.boll.rechner.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

const val CALCULATOR_HISTORY_LIMIT = 10_000
const val TRIM_CALCULATOR_HISTORY =
  "DELETE FROM calculator_history WHERE entityId IN " +
    "(SELECT entityId FROM calculator_history ORDER BY timestampMs DESC, entityId DESC LIMIT -1 OFFSET $CALCULATOR_HISTORY_LIMIT)"

@Dao
interface CalculatorHistoryDao {
  @Query("SELECT EXISTS(SELECT 1 FROM calculator_history)")
  fun observeChanges(): Flow<Boolean>

  @Query("SELECT * FROM calculator_history ORDER BY timestampMs DESC, entityId DESC LIMIT :limit")
  suspend fun readNewest(limit: Int): List<CalculatorHistoryEntity>

  @Query(
    "SELECT * FROM calculator_history WHERE (timestampMs, entityId) < (:timestampMs, :entityId) " +
      "ORDER BY timestampMs DESC, entityId DESC LIMIT :limit"
  )
  suspend fun readOlder(timestampMs: Long, entityId: Int, limit: Int): List<CalculatorHistoryEntity>

  @Transaction
  suspend fun insert(vararg historyEntity: CalculatorHistoryEntity) {
    insertRows(*historyEntity)
    trim()
  }

  @Query(TRIM_CALCULATOR_HISTORY)
  suspend fun trim()

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertRows(vararg historyEntity: CalculatorHistoryEntity)

  @Query("DELETE FROM calculator_history WHERE entityId = :entityId")
  suspend fun delete(entityId: Int)

  @Query("DELETE FROM calculator_history") suspend fun clear()
}
