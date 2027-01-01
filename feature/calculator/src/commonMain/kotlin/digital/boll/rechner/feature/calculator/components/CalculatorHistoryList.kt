/*
 * Unitto is a calculator for Android
 * Copyright (c) 2023-2026 Elshan Agaev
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

package digital.boll.rechner.feature.calculator.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.designsystem.icons.symbols.Close
import digital.boll.rechner.core.designsystem.icons.symbols.History
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.model.calculator.CalculatorHistoryItem
import digital.boll.rechner.core.ui.Labelled
import digital.boll.rechner.core.ui.ProvideColor
import digital.boll.rechner.core.ui.textfield.FixedExpressionInputTextField
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.calculator_no_history
import rechner.core.common.generated.resources.common_delete

@Composable
internal fun CalculatorHistoryList(
  modifier: Modifier,
  calculatorHistoryItems: List<CalculatorHistoryItem>,
  formatterSymbols: FormatterSymbols,
  addTokens: (String) -> Unit,
  onDelete: (CalculatorHistoryItem) -> Unit,
  showDeleteButtons: Boolean,
  hasOlderHistory: Boolean = false,
  loadOlderHistory: (Int) -> Unit = {},
  historyAtTop: () -> Unit = {},
  loaded: Boolean = true,
) {
  if (!loaded) {
    Column(modifier) {}
    return
  }
  Crossfade(
    targetState = calculatorHistoryItems.isEmpty(),
    label = "History list",
    modifier = modifier,
  ) { emptyList ->
    if (emptyList) {
      HistoryListPlaceholder(modifier = Modifier.fillMaxSize())
    } else {
      HistoryListContent(
        modifier = Modifier.fillMaxSize(),
        calculatorHistoryItems = calculatorHistoryItems,
        formatterSymbols = formatterSymbols,
        addTokens = addTokens,
        onDelete = onDelete,
        showDeleteButtons = showDeleteButtons,
        hasOlderHistory = hasOlderHistory,
        loadOlderHistory = loadOlderHistory,
        historyAtTop = historyAtTop,
      )
    }
  }
}

@Composable
private fun HistoryListPlaceholder(modifier: Modifier) {
  Column(
    modifier = modifier.wrapContentHeight(unbounded = true),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.height(HistoryItemHeight),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      ProvideColor(MaterialTheme.colorScheme.onSurfaceVariant) {
        Icon(
          imageVector = Symbols.History,
          contentDescription = stringResource(Res.string.calculator_no_history),
        )
        Text(stringResource(Res.string.calculator_no_history))
      }
    }
  }
}

@Composable
private fun HistoryListContent(
  modifier: Modifier,
  calculatorHistoryItems: List<CalculatorHistoryItem>,
  formatterSymbols: FormatterSymbols,
  addTokens: (String) -> Unit,
  onDelete: (CalculatorHistoryItem) -> Unit,
  showDeleteButtons: Boolean,
  hasOlderHistory: Boolean,
  loadOlderHistory: (Int) -> Unit,
  historyAtTop: () -> Unit,
) {
  val state = rememberLazyListState()
  val focusManager = LocalFocusManager.current

  // Selection handles cause lag
  LaunchedEffect(state.isScrollInProgress) {
    if (state.isScrollInProgress) focusManager.clearFocus(true)
  }

  val firstId = calculatorHistoryItems.firstOrNull()?.id
  var newestId by rememberSaveable { mutableStateOf(firstId) }
  LaunchedEffect(firstId) {
    if (newestId != firstId) {
      newestId = firstId
      if (!showDeleteButtons) state.scrollToItem(0)
    }
  }

  val lastId = calculatorHistoryItems.lastOrNull()?.id
  LaunchedEffect(state, lastId) {
    snapshotFlow {
      !state.isScrollInProgress && state.firstVisibleItemIndex == 0 &&
        state.firstVisibleItemScrollOffset == 0 && state.layoutInfo.visibleItemsInfo.isNotEmpty()
    }.collect { atTop -> if (atTop) historyAtTop() }
  }
  LaunchedEffect(lastId, hasOlderHistory) {
    if (!hasOlderHistory || lastId == null) return@LaunchedEffect
    val prefetchIndex = (calculatorHistoryItems.lastIndex - 10).coerceAtLeast(0)
    snapshotFlow { state.layoutInfo.visibleItemsInfo.any { it.index >= prefetchIndex } }
      .collect { nearEnd -> if (nearEnd) loadOlderHistory(lastId) }
  }

  LazyColumn(modifier = modifier, state = state, reverseLayout = true) {
    items(calculatorHistoryItems, { it.id }) { historyItem ->
      HistoryListItem(
        modifier = Modifier.animateItem(),
        calculatorHistoryItem = historyItem,
        formatterSymbols = formatterSymbols,
        addTokens = addTokens,
        onDelete = { onDelete(historyItem) },
        showDeleteButton = showDeleteButtons,
      )
    }
  }
}

@Composable
private fun HistoryListItem(
  modifier: Modifier = Modifier,
  calculatorHistoryItem: CalculatorHistoryItem,
  formatterSymbols: FormatterSymbols,
  addTokens: (String) -> Unit,
  onDelete: () -> Unit,
  showDeleteButton: Boolean,
) {
  Row(
    modifier = modifier.height(HistoryItemHeight),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    AnimatedVisibility(visible = showDeleteButton) {
      val delete = stringResource(Res.string.common_delete)
      Labelled(delete) {
        IconButton(onClick = onDelete, shapes = IconButtonDefaults.shapes()) {
          Icon(
            modifier = Modifier,
            imageVector = Symbols.Close,
            contentDescription = delete,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
    Column(
      modifier = Modifier.weight(1f).fillMaxHeight().padding(end = 8.dp),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.End,
    ) {
      FixedExpressionInputTextField(
        modifier = Modifier.fillMaxWidth(),
        value = calculatorHistoryItem.expression,
        formatterSymbols = formatterSymbols,
        textColor = MaterialTheme.colorScheme.onSurfaceVariant,
        onClick = { addTokens(calculatorHistoryItem.expression) },
      )

      FixedExpressionInputTextField(
        modifier = Modifier.fillMaxWidth(),
        value = calculatorHistoryItem.result,
        formatterSymbols = formatterSymbols,
        textColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
        onClick = { addTokens(calculatorHistoryItem.result) },
      )
    }
  }
}

internal val HistoryItemHeight = 108.dp

@Preview(showBackground = true)
@Composable
private fun PreviewHistoryListPlaceholder() {
  HistoryListPlaceholder(modifier = Modifier.fillMaxSize())
}

@Preview(showBackground = true)
@Composable
private fun PreviewCalculatorHistoryList() {
  val calculatorHistoryItems =
    listOf(
        "13.06.1989 23:59:15",
        "13.06.1989 23:59:16",
        "13.06.1989 23:59:17",
        "14.06.1989 23:59:17",
        "14.06.1989 23:59:18",
        "14.07.1989 23:59:18",
        "14.07.1989 23:59:19",
        "14.07.2005 23:59:19",
      )
      .map {
        CalculatorHistoryItem(id = it.hashCode(), expression = "12345".repeat(10), result = "67890")
      }

  CalculatorHistoryList(
    modifier = Modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh).fillMaxSize(),
    calculatorHistoryItems = calculatorHistoryItems,
    formatterSymbols = FormatterSymbols(Token.SPACE, Token.PERIOD, false),
    addTokens = {},
    onDelete = {},
    showDeleteButtons = true,
  )
}
