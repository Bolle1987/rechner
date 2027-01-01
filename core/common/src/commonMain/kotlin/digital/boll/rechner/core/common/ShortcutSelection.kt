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

data class ShortcutSelection(val order: List<String>, val enabled: Set<String>) {
  fun normalized(available: List<String>, maximum: Int): ShortcutSelection {
    val known = available.toSet()
    val completeOrder = (order.filter { it in known } + available).distinct()
    return ShortcutSelection(completeOrder, completeOrder.filter { it in enabled }.take(maximum.coerceAtLeast(0)).toSet())
  }

  fun toggle(id: String, checked: Boolean, maximum: Int): ShortcutSelection = when {
    id !in order -> this
    !checked -> copy(enabled = enabled - id)
    id in enabled || enabled.size >= maximum -> this
    else -> copy(enabled = enabled + id)
  }

  fun move(id: String, targetIndex: Int): ShortcutSelection {
    if (id !in order || targetIndex !in order.indices) return this
    val moved = order.toMutableList().apply { remove(id); add(targetIndex, id) }
    return copy(order = moved)
  }

  fun activeIds(maximum: Int): List<String> = order.filter { it in enabled }.take(maximum.coerceAtLeast(0))
}
