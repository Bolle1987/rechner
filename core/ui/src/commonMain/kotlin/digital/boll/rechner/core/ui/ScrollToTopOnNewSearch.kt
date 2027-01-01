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

package digital.boll.rechner.core.ui

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

/**
 * [query] is the search text the shown items were found for. The jump is requested in the
 * remeasure that brings the new items; otherwise the list keeps the item that was first on screen.
 */
@Composable
fun LazyListState.ScrollToTopOnNewSearch(query: String) {
  val shownQuery = remember { mutableStateOf(query) }
  SideEffect {
    if (query != shownQuery.value) {
      shownQuery.value = query
      requestScrollToItem(0)
    }
  }
}
