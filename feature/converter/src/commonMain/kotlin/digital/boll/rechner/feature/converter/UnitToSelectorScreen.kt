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

package digital.boll.rechner.feature.converter

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.Preview
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.common.KBigDecimal
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.common.collectAsStateWithLifecycleKMP
import digital.boll.rechner.core.common.toFormattedString
import digital.boll.rechner.core.data.converter.ConverterResult
import digital.boll.rechner.core.data.converter.UnitID
import digital.boll.rechner.core.data.converter.UnitSearchResultItem
import digital.boll.rechner.core.data.converter.UnitStats
import digital.boll.rechner.core.model.converter.UnitGroup
import digital.boll.rechner.core.model.converter.unit.NormalUnit
import digital.boll.rechner.core.ui.EmptyScreen
import digital.boll.rechner.core.ui.SearchBar
import digital.boll.rechner.core.ui.textfield.formatExpression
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
internal fun UnitToSelectorRoute(
  unitSelectorViewModel: UnitToSelectorViewModel,
  updateUnitTo: (String) -> Unit,
  navigateUp: () -> Unit,
  navigateToUnitGroups: () -> Unit,
) {
  LaunchedEffect(Unit) { unitSelectorViewModel.observeSearchFilters() }

  when (val uiState = unitSelectorViewModel.unitToUIState.collectAsStateWithLifecycleKMP().value) {
    is UnitSelectorUIState.UnitTo ->
      UnitToSelectorScreen(
        uiState = uiState,
        toggleFavoritesOnly = unitSelectorViewModel::updateShowFavoritesOnly,
        updateUnitTo = updateUnitTo,
        favoriteUnit = unitSelectorViewModel::favoriteUnit,
        navigateUp = navigateUp,
        navigateToUnitGroups = navigateToUnitGroups,
      )
    else -> EmptyScreen()
  }
}

@Composable
private fun UnitToSelectorScreen(
  uiState: UnitSelectorUIState.UnitTo,
  toggleFavoritesOnly: (Boolean) -> Unit,
  updateUnitTo: (String) -> Unit,
  favoriteUnit: (UnitSearchResultItem) -> Unit,
  navigateUp: () -> Unit,
  navigateToUnitGroups: () -> Unit,
) {
  val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

  Scaffold(
    contentColor = MaterialTheme.colorScheme.onSurface,
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    topBar = {
      SearchBar(
        state = uiState.query,
        navigateUp = navigateUp,
        trailingIcon = {
          FavoritesButton(uiState.showFavoritesOnly, stringResource(Res.string.settings_favorite_units)) {
            toggleFavoritesOnly(!uiState.showFavoritesOnly)
          }
        },
        scrollBehavior = scrollBehavior,
      )
    },
  ) { paddingValues ->
    if (uiState.units != null) {
      UnitsList(
        modifier = Modifier,
        searchResult = uiState.units,
        query = uiState.unitsQuery,
        navigateToUnitGroups = navigateToUnitGroups,
        selectedUnitId = uiState.unitTo.id,
        supportLabel = {
          val shortName = stringResource(it.basicUnit.shortName)
          remember(uiState.scale, uiState.formatterSymbols) {
            unitToSupportLabel(
              shortName = shortName,
              unitSearchResultItem = it,
              scale = uiState.scale,
              formatterSymbols = uiState.formatterSymbols,
            )
          }
        },
        onClick = {
          uiState.query.clearText()
          updateUnitTo(it.basicUnit.id)
          navigateUp()
        },
        favoriteUnit = { favoriteUnit(it) },
        contentPadding = paddingValues,
      )
    }
  }
}

private fun unitToSupportLabel(
  shortName: String,
  unitSearchResultItem: UnitSearchResultItem,
  scale: Int,
  formatterSymbols: FormatterSymbols,
): String {
  return when (val conversion = unitSearchResultItem.conversion) {
    is ConverterResult.Default -> {
      val formattedConversion =
        conversion.value.toFormattedString(scale).formatExpression(formatterSymbols)

      "$formattedConversion $shortName"
    }
    is ConverterResult.NumberBase -> "${conversion.value} $shortName"
    else -> shortName
  }
}

@Preview
@Composable
private fun UnitToSelectorPreview() {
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

  UnitToSelectorScreen(
    uiState =
      UnitSelectorUIState.UnitTo(
        unitTo = units.values.first().first().basicUnit,
        query = TextFieldState("test"),
        units = units,
        unitsQuery = "test",
        showFavoritesOnly = false,
        scale = 3,
        formatterSymbols = FormatterSymbols(Token.SPACE, Token.PERIOD, false),
      ),
    toggleFavoritesOnly = {},
    updateUnitTo = {},
    favoriteUnit = {},
    navigateUp = {},
    navigateToUnitGroups = {},
  )
}
