/*
 * Unitto is a calculator for Android
 * Copyright (c) 2022-2026 Elshan Agaev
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

package digital.boll.rechner.core.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.expectSuccess
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.json.JsonElement

interface CurrencyApiService {
  suspend fun getCurrencyPairs(baseCurrency: String): CurrencyApiResponse
}

class CurrencyApiServiceImpl : CurrencyApiService {
  private val client by lazy {
    HttpClient {
      install(ContentNegotiation) { json() }
      install(HttpTimeout) { requestTimeoutMillis = 15_000L }
    }
  }

  override suspend fun getCurrencyPairs(baseCurrency: String): CurrencyApiResponse {
    val response =
      try {
        fetch(BASE_URL, baseCurrency)
      } catch (e: CancellationException) {
        throw e
      } catch (ignored: Exception) {
        fetch(FALLBACK_URL, baseCurrency)
      }
    return CurrencyApiResponse.fromJsonElement(response, baseCurrency)
  }

  private suspend fun fetch(baseUrl: String, baseCurrency: String): JsonElement =
    client.get("$baseUrl/${baseCurrency}.json") { expectSuccess = true }.body()
}

private const val BASE_URL =
  "https://cdn.jsdelivr.net/npm/@fawazahmed0/currency-api@latest/v1/currencies"

private const val FALLBACK_URL = "https://latest.currency-api.pages.dev/v1/currencies"
