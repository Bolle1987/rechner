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

package digital.boll.rechner.feature.timezone

import androidx.compose.ui.unit.dp
import android.icu.text.LocaleDisplayNames
import android.icu.text.TimeZoneNames
import android.icu.util.TimeZone
import android.icu.util.ULocale
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import digital.boll.rechner.core.common.displayName
import digital.boll.rechner.core.common.offset
import digital.boll.rechner.core.common.regionName
import digital.boll.rechner.core.designsystem.LocalIs24Hour
import digital.boll.rechner.core.designsystem.LocalLocale
import digital.boll.rechner.core.designsystem.shapes.Sizes
import digital.boll.rechner.core.model.timezone.SearchResultZone
import digital.boll.rechner.core.ui.dialogBorder
import digital.boll.rechner.core.ui.EmptyScreen
import digital.boll.rechner.core.ui.ListItemExpressive
import digital.boll.rechner.core.ui.ListItemExpressiveDefaults
import digital.boll.rechner.core.ui.ScrollToTopOnNewSearch
import digital.boll.rechner.core.ui.SearchBar
import digital.boll.rechner.core.ui.SearchPlaceholder
import digital.boll.rechner.core.ui.datetime.formatTime
import java.time.ZonedDateTime
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.common_close
import rechner.core.common.generated.resources.common_help
import rechner.core.common.generated.resources.time_zone_add_help
import rechner.core.common.generated.resources.time_zone_add_title
import rechner.core.common.generated.resources.time_zone_no_results_support
import rechner.core.common.generated.resources.time_zone_search_hint

@Composable
internal fun AddTimeZoneRoute(
  viewModel: AddTimeZoneViewModel = koinViewModel(),
  navigateUp: () -> Unit,
  userTime: ZonedDateTime,
) {
  val locale = ULocale.forLocale(LocalLocale.current)
  LaunchedEffect(locale) { viewModel.observeSearchFilters(locale) }

  when (val uiState = viewModel.uiState.collectAsStateWithLifecycle().value) {
    AddTimeZoneUIState.Loading -> EmptyScreen()
    is AddTimeZoneUIState.Ready ->
      AddTimeZoneScreen(
        uiState = uiState,
        navigateUp = navigateUp,
        addToFavorites = viewModel::addToFavorites,
        userTime = userTime,
      )
  }
}

@Composable
fun AddTimeZoneScreen(
  uiState: AddTimeZoneUIState.Ready,
  navigateUp: () -> Unit,
  addToFavorites: (TimeZone) -> Unit,
  userTime: ZonedDateTime,
) {
  val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
  // Outside the crossfade, so the list keeps its place while the placeholder shows.
  val listState = rememberLazyListState()
  listState.ScrollToTopOnNewSearch(uiState.resultsQuery)

  Scaffold(
    contentColor = MaterialTheme.colorScheme.onSurface,
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    topBar = {
      SearchBar(
        state = uiState.query,
        navigateUp = navigateUp,
        scrollBehavior = scrollBehavior,
        placeholder = stringResource(Res.string.time_zone_search_hint),
      )
    },
  ) { paddingValues ->
    Crossfade(
      modifier = Modifier.fillMaxSize(),
      targetState = uiState.searchResults.isEmpty() and uiState.query.text.isNotEmpty(),
      label = "Placeholder",
    ) { empty ->
      if (empty) {
        var showHelpDialog by rememberSaveable { mutableStateOf(false) }
        SearchPlaceholder(
          modifier = Modifier.padding(paddingValues),
          onButtonClick = { showHelpDialog = true },
          supportText = stringResource(Res.string.time_zone_no_results_support),
          buttonLabel = stringResource(Res.string.common_help),
        )
        if (showHelpDialog) {
          AlertDialog(
            modifier = Modifier.dialogBorder(),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 0.dp,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurface,
            title = { Text(stringResource(Res.string.time_zone_add_title)) },
            text = { Text(stringResource(Res.string.time_zone_add_help)) },
            confirmButton = {
              TextButton(onClick = { showHelpDialog = false }, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(Res.string.common_close))
              }
            },
            onDismissRequest = { showHelpDialog = false },
          )
        }
      } else {
        val locale = LocalLocale.current
        val is24Hour = LocalIs24Hour.current

        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          state = listState,
          contentPadding =
            paddingValues +
              PaddingValues(start = Sizes.large, end = Sizes.large, bottom = Sizes.large),
          verticalArrangement = ListItemExpressiveDefaults.ListArrangement,
        ) {
          itemsIndexed(uiState.searchResults, { index, item -> item.timeZone.id }) { index, item ->
            ListItemExpressive(
              shape = ListItemExpressiveDefaults.listedShaped(index, uiState.searchResults.size),
              modifier = Modifier.animateItem(),
              onClick = {
                addToFavorites(item.timeZone)
                navigateUp()
              },
              headlineContent = { Text(item.name) },
              supportingContent = { Text(item.region) },
              trailingContent = {
                Text(
                  text = item.timeZone.offset(userTime).formatTime(locale, is24Hour),
                  style = MaterialTheme.typography.headlineSmall,
                )
              },
            )
          }
        }
      }
    }
  }
}

@Preview
@Composable
private fun PreviewAddTimeZoneScreen() {
  val locale = ULocale.getDefault()
  val timeZoneNames = remember(locale) { TimeZoneNames.getInstance(locale) }
  val localeDisplayNames = remember(locale) { LocaleDisplayNames.getInstance(locale) }

  AddTimeZoneScreen(
    uiState =
      AddTimeZoneUIState.Ready(
        query = TextFieldState(),
        resultsQuery = "",
        searchResults =
          listOf("UTC", "Africa/Addis_Ababa", "ACT").map {
            val zone = TimeZone.getTimeZone(it)
            SearchResultZone(
              timeZone = zone,
              region =
                zone.regionName(
                  timeZoneNames = timeZoneNames,
                  localeDisplayNames = localeDisplayNames,
                ),
              name = zone.displayName(locale),
              rank = 0,
            )
          },
      ),
    navigateUp = {},
    addToFavorites = {},
    userTime = ZonedDateTime.now(),
  )
}
