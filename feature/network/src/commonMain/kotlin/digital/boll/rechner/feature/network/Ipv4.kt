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

// IPv4 addresses are kept in a Long between 0 and 2^32 - 1, so no value turns negative.

internal const val IPV4_BITS = 32
private const val IPV4_MAX = 0xFFFFFFFFL

/** Matched in declaration order. */
internal enum class Ipv4Type(val range: String?) {
  CURRENT_NETWORK("0.0.0.0/8"),
  PRIVATE_10("10.0.0.0/8"),
  CGN("100.64.0.0/10"),
  LOOPBACK("127.0.0.0/8"),
  LINK_LOCAL("169.254.0.0/16"),
  PRIVATE_172("172.16.0.0/12"),
  IETF_PROTOCOL("192.0.0.0/24"),
  DOCUMENTATION_192("192.0.2.0/24"),
  RELAY_6TO4("192.88.99.0/24"),
  PRIVATE_192("192.168.0.0/16"),
  BENCHMARK("198.18.0.0/15"),
  DOCUMENTATION_198("198.51.100.0/24"),
  DOCUMENTATION_203("203.0.113.0/24"),
  MULTICAST("224.0.0.0/4"),
  BROADCAST("255.255.255.255"),
  RESERVED("240.0.0.0/4"),
  PUBLIC(null),
}

internal data class Ipv4Info(
  val address: Long,
  val prefix: Int,
  val network: Long,
  val broadcast: Long,
  val mask: Long,
  val wildcard: Long,
  /** Null for /32, the network itself for /31 (point-to-point, RFC 3021). */
  val firstHost: Long?,
  val lastHost: Long?,
  val totalAddresses: Long,
  val usableHosts: Long,
  val netClass: Char,
  val type: Ipv4Type,
)

internal data class Subnet(val index: Long, val network: Long, val firstHost: Long, val lastHost: Long, val broadcast: Long)

internal fun parseIpv4(text: String): Long? {
  val parts = text.trim().split('.')
  if (parts.size != 4) return null
  var value = 0L
  for (part in parts) {
    if (part.isEmpty() || part.length > 3 || !part.all { it.isDigit() }) return null
    val octet = part.toInt()
    if (octet > 255) return null
    value = value * 256 + octet
  }
  return value
}

internal fun parseIpv4WithPrefix(text: String): Pair<Long, Int?>? {
  val trimmed = text.trim()
  val slash = trimmed.indexOf('/')
  if (slash < 0) return parseIpv4(trimmed)?.let { it to null }
  val address = parseIpv4(trimmed.substring(0, slash)) ?: return null
  val prefix = trimmed.substring(slash + 1).toIntOrNull() ?: return null
  if (prefix !in 0..IPV4_BITS) return null
  return address to prefix
}

internal fun Long.toIpv4(): String =
  listOf(24, 16, 8, 0).joinToString(".") { shift -> ((this shr shift) and 0xFF).toString() }

internal fun ipv4Mask(prefix: Int): Long =
  if (prefix == 0) 0L else (IPV4_MAX shl (IPV4_BITS - prefix)) and IPV4_MAX

internal fun Long.toBinary32(): String = toString(2).padStart(IPV4_BITS, '0')

internal fun ipv4Class(firstOctet: Int): Char =
  when {
    firstOctet < 128 -> 'A'
    firstOctet < 192 -> 'B'
    firstOctet < 224 -> 'C'
    firstOctet < 240 -> 'D'
    else -> 'E'
  }

@Suppress("CyclomaticComplexMethod")
internal fun ipv4Type(address: Long): Ipv4Type {
  val a = ((address shr 24) and 0xFF).toInt()
  val b = ((address shr 16) and 0xFF).toInt()
  val c = ((address shr 8) and 0xFF).toInt()
  return when {
    a == 0 -> Ipv4Type.CURRENT_NETWORK
    a == 10 -> Ipv4Type.PRIVATE_10
    a == 100 && b in 64..127 -> Ipv4Type.CGN
    a == 127 -> Ipv4Type.LOOPBACK
    a == 169 && b == 254 -> Ipv4Type.LINK_LOCAL
    a == 172 && b in 16..31 -> Ipv4Type.PRIVATE_172
    a == 192 && b == 0 && c == 0 -> Ipv4Type.IETF_PROTOCOL
    a == 192 && b == 0 && c == 2 -> Ipv4Type.DOCUMENTATION_192
    a == 192 && b == 88 && c == 99 -> Ipv4Type.RELAY_6TO4
    a == 192 && b == 168 -> Ipv4Type.PRIVATE_192
    a == 198 && b in 18..19 -> Ipv4Type.BENCHMARK
    a == 198 && b == 51 && c == 100 -> Ipv4Type.DOCUMENTATION_198
    a == 203 && b == 0 && c == 113 -> Ipv4Type.DOCUMENTATION_203
    a in 224..239 -> Ipv4Type.MULTICAST
    address == IPV4_MAX -> Ipv4Type.BROADCAST
    a >= 240 -> Ipv4Type.RESERVED
    else -> Ipv4Type.PUBLIC
  }
}

internal fun usableHosts(prefix: Int): Long =
  when (prefix) {
    32 -> 1
    31 -> 2
    else -> (1L shl (IPV4_BITS - prefix)) - 2
  }

internal fun ipv4Info(address: Long, prefix: Int): Ipv4Info {
  val mask = ipv4Mask(prefix)
  val wildcard = mask.inv() and IPV4_MAX
  val network = address and mask
  val broadcast = network or wildcard
  return Ipv4Info(
    address = address,
    prefix = prefix,
    network = network,
    broadcast = broadcast,
    mask = mask,
    wildcard = wildcard,
    firstHost =
      when {
        prefix < 31 -> network + 1
        prefix == 31 -> network
        else -> null
      },
    lastHost =
      when {
        prefix < 31 -> broadcast - 1
        prefix == 31 -> broadcast
        else -> null
      },
    totalAddresses = 1L shl (IPV4_BITS - prefix),
    usableHosts = usableHosts(prefix),
    netClass = ipv4Class(((address shr 24) and 0xFF).toInt()),
    type = ipv4Type(address),
  )
}

internal fun splitByCount(prefix: Int, count: Long): Int? {
  if (count < 1) return null
  var bits = 0
  while ((1L shl bits) < count) bits++
  return (prefix + bits).takeIf { it <= IPV4_BITS }
}

internal fun splitByHosts(prefix: Int, hosts: Long): Int? {
  if (hosts < 1) return null
  return (IPV4_BITS downTo prefix).firstOrNull { usableHosts(it) >= hosts }
}

internal fun subnet(info: Ipv4Info, subnetPrefix: Int, index: Long): Subnet {
  val size = 1L shl (IPV4_BITS - subnetPrefix)
  val network = info.network + index * size
  val broadcast = network + size - 1
  val p2p = subnetPrefix >= 31
  return Subnet(
    index = index,
    network = network,
    firstHost = if (p2p) network else network + 1,
    lastHost = if (p2p) broadcast else broadcast - 1,
    broadcast = broadcast,
  )
}

internal fun subnetCount(info: Ipv4Info, subnetPrefix: Int): Long = 1L shl (subnetPrefix - info.prefix)

internal fun currentSubnetIndex(info: Ipv4Info, subnetPrefix: Int): Long =
  (info.address - info.network) shr (IPV4_BITS - subnetPrefix)
