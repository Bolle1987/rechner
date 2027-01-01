/*
 * Unitto is a calculator for Android
 * Copyright (c) 2025 Elshan Agaev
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

package digital.boll.rechner.feature.glance.converter

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import digital.boll.rechner.core.common.KBigDecimal
import digital.boll.rechner.core.common.stateIn
import digital.boll.rechner.core.data.converter.UnitID
import digital.boll.rechner.core.data.converter.UnitSearchResultItem
import digital.boll.rechner.core.data.converter.UnitStats
import digital.boll.rechner.core.data.converter.UnitsRepository
import digital.boll.rechner.core.designsystem.shapes.Sizes
import digital.boll.rechner.core.model.converter.UnitGroup
import digital.boll.rechner.core.model.converter.UnitsListSorting
import digital.boll.rechner.core.model.converter.unit.NormalUnit
import digital.boll.rechner.core.ui.EmptyScreen
import digital.boll.rechner.core.ui.ListHeader
import digital.boll.rechner.core.ui.ListItemExpressiveDefaults
import digital.boll.rechner.core.ui.ScrollToTopOnNewSearch
import digital.boll.rechner.core.ui.SearchBar
import digital.boll.rechner.core.ui.textfield.observe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.unit_kilometer
import rechner.core.common.generated.resources.unit_kilometer_short
import rechner.core.common.generated.resources.unit_meter
import rechner.core.common.generated.resources.unit_meter_short

@Composable
internal fun ConverterWidgetConfigureSelectorRoute(
  navigateUp: () -> Unit,
  unitFromId: String,
  onClick: (unitId: String) -> Unit,
) {
  val viewModel: ConverterWidgetConfigureSelectorViewModel = koinViewModel {
    parametersOf(unitFromId)
  }
  LaunchedEffect(Unit) { viewModel.observeFilter() }

  val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
  if (uiState == null) {
    EmptyScreen()
  } else {
    ConverterWidgetConfigureSelectorScreen(
      uiState = uiState,
      navigateUp = navigateUp,
      onClick = onClick,
    )
  }
}

@Composable
private fun ConverterWidgetConfigureSelectorScreen(
  uiState: ConverterWidgetConfigureSelectorUIState,
  navigateUp: () -> Unit,
  onClick: (unitId: String) -> Unit,
) {
  val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

  Scaffold(
    contentColor = MaterialTheme.colorScheme.onSurface,
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    topBar = {
      SearchBar(state = uiState.query, navigateUp = navigateUp, scrollBehavior = scrollBehavior)
    },
  ) { paddingValues ->
    if (uiState.result == null) {
      EmptyScreen()
    } else {
      ConverterWidgetUnitList(
        modifier =
          Modifier.padding(paddingValues)
            .padding(start = Sizes.large, end = Sizes.large, bottom = Sizes.large),
        groupedUnits = uiState.result,
        query = uiState.resultQuery,
        onClick = onClick,
      )
    }
  }
}

@Composable
private fun ConverterWidgetUnitList(
  modifier: Modifier,
  groupedUnits: Map<UnitGroup, List<UnitSearchResultItem>>,
  query: String,
  onClick: (unitId: String) -> Unit,
) {
  val listState = rememberLazyListState()
  listState.ScrollToTopOnNewSearch(query)
  LazyColumn(
    modifier = modifier,
    state = listState,
    verticalArrangement = ListItemExpressiveDefaults.ListArrangement,
  ) {
    groupedUnits.forEach { (group, units) ->
      item(group.code, ContentType.HEADER) { ListHeader(text = stringResource(group.res)) }

      itemsIndexed(
        items = units,
        key = { _, item -> item.basicUnit.id },
        contentType = { _, _ -> ContentType.ITEM },
      ) { index, unit ->
        Text(
          text = stringResource(unit.basicUnit.displayName),
          style = MaterialTheme.typography.bodyMedium,
          modifier =
            Modifier.clip(ListItemExpressiveDefaults.listedShaped(index, units.size))
              .clickable { onClick(unit.basicUnit.id) }
              .background(MaterialTheme.colorScheme.surfaceBright)
              .padding(Sizes.medium)
              .fillMaxWidth(),
        )
      }
    }
  }
}

private enum class ContentType {
  HEADER,
  ITEM,
}

internal data class ConverterWidgetConfigureSelectorUIState(
  val query: TextFieldState,
  val result: Map<UnitGroup, List<UnitSearchResultItem>>?,
  /** The search text [result] was found for; it trails [query] while typing. */
  val resultQuery: String,
)

internal class ConverterWidgetConfigureSelectorViewModel(
  private val unitsRepo: UnitsRepository,
  private val unitFromId: String,
) : ViewModel() {
  private var job: Job? = null
  private val _query = TextFieldState()
  private val _searchResult =
    MutableStateFlow<Pair<String, Map<UnitGroup, List<UnitSearchResultItem>>>?>(null)
  val uiState =
    _searchResult
      .mapLatest { searchResult ->
        if (searchResult == null) return@mapLatest null
        ConverterWidgetConfigureSelectorUIState(
          query = _query,
          result = searchResult.second,
          resultQuery = searchResult.first,
        )
      }
      .stateIn(viewModelScope, null)

  suspend fun observeFilter() {
    _query.observe().collectLatest { query ->
      job?.cancel()
      job =
        viewModelScope.launch(Dispatchers.Default) {
          val groups =
            if (unitFromId.isEmpty()) {
              UnitGroup.entries.toList()
            } else {
              val unitFrom = unitsRepo.getById(unitFromId)
              listOf(unitFrom.group)
            }

          val result =
            unitsRepo
              .filter(
                query = query.toString(),
                unitGroups = groups,
                favoritesOnly = false,
                sorting = UnitsListSorting.USAGE,
              )
              .groupBy { it.basicUnit.group }

          _searchResult.update { query.toString() to result }
        }
    }
  }
}

@Preview
@Composable
private fun PreviewConverterWidgetSelectFrom() {
  ConverterWidgetConfigureSelectorScreen(
    uiState =
      ConverterWidgetConfigureSelectorUIState(
        query = rememberTextFieldState(),
        resultQuery = "",
        result =
          listOf(
              NormalUnit(
                UnitID.meter,
                KBigDecimal("2"),
                UnitGroup.LENGTH,
                Res.string.unit_meter,
                Res.string.unit_meter_short,
              ),
              NormalUnit(
                UnitID.kilometer,
                KBigDecimal("2"),
                UnitGroup.LENGTH,
                Res.string.unit_kilometer,
                Res.string.unit_kilometer_short,
              ),
            )
            .groupBy { it.group }
            .mapValues { (_, units) ->
              units.map { unit ->
                UnitSearchResultItem(
                  basicUnit = unit,
                  stats = UnitStats(unit.id),
                  conversion = null,
                )
              }
            },
      ),
    navigateUp = {},
    onClick = {},
  )
}
