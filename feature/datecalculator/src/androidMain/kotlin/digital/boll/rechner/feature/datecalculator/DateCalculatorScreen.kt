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

package digital.boll.rechner.feature.datecalculator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import digital.boll.rechner.core.ui.DrawerButton
import digital.boll.rechner.core.ui.HeaderTitle
import digital.boll.rechner.core.ui.ScaffoldWithTopBar
import digital.boll.rechner.core.ui.ToolTabDivider
import digital.boll.rechner.feature.datecalculator.addsubtract.AddSubtractPage
import digital.boll.rechner.feature.datecalculator.birthday.BirthdayPage
import digital.boll.rechner.feature.datecalculator.difference.DateDifferencePage
import digital.boll.rechner.feature.datecalculator.unixtime.UnixTimePage
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.date_calculator_add
import rechner.core.common.generated.resources.date_calculator_birthday
import rechner.core.common.generated.resources.date_calculator_difference
import rechner.core.common.generated.resources.date_calculator_subtract
import rechner.core.common.generated.resources.date_calculator_title
import rechner.core.common.generated.resources.date_calculator_title_short
import rechner.core.common.generated.resources.date_calculator_unix_time

@Composable
internal fun DateCalculatorRoute(openDrawer: () -> Unit) {
  DateCalculatorScreen(openDrawer = openDrawer)
}

@Composable
internal fun DateCalculatorScreen(openDrawer: () -> Unit) {
  val addSubtractLabel =
    "${stringResource(Res.string.date_calculator_add)}/${stringResource(Res.string.date_calculator_subtract)}"
  val differenceLabel = stringResource(Res.string.date_calculator_difference)
  val unixTimeLabel = stringResource(Res.string.date_calculator_unix_time)
  val birthdayLabel = stringResource(Res.string.date_calculator_birthday)
  val focusManager = LocalFocusManager.current

  val allTabs =
    remember(addSubtractLabel, differenceLabel, unixTimeLabel, birthdayLabel) {
      listOf(addSubtractLabel, differenceLabel, unixTimeLabel, birthdayLabel)
    }
  val pagerState = rememberPagerState { allTabs.size }
  val coroutineScope = rememberCoroutineScope()

  ScaffoldWithTopBar(
    modifier = Modifier,
    title = {
      HeaderTitle(
        stringResource(Res.string.date_calculator_title),
        short = stringResource(Res.string.date_calculator_title_short),
      )
    },
    navigationIcon = { DrawerButton(openDrawer) },
  ) { paddingValues ->
    Column(Modifier.consumeWindowInsets(paddingValues).padding(paddingValues)) {
      DateTabRow(allTabs, pagerState.currentPage) { index ->
        coroutineScope.launch { pagerState.animateScrollToPage(index) }
      }

      HorizontalPager(state = pagerState, verticalAlignment = Alignment.Top) { page ->
        when (page) {
          0 -> AddSubtractPage()
          1 -> {
            SideEffect { focusManager.clearFocus(true) }
            DateDifferencePage()
          }
          2 -> UnixTimePage()
          3 -> {
            SideEffect { focusManager.clearFocus(true) }
            BirthdayPage()
          }
        }
      }
    }
  }
}

private val TabPaddingMin = 4.dp

private val TabFontSizeMin = 12.sp

@Composable
private fun DateTabRow(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
  val full = MaterialTheme.typography.titleSmall
  val measurer = rememberTextMeasurer()
  val density = LocalDensity.current
  BoxWithConstraints(Modifier.fillMaxWidth()) {
    // One pixel per tab is kept for rounding.
    val room = constraints.maxWidth - labels.size * (2 * with(density) { TabPaddingMin.roundToPx() } + 1)
    val style =
      remember(labels, room, full, density) {
        generateSequence(full.fontSize.value) { it - 0.5f }
          .takeWhile { it >= TabFontSizeMin.value }
          .map { full.copy(fontSize = it.sp) }
          .firstOrNull { style ->
            labels.sumOf { measurer.measure(it, style, maxLines = 1, softWrap = false).size.width } <= room
          }
      }
    if (style != null) {
      FittedTabRow(labels, selected, onSelect, style)
    } else {
      PrimaryScrollableTabRow(
        selectedTabIndex = selected,
        divider = { ToolTabDivider() },
        edgePadding = 0.dp,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.primary,
      ) {
        labels.forEachIndexed { index, label ->
          Tab(selected = index == selected, onClick = { onSelect(index) }, text = { Text(label) })
        }
      }
    }
  }
}

@Composable
private fun FittedTabRow(labels: List<String>, selected: Int, onSelect: (Int) -> Unit, style: TextStyle) {
  val colors = MaterialTheme.colorScheme
  CompositionLocalProvider(LocalContentColor provides colors.primary) {
    Layout(
      content = {
        labels.forEachIndexed { index, label ->
          Tab(selected = index == selected, onClick = { onSelect(index) }) {
            Box(Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
              Text(label, style = style, maxLines = 1, softWrap = false)
            }
          }
        }
        Box { ToolTabDivider() }
        Box(Modifier.background(colors.primary, RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)))
      },
      modifier = Modifier.fillMaxWidth().background(colors.surfaceContainer).selectableGroup(),
    ) { measurables, constraints ->
      val tabs = measurables.take(labels.size)
      val total = constraints.maxWidth
      val texts = tabs.map { it.maxIntrinsicWidth(Constraints.Infinity) }
      val spare = total - texts.sum()
      val share = Math.floorDiv(spare, tabs.size)
      val widths = texts.mapIndexed { index, width -> width + share + if (index < spare - share * tabs.size) 1 else 0 }
      val height = tabs.indices.maxOf { tabs[it].maxIntrinsicHeight(widths[it]) }
      val placed = tabs.mapIndexed { index, tab -> tab.measure(Constraints.fixed(widths[index], height)) }
      val divider = measurables[tabs.size].measure(Constraints.fixedWidth(total))
      val line = texts[selected].coerceAtLeast(24.dp.roundToPx())
      val indicator = measurables[tabs.size + 1].measure(Constraints.fixed(line, 3.dp.roundToPx()))
      layout(total, height) {
        var x = 0
        placed.forEachIndexed { index, tab ->
          tab.place(x, 0)
          if (index == selected) indicator.place(x + (widths[index] - line) / 2, height - indicator.height, 1f)
          x += widths[index]
        }
        divider.place(0, height - divider.height)
      }
    }
  }
}

@Preview
@Composable
private fun DateCalculatorScreenPreview() {
  DateCalculatorScreen(openDrawer = {})
}
