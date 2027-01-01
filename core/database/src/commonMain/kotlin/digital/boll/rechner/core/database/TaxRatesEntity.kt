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

package digital.boll.rechner.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tax_rates")
data class TaxRatesEntity(
  /** Greece as GR, not as TEDB's EL. */
  @PrimaryKey val country: String,
  /** Percent with a period as decimal separator. */
  val rate: String,
  val fetchedAtMs: Long,
)
