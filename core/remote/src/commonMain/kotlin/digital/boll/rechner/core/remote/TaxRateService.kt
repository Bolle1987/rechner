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
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.withTimeout

interface TaxRateService {
  /**
   * @param countries codes as TEDB names them: Greece is EL
   * @param date yyyy-MM-dd
   * @return standard rate in percent by country code
   */
  suspend fun standardRates(countries: List<String>, date: String): Map<String, String>
}

class TaxRateServiceImpl : TaxRateService {
  private val client by lazy { HttpClient() }

  override suspend fun standardRates(countries: List<String>, date: String): Map<String, String> =
    withTimeout(TIMEOUT_MS) {
      val response =
        client.post(URL) {
          contentType(ContentType.Text.Xml)
          header("SOAPAction", "\"$ACTION\"")
          setBody(request(countries, date))
        }
      val body = response.bodyAsText()
      check(response.status.isSuccess()) { "TEDB: ${response.status.value}" }
      parseStandardRates(body)
    }

  companion object {
    const val HOST = "ec.europa.eu"
    private const val URL = "https://$HOST/taxation_customs/tedb/ws/"
    private const val ACTION =
      "urn:ec.europa.eu:taxud:tedb:services:v1:VatRetrievalService/RetrieveVatRates"
    private const val TIMEOUT_MS = 20_000L
  }
}

/**
 * Without a filter TEDB answers with every reduced rate and its goods codes, about 1.5 MB. A
 * category keeps it at a few KB; the standard rates come along with any category.
 */
private const val SMALL_CATEGORY = "FUNERAL"

internal fun request(countries: List<String>, date: String): String = buildString {
  append(
    "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" " +
      "xmlns:m=\"urn:ec.europa.eu:taxud:tedb:services:v1:IVatRetrievalService\" " +
      "xmlns:t=\"urn:ec.europa.eu:taxud:tedb:services:v1:IVatRetrievalService:types\">" +
      "<soapenv:Header/><soapenv:Body><m:retrieveVatRatesReqMsg><t:memberStates>"
  )
  countries.forEach { append("<t:isoCode>").append(it).append("</t:isoCode>") }
  append("</t:memberStates><t:situationOn>").append(date).append("</t:situationOn>")
  append("<t:categories><t:identifier>").append(SMALL_CATEGORY)
  append("</t:identifier></t:categories>")
  append("</m:retrieveVatRatesReqMsg></soapenv:Body></soapenv:Envelope>")
}

private val resultPattern =
  Regex("<(?:\\w+:)?vatRateResults>(.*?)</(?:\\w+:)?vatRateResults>", RegexOption.DOT_MATCHES_ALL)
private val memberStatePattern = Regex("<(?:\\w+:)?memberState>(\\w+)<")
private val typePattern = Regex("<(?:\\w+:)?type>(\\w+)<")
private val valuePattern = Regex("<(?:\\w+:)?value>([0-9.]+)<")

/**
 * Some states report a second standard rate for a region (Spain: 7 % for the Canary Islands),
 * so the highest one is the main rate.
 */
internal fun parseStandardRates(xml: String): Map<String, String> {
  val rates = mutableMapOf<String, Double>()
  resultPattern.findAll(xml).forEach { match ->
    val block = match.groupValues[1]
    if (typePattern.find(block)?.groupValues?.get(1) != "STANDARD") return@forEach
    val country = memberStatePattern.find(block)?.groupValues?.get(1) ?: return@forEach
    val value = valuePattern.find(block)?.groupValues?.get(1)?.toDoubleOrNull() ?: return@forEach
    if (value > (rates[country] ?: -1.0)) rates[country] = value
  }
  check(rates.isNotEmpty()) { "TEDB: no standard rates in the answer" }
  return rates.mapValues { (_, value) -> value.toString() }
}
