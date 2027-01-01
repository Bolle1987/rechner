/*
 * Unitto is a calculator for Android
 * Copyright (c) 2022-2025 Elshan Agaev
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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.FabPosition
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.designsystem.LocalWindowSize

@Composable
private fun toolBarVisible() = LocalWindowSize.current.heightSizeClass > WindowHeightSizeClass.Compact

@Composable
fun ToolTabDivider() {
  if (!LocalTitleDivider.current || !toolBarVisible()) HorizontalDivider()
}

@Composable
internal fun Modifier.titleDivider(): Modifier {
  if (!LocalTitleDivider.current) return this
  val color = MaterialTheme.colorScheme.outlineVariant
  return drawWithContent {
    drawContent()
    val height = 1.dp.toPx().coerceAtMost(size.height)
    drawRect(color, Offset(0f, size.height - height), Size(size.width, height))
  }
}

@Composable
fun ScaffoldWithTopBar(
  modifier: Modifier = Modifier,
  title: @Composable () -> Unit,
  navigationIcon: @Composable () -> Unit,
  actions: @Composable RowScope.() -> Unit = {},
  colors: TopAppBarColors =
    TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
  floatingActionButton: @Composable () -> Unit = {},
  floatingActionButtonPosition: FabPosition = FabPosition.End,
  scrollBehavior: TopAppBarScrollBehavior? = null,
  snackbarHost: @Composable () -> Unit = {},
  content: @Composable (PaddingValues) -> Unit,
) {
  Scaffold(
    contentColor = MaterialTheme.colorScheme.onSurface,
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    modifier = modifier,
    topBar = {
      AnimatedVisibility(
        visible = toolBarVisible(),
        enter = slideInVertically() + fadeIn(),
        exit = slideOutVertically() + fadeOut(),
      ) {
        TopAppBar(
          modifier = Modifier.excludeSystemGestures().titleDivider(),
          title = title,
          navigationIcon = {
            if (LocalWindowSize.current.widthSizeClass != WindowWidthSizeClass.Expanded) {
              navigationIcon()
            }
          },
          actions = actions,
          colors = colors,
          scrollBehavior = scrollBehavior,
        )
      }
    },
    floatingActionButton = floatingActionButton,
    floatingActionButtonPosition = floatingActionButtonPosition,
    snackbarHost = snackbarHost,
    content = content,
  )
}
