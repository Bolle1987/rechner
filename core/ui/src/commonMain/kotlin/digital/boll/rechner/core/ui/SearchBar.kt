/*
 * Unitto is a calculator for Android
 * Copyright (c) 2023-2025 Elshan Agaev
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

package digital.boll.rechner.core.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import digital.boll.rechner.core.designsystem.icons.symbols.ArrowBack
import digital.boll.rechner.core.designsystem.icons.symbols.Close
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.common_back
import rechner.core.common.generated.resources.common_clear_input_description
import rechner.core.common.generated.resources.common_search_text_field_placeholder

@Composable
fun SearchBar(
  modifier: Modifier = Modifier,
  state: TextFieldState,
  navigateUp: () -> Unit,
  focusManager: FocusManager = LocalFocusManager.current,
  onSearch: () -> Unit = { focusManager.clearFocus() },
  focusRequester: FocusRequester = remember { FocusRequester() },
  containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
  trailingIcon: @Composable () -> Unit = {},
  scrollBehavior: TopAppBarScrollBehavior,
  clearFocusOnCollapse: Boolean = true,
  placeholder: String = stringResource(Res.string.common_search_text_field_placeholder),
) {
  LaunchedEffect(Unit) { focusRequester.requestFocus() }
  val collapsed = scrollBehavior.state.collapsedFraction > COLLAPSED_TOP_BAR_THRESHOLD
  LaunchedEffect(clearFocusOnCollapse, collapsed) {
    if (clearFocusOnCollapse && collapsed) focusManager.clearFocus()
  }

  TopAppBar(
    modifier = modifier.excludeSystemGestures().titleDivider(),
    title = {
      TextField(
        state = state,
        modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
        placeholder = { Text(placeholder) },
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        onKeyboardAction = { onSearch() },
        colors =
          TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
          ),
      )
    },
    navigationIcon = {
      val back = stringResource(Res.string.common_back)
      LabelledIconButton(back, navigateUp) { Icon(Symbols.ArrowBack, back) }
    },
    actions = {
      if (state.text.isNotEmpty()) {
        val clear = stringResource(Res.string.common_clear_input_description)
        LabelledIconButton(clear, state::clearText) { Icon(Symbols.Close, clear) }
      }
      trailingIcon()
    },
    colors =
      TopAppBarDefaults.topAppBarColors(
        containerColor = containerColor,
        scrolledContainerColor = containerColor,
      ),
    scrollBehavior = scrollBehavior,
  )
}

private const val COLLAPSED_TOP_BAR_THRESHOLD = 0.5f

@Preview
@Composable
private fun PreviewSearchBar() {
  SearchBar(
    state = TextFieldState("test"),
    navigateUp = {},
    scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
  )
}

@Preview
@Composable
private fun PreviewSearchBarEmpty() {
  SearchBar(
    state = TextFieldState(),
    navigateUp = {},
    scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
  )
}
