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

package digital.boll.rechner.feature.converter

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.common.KBigDecimal
import digital.boll.rechner.core.common.collectAsStateWithLifecycleKMP
import digital.boll.rechner.core.data.converter.UnitID
import digital.boll.rechner.core.data.converter.UnitSearchResultItem
import digital.boll.rechner.core.data.converter.UnitStats
import digital.boll.rechner.core.model.converter.UnitGroup
import digital.boll.rechner.core.model.converter.unit.NormalUnit
import digital.boll.rechner.core.ui.EmptyScreen
import digital.boll.rechner.core.ui.SearchBar
import digital.boll.rechner.feature.converter.components.ChipsRow
import digital.boll.rechner.feature.converter.components.FavoritesButton
import digital.boll.rechner.feature.converter.components.UnitsList
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.settings_favorite_units
import rechner.core.common.generated.resources.unit_foot
import rechner.core.common.generated.resources.unit_foot_short
import rechner.core.common.generated.resources.unit_inch
import rechner.core.common.generated.resources.unit_inch_short
import rechner.core.common.generated.resources.unit_kilometer
import rechner.core.common.generated.resources.unit_kilometer_short
import rechner.core.common.generated.resources.unit_meter
import rechner.core.common.generated.resources.unit_meter_short
import rechner.core.common.generated.resources.unit_mile
import rechner.core.common.generated.resources.unit_mile_short
import rechner.core.common.generated.resources.unit_nautical_mile
import rechner.core.common.generated.resources.unit_nautical_mile_short
import rechner.core.common.generated.resources.unit_yard
import rechner.core.common.generated.resources.unit_yard_short

@Composable
internal fun UnitFromSelectorRoute(
  unitSelectorViewModel: UnitFromSelectorViewModel,
  updateUnitFrom: (String) -> Unit,
  navigateUp: () -> Unit,
  navigateToUnitGroups: () -> Unit,
) {
  LaunchedEffect(Unit) { unitSelectorViewModel.observeSearchFilters() }

  when (
    val uiState = unitSelectorViewModel.unitFromUIState.collectAsStateWithLifecycleKMP().value
  ) {
    is UnitSelectorUIState.UnitFrom ->
      UnitFromSelectorScreen(
        uiState = uiState,
        toggleFavoritesOnly = unitSelectorViewModel::updateShowFavoritesOnly,
        updateUnitFrom = updateUnitFrom,
        updateUnitGroup = unitSelectorViewModel::updateSelectedUnitGroup,
        favoriteUnit = unitSelectorViewModel::favoriteUnit,
        navigateUp = navigateUp,
        navigateToUnitGroups = navigateToUnitGroups,
      )
    else -> EmptyScreen()
  }
}

