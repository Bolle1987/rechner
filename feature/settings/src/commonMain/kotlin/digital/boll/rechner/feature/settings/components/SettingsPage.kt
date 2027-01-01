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

package digital.boll.rechner.feature.settings.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.designsystem.icons.symbols.ArrowBack
import digital.boll.rechner.core.designsystem.icons.symbols.Close
import digital.boll.rechner.core.designsystem.icons.symbols.Search
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.navigation.KeepSettingsOpen
import digital.boll.rechner.core.ui.BackHandler
import digital.boll.rechner.core.ui.HeaderTitle
import digital.boll.rechner.core.ui.LocalPageTitles
import digital.boll.rechner.core.ui.LabelledIconButton
import digital.boll.rechner.core.ui.excludeSystemGestures
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.common_close
import rechner.core.common.generated.resources.settings_search
import rechner.core.common.generated.resources.settings_search_clear
import rechner.core.common.generated.resources.settings_search_hint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsBar(
  title: String,
  shortTitle: String?,
  navigationIcon: @Composable () -> Unit,
  actions: @Composable RowScope.() -> Unit,
  search: TextFieldState?,
  onCloseSearch: () -> Unit,
) {
  val page = pageColor()
  if (!search?.text.isNullOrEmpty()) KeepSettingsOpen()
  BackHandler(enabled = search != null) { onCloseSearch() }
  TopAppBar(
    modifier = Modifier.excludeSystemGestures(),
    title = {
      if (search == null) {
        HeaderTitle(
          title, Modifier.padding(start = 4.dp), shortTitle,
          if (LocalPageTitles.current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
      } else {
        val focus = remember { FocusRequester() }
        val keyboard = LocalSoftwareKeyboardController.current
        LaunchedEffect(Unit) { focus.requestFocus() }
        TextField(
          state = search,
          placeholder = { Text(stringResource(Res.string.settings_search_hint)) },
          lineLimits = TextFieldLineLimits.SingleLine,
          keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Search),
          onKeyboardAction = { keyboard?.hide() },
          colors =
            TextFieldDefaults.colors(
              focusedContainerColor = Color.Transparent,
              unfocusedContainerColor = Color.Transparent,
              focusedIndicatorColor = Color.Transparent,
              unfocusedIndicatorColor = Color.Transparent,
            ),
          modifier = Modifier.fillMaxWidth().focusRequester(focus),
        )
      }
    },
    navigationIcon = {
      if (search == null) {
        Box(Modifier.padding(start = 4.dp)) { navigationIcon() }
      } else {
        val close = stringResource(Res.string.common_close)
        LabelledIconButton(close, { onCloseSearch() }) { Icon(Symbols.ArrowBack, close) }
      }
    },
    actions = {
      if (search == null) {
        actions()
      } else if (search.text.isNotEmpty()) {
        val clear = stringResource(Res.string.settings_search_clear)
        LabelledIconButton(clear, { search.clearText() }) { Icon(Symbols.Close, clear) }
      }
    },
    colors = TopAppBarDefaults.topAppBarColors(containerColor = page, scrolledContainerColor = page),
  )
}

@Composable
fun SearchButton(onClick: () -> Unit) {
  val search = stringResource(Res.string.settings_search)
  LabelledIconButton(search, onClick) { Icon(Symbols.Search, search) }
}

@Composable
private fun PageFrame(searchPage: SearchPage?, content: @Composable () -> Unit) {
  val flash = rememberFlash(searchPage)
  Box {
    CompositionLocalProvider(LocalFlash provides flash) { content() }
    Spotlight(flash)
  }
}

@Composable
fun SettingsPage(
  title: String,
  navigationIcon: @Composable () -> Unit,
  shortTitle: String? = null,
  style: RowStyle = LocalRowStyle.current,
  searchPage: SearchPage? = null,
  search: TextFieldState? = null,
  onCloseSearch: () -> Unit = {},
  scrollState: ScrollState = rememberScrollState(),
  actions: @Composable RowScope.() -> Unit = {},
  content: @Composable ColumnScope.() -> Unit,
) {
  CompositionLocalProvider(LocalRowStyle provides style) {
    PageFrame(searchPage) {
      Scaffold(
        contentColor = MaterialTheme.colorScheme.onSurface,
        containerColor = pageColor(),
        topBar = { SettingsBar(title, shortTitle, navigationIcon, actions, search, onCloseSearch) },
      ) { padding ->
        Column(
          Modifier.fillMaxSize().verticalScroll(scrollState).padding(padding).padding(SettingsPagePadding),
          content = content,
        )
      }
    }
  }
}

/** Drawn over the row instead of as its own item, so it moves along with the row. */
@Composable
fun Modifier.cardLine(show: Boolean): Modifier {
  if (!show || !LocalRowStyle.current.cards) return this
  val line = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
  return drawWithContent {
    drawContent()
    drawLine(line, Offset(16.dp.toPx(), 0f), Offset(size.width - 16.dp.toPx(), 0f), 1.dp.toPx())
  }
}
