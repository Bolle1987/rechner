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

package digital.boll.rechner.core.data.region

import digital.boll.rechner.core.database.TaxRatesDao
import digital.boll.rechner.core.database.TaxRatesEntity
import digital.boll.rechner.core.remote.TaxRateService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RegionRepository(
  private val taxRatesDao: TaxRatesDao,
  private val taxRateService: TaxRateService,
) {
  /** Country to rate and fetch time. */
  val fetchedRates: Flow<Map<String, Pair<String, Long>>> =
    taxRatesDao.getAll().map { rates -> rates.associate { it.country to (it.rate to it.fetchedAtMs) } }

  /** @return how many countries came back */
  suspend fun updateTaxRates(): Int {
    val fetchedAtMs = nowMs()
    val answer = taxRateService.standardRates(TaxRates.euStandardRates.keys.map(TaxRates::tedbCode), today())
    val rates =
      answer.mapNotNull { (code, rate) ->
        val country = TaxRates.fromTedbCode(code)
        if (country in TaxRates.euStandardRates) TaxRatesEntity(country, plainRate(rate), fetchedAtMs) else null
      }
    check(rates.isNotEmpty()) { "TEDB: no rate for an EU member state" }
    taxRatesDao.insert(rates)
    return rates.size
  }
}