@Composable
private fun UnitFromSelectorScreen(
  uiState: UnitSelectorUIState.UnitFrom,
  toggleFavoritesOnly: (Boolean) -> Unit,
  updateUnitFrom: (String) -> Unit,
  updateUnitGroup: (UnitGroup?) -> Unit,
  favoriteUnit: (UnitSearchResultItem) -> Unit,
  navigateUp: () -> Unit,
  navigateToUnitGroups: () -> Unit,
) {
  val ime = WindowInsets.ime
  val density = LocalDensity.current
  val keyboardOpen by remember(ime, density) { derivedStateOf { ime.getBottom(density) > 0 } }
  val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
  LaunchedEffect(uiState.query.text.toString()) { scrollBehavior.state.heightOffset = 0f }
  var expanded by rememberSaveable { mutableStateOf(false) }
  val scrollFilters = uiState.units != null && (keyboardOpen || expanded)
  val filters: @Composable () -> Unit = {
    ChipsRow(
      modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 4.dp).fillMaxWidth(),
      chosenUnitGroup = uiState.selectedUnitGroup,
      expanded = expanded,
      onExpandedChange = { expanded = it },
      items = uiState.shownUnitGroups,
      selectAction = updateUnitGroup,
      navigateToSettingsAction = navigateToUnitGroups,
    )
  }

  Scaffold(
    contentColor = MaterialTheme.colorScheme.onSurface,
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    topBar = {
      Column(Modifier.background(MaterialTheme.colorScheme.surfaceContainer)) {
        SearchBar(
          state = uiState.query,
          navigateUp = navigateUp,
          trailingIcon = {
            FavoritesButton(uiState.showFavoritesOnly, stringResource(Res.string.settings_favorite_units)) {
              toggleFavoritesOnly(!uiState.showFavoritesOnly)
            }
          },
          scrollBehavior = scrollBehavior,
          clearFocusOnCollapse = false,
        )

        if (!scrollFilters) filters()
      }
    },
  ) { paddingValues ->
    if (uiState.units != null) {
      UnitsList(
        modifier = Modifier,
        searchResult = uiState.units,
        query = uiState.unitsQuery,
        navigateToUnitGroups = navigateToUnitGroups,
        selectedUnitId = uiState.unitFromId,
        supportLabel = { stringResource(it.basicUnit.shortName) },
        onClick = {
          uiState.query.clearText()
          updateUnitFrom(it.basicUnit.id)
          navigateUp()
        },
        favoriteUnit = { favoriteUnit(it) },
        contentPadding = paddingValues,
        header = if (scrollFilters) filters else null,
        keyboardOpen = keyboardOpen,
        filtersExpanded = expanded,
      )
    }
  }
}

@Preview
@Composable
private fun UnitFromSelectorScreenPreview() {
  val units: Map<UnitGroup, List<UnitSearchResultItem>> =
    mapOf(
      UnitGroup.LENGTH to
        listOf(
            NormalUnit(
              UnitID.meter,
              KBigDecimal("1000000000000000000"),
              UnitGroup.LENGTH,
              Res.string.unit_meter,
              Res.string.unit_meter_short,
            ),
            NormalUnit(
              UnitID.kilometer,
              KBigDecimal("1000000000000000000000"),
              UnitGroup.LENGTH,
              Res.string.unit_kilometer,
              Res.string.unit_kilometer_short,
            ),
            NormalUnit(
              UnitID.nautical_mile,
              KBigDecimal("1852000000000000000000"),
              UnitGroup.LENGTH,
              Res.string.unit_nautical_mile,
              Res.string.unit_nautical_mile_short,
            ),
            NormalUnit(
              UnitID.inch,
              KBigDecimal("25400000000000000"),
              UnitGroup.LENGTH,
              Res.string.unit_inch,
              Res.string.unit_inch_short,
            ),
            NormalUnit(
              UnitID.foot,
              KBigDecimal("304800000000000000"),
              UnitGroup.LENGTH,
              Res.string.unit_foot,
              Res.string.unit_foot_short,
            ),
            NormalUnit(
              UnitID.yard,
              KBigDecimal("914400000000000000"),
              UnitGroup.LENGTH,
              Res.string.unit_yard,
              Res.string.unit_yard_short,
            ),
            NormalUnit(
              UnitID.mile,
              KBigDecimal("1609344000000000000000"),
              UnitGroup.LENGTH,
              Res.string.unit_mile,
              Res.string.unit_mile_short,
            ),
          )
          .map { UnitSearchResultItem(it, UnitStats(it.id), null) }
    )

  UnitFromSelectorScreen(
    uiState =
      UnitSelectorUIState.UnitFrom(
        unitFromId = UnitID.kilometer,
        query = TextFieldState("test"),
        units = units,
        unitsQuery = "test",
        selectedUnitGroup = UnitGroup.SPEED,
        shownUnitGroups = UnitGroup.entries,
        showFavoritesOnly = false,
      ),
    toggleFavoritesOnly = {},
    updateUnitFrom = {},
    updateUnitGroup = {},
    favoriteUnit = {},
    navigateUp = {},
    navigateToUnitGroups = {},
  )
}
