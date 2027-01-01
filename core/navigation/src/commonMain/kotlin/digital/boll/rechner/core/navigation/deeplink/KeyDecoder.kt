/*
 * Rechner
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

package digital.boll.rechner.core.navigation.deeplink

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.AbstractDecoder
import kotlinx.serialization.encoding.CompositeDecoder
import kotlinx.serialization.modules.EmptySerializersModule
import kotlinx.serialization.modules.SerializersModule

/**
 * Decodes a map of arguments into a back stack key.
 *
 * **IMPORTANT** This decoder assumes that all argument types are Primitives.
 */
@OptIn(ExperimentalSerializationApi::class)
internal class KeyDecoder(private val arguments: Map<String, Any>) : AbstractDecoder() {

  override val serializersModule: SerializersModule = EmptySerializersModule()
  private var elementIndex: Int = -1
  private var elementName: String = ""

  /**
   * Decodes the index of the next element to be decoded. Index represents a position of the current
   * element in the [descriptor] that can be found with [descriptor].getElementIndex.
   *
   * The returned index will trigger deserializer to call [decodeValue] on the argument at that
   * index.
   *
   * The decoder continually calls this method to process the next available argument until this
   * method returns [Companion.DECODE_DONE], which indicates that there are no more arguments to
   * decode.
   *
   * This method should sequentially return the element index for every element that has its value
   * available within [arguments].
   */
  override fun decodeElementIndex(descriptor: SerialDescriptor): Int {
    var currentIndex = elementIndex
    while (true) {
      // proceed to next element
      currentIndex++
      // if we have reached the end, let decoder know there are not more arguments to decode
      if (currentIndex >= descriptor.elementsCount) return CompositeDecoder.DECODE_DONE
      val currentName = descriptor.getElementName(currentIndex)
      if (arguments.contains(currentName)) {
        elementIndex = currentIndex
        elementName = currentName
        return elementIndex
      }
    }
  }

  /**
   * Returns argument value from the [arguments] for the argument at the index returned by
   * [decodeElementIndex]
   */
  override fun decodeValue(): Any {
    val arg = arguments[elementName]
    checkNotNull(arg) { "Unexpected null value for non-nullable argument $elementName" }
    return arg
  }

  override fun decodeNull(): Nothing? = null

  // we want to know if it is not null, so its !isNull
  override fun decodeNotNullMark(): Boolean = arguments[elementName] != null
}
