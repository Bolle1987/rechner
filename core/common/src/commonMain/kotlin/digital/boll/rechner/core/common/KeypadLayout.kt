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

/** [id] is stored in the settings. */
enum class KeypadKey(val id: String) {
  CLEAR("clear"),
  BRACKETS("brackets"),
  BACKSPACE("backspace"),
  FRACTIONAL("fractional"),
  ZERO("zero"),
}

/** AC and C clear the same way; only the label differs. */
enum class ClearKeyLabel(val code: String) {
  AC("AC"),
  C("C");

  companion object {
    val Default = C

    fun parse(value: String?): ClearKeyLabel = entries.firstOrNull { it.code == value } ?: Default
  }
}

/**
 * Slots 0 and 1 are at the left of the top row, slots 2 to 4 at the left of the bottom row.
 */
class KeypadLayout private constructor(val keys: List<KeypadKey>) {

  operator fun get(slot: Int): KeypadKey = keys[slot]

  fun swap(first: Int, second: Int): KeypadLayout {
    if (first == second || first !in SLOTS || second !in SLOTS) return this
    val swapped = keys.toMutableList()
    swapped[first] = keys[second]
    swapped[second] = keys[first]
    return KeypadLayout(swapped)
  }

  fun pack(): String = keys.joinToString(SEPARATOR) { it.id }

  override fun equals(other: Any?): Boolean = other is KeypadLayout && other.keys == keys

  override fun hashCode(): Int = keys.hashCode()

  override fun toString(): String = "KeypadLayout(${pack()})"

  companion object {
    const val SLOT_COUNT = 5
    val SLOTS = 0 until SLOT_COUNT
    val TOP_SLOTS = 0..1
    val BOTTOM_SLOTS = 2..4
    private const val SEPARATOR = ","

    fun isTopSlot(slot: Int): Boolean = slot in TOP_SLOTS

    val DeleteTop =
      KeypadLayout(
        listOf(
          KeypadKey.CLEAR,
          KeypadKey.BACKSPACE,
          KeypadKey.BRACKETS,
          KeypadKey.ZERO,
          KeypadKey.FRACTIONAL,
        )
      )

    val DeleteBottom =
      KeypadLayout(
        listOf(
          KeypadKey.CLEAR,
          KeypadKey.BRACKETS,
          KeypadKey.FRACTIONAL,
          KeypadKey.ZERO,
          KeypadKey.BACKSPACE,
        )
      )

    val Default = DeleteTop

    val presets = listOf(DeleteTop, DeleteBottom)

    fun parse(value: String?): KeypadLayout {
      val ids = value?.split(SEPARATOR) ?: return Default
      val keys = ids.map { id -> KeypadKey.entries.firstOrNull { it.id == id } ?: return Default }
      if (keys.size != SLOT_COUNT || keys.toSet().size != SLOT_COUNT) return Default
      return KeypadLayout(keys)
    }
  }
}
