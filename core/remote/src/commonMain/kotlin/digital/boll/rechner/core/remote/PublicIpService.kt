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

package digital.boll.rechner.core.remote

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.withTimeout

interface PublicIpService {
  /** @param isIpv6 true asks api64.ipify.org, which answers with IPv4 when there is no IPv6. */
  suspend fun publicIp(isIpv6: Boolean): String
}

class PublicIpServiceImpl : PublicIpService {
  private val client by lazy { HttpClient() }

  override suspend fun publicIp(isIpv6: Boolean): String =
    withTimeout(TIMEOUT_MS) {
      client.get(if (isIpv6) IPV6_URL else IPV4_URL).bodyAsText().trim()
    }

  companion object {
    const val IPV4_HOST = "api.ipify.org"
    const val IPV6_HOST = "api64.ipify.org"
    private const val IPV4_URL = "https://$IPV4_HOST"
    private const val IPV6_URL = "https://$IPV6_HOST"
    private const val TIMEOUT_MS = 8_000L
  }
}
