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

package digital.boll.rechner.feature.network

import digital.boll.rechner.core.common.KBigInteger

// An IPv6 address is a list of eight 16-bit groups.

internal const val IPV6_BITS = 128
private const val GROUPS = 8
private val hexGroup = Regex("[0-9a-fA-F]{1,4}")

internal enum class Ipv6Scope {
  HOST,
  SYSTEM_INTERNAL,
  PROVIDER,
  DOCUMENTATION,
  INTERNET,
  ORGANIZATION,
  LINK,
  LOCAL_TO_GLOBAL,
  UNASSIGNED,
}

internal enum class Ipv6Type(val scope: Ipv6Scope) {
  UNSPECIFIED(Ipv6Scope.HOST),
  LOOPBACK(Ipv6Scope.HOST),
  IPV4_MAPPED(Ipv6Scope.SYSTEM_INTERNAL),
  NAT64(Ipv6Scope.PROVIDER),
  DOCUMENTATION(Ipv6Scope.DOCUMENTATION),
  TEREDO(Ipv6Scope.INTERNET),
  SIX_TO_FOUR(Ipv6Scope.INTERNET),
  ULA_LOCAL(Ipv6Scope.ORGANIZATION),
  ULA(Ipv6Scope.ORGANIZATION),
  LINK_LOCAL(Ipv6Scope.LINK),
  MULTICAST(Ipv6Scope.LOCAL_TO_GLOBAL),
  GLOBAL_UNICAST(Ipv6Scope.INTERNET),
  RESERVED(Ipv6Scope.UNASSIGNED),
}

private fun expandIpv4Tail(address: String): String? {
  val tail = address.substringAfterLast(':')
  if ('.' !in tail) return address
  val ipv4 = parseIpv4(tail) ?: return null
  if (ipv4.toIpv4() != tail) return null
  val high = (ipv4 shr 16).toString(16)
  val low = (ipv4 and 0xffffL).toString(16)
  return address.replaceAfterLast(':', "$high:$low")
}

internal fun parseIpv6(text: String): List<Int>? {
  val address = expandIpv4Tail(text.trim()) ?: return null
  if (address.isEmpty()) return null
  val groups =
    if ("::" in address) {
      if (address.indexOf("::") != address.lastIndexOf("::")) return null
      val left = address.substringBefore("::").let { if (it.isEmpty()) emptyList() else it.split(':') }
      val right = address.substringAfter("::").let { if (it.isEmpty()) emptyList() else it.split(':') }
      val fill = GROUPS - left.size - right.size
      if (fill < 1) return null
      left + List(fill) { "0" } + right
    } else {
      address.split(':')
    }
  if (groups.size != GROUPS || groups.any { !hexGroup.matches(it) }) return null
  return groups.map { it.toInt(16) }
}

internal fun parseIpv6WithPrefix(text: String): Pair<List<Int>, Int?>? {
  val trimmed = text.trim()
  val slash = trimmed.indexOf('/')
  if (slash < 0) return parseIpv6(trimmed)?.let { it to null }
  val groups = parseIpv6(trimmed.substring(0, slash)) ?: return null
  val prefix = trimmed.substring(slash + 1).toIntOrNull() ?: return null
  if (prefix !in 0..IPV6_BITS) return null
  return groups to prefix
}

internal fun List<Int>.toIpv6Long(): String =
  joinToString(":") { it.toString(16).padStart(4, '0') }

/** RFC 5952 short form. */
internal fun List<Int>.toIpv6Short(): String {
  var bestStart = -1
  var bestLength = 0
  var start = -1
  for (i in indices) {
    if (this[i] == 0) {
      if (start < 0) start = i
      if (i - start + 1 > bestLength) {
        bestStart = start
        bestLength = i - start + 1
      }
    } else {
      start = -1
    }
  }
  val hex = map { it.toString(16) }
  if (bestLength < 2) return hex.joinToString(":")
  val before = hex.subList(0, bestStart).joinToString(":")
  val after = hex.subList(bestStart + bestLength, size).joinToString(":")
  return "$before::$after"
}

/** [fill] false gives the network address, true the last address. */
internal fun List<Int>.withHostBits(prefix: Int, fill: Boolean): List<Int> =
  mapIndexed { index, group ->
    val networkBits = (prefix - index * 16).coerceIn(0, 16)
    val hostMask = if (networkBits == 16) 0 else (0xFFFF shr networkBits)
    if (fill) group or hostMask else group and hostMask.inv() and 0xFFFF
  }

internal fun ipv6TotalAddresses(prefix: Int): String =
  KBigInteger("2").pow(IPV6_BITS - prefix).toString()

@Suppress("CyclomaticComplexMethod")
internal fun ipv6Type(groups: List<Int>): Ipv6Type {
  val first = groups[0]
  return when {
    groups.all { it == 0 } -> Ipv6Type.UNSPECIFIED
    groups.take(7).all { it == 0 } && groups[7] == 1 -> Ipv6Type.LOOPBACK
    groups.take(5).all { it == 0 } && groups[5] == 0xFFFF -> Ipv6Type.IPV4_MAPPED
    first == 0x64 && groups[1] == 0xFF9B && groups.subList(2, 6).all { it == 0 } -> Ipv6Type.NAT64
    first == 0x2001 && groups[1] == 0x0DB8 -> Ipv6Type.DOCUMENTATION
    first == 0x2001 && groups[1] == 0 -> Ipv6Type.TEREDO
    first == 0x2002 -> Ipv6Type.SIX_TO_FOUR
    first in 0xFD00..0xFDFF -> Ipv6Type.ULA_LOCAL
    first in 0xFC00..0xFCFF -> Ipv6Type.ULA
    first in 0xFE80..0xFEBF -> Ipv6Type.LINK_LOCAL
    first >= 0xFF00 -> Ipv6Type.MULTICAST
    first in 0x2000..0x3FFF -> Ipv6Type.GLOBAL_UNICAST
    else -> Ipv6Type.RESERVED
  }
}

/** Modified EUI-64 interface ID, as four groups. */
internal fun eui64(mac: String): List<Int>? {
  val digits = mac.filter { it !in ":-. " }
  if (digits.length != 12 || digits.any { it.digitToIntOrNull(16) == null }) return null
  val bytes = digits.chunked(2).map { it.toInt(16) }.toMutableList()
  bytes[0] = bytes[0] xor 0x02
  val eui = listOf(bytes[0], bytes[1], bytes[2], 0xFF, 0xFE, bytes[3], bytes[4], bytes[5])
  return eui.chunked(2).map { (high, low) -> high shl 8 or low }
}

internal fun eui64Address(prefix: String, interfaceId: List<Int>): String? {
  val clean = prefix.trim().trimEnd(':')
  if (clean.isEmpty()) return null
  val groups = parseIpv6(prefix) ?: parseIpv6("$clean::") ?: return null
  return (groups.take(4) + interfaceId).toIpv6Short()
}

internal data class Ipv4InIpv6(val mapped: String, val compatible: String, val sixToFour: String)

internal fun ipv4InIpv6(address: Long): Ipv4InIpv6 {
  val high = ((address shr 16) and 0xFFFF).toString(16).padStart(4, '0')
  val low = (address and 0xFFFF).toString(16).padStart(4, '0')
  return Ipv4InIpv6(mapped = "::ffff:$high:$low", compatible = "::$high:$low", sixToFour = "2002:$high:$low::")
}
