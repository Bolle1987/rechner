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

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import digital.boll.rechner.core.designsystem.icons.symbols.Help
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.designsystem.shapes.Sizes

@Composable
fun ListItemExpressive(
  headlineContent: @Composable () -> Unit,
  modifier: Modifier = Modifier,
  supportingContent: @Composable (() -> Unit)? = null,
  leadingContent: @Composable (() -> Unit)? = null,
  trailingContent: @Composable (() -> Unit)? = null,
  secondaryContent: @Composable (() -> Unit),
  secondaryContentPadding: PaddingValues =
    PaddingValues(start = 56.dp, end = Sizes.large, bottom = Sizes.small),
  interactionSource: MutableInteractionSource? = null,
  role: Role? = null,
  colors: ListItemColors =
    ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceBright),
  shape: Shape,
) {
  Column(modifier = modifier.clip(shape).background(colors.containerColor)) {
    ListItemExpressive(
      modifier = Modifier,
      headlineContent = headlineContent,
      supportingContent = supportingContent,
      leadingContent = leadingContent,
      trailingContent = trailingContent,
      colors = colors,
      onClick = null,
      interactionSource = interactionSource,
      role = role,
      shape = RectangleShape,
    )
    Box(modifier = Modifier.fillMaxWidth().padding(secondaryContentPadding)) { secondaryContent() }
  }
}

@Composable
fun ListItemExpressive(
  headlineContent: @Composable () -> Unit,
  modifier: Modifier = Modifier,
  supportingContent: @Composable (() -> Unit)? = null,
  leadingContent: @Composable (() -> Unit)? = null,
  trailingContent: @Composable (() -> Unit)? = null,
  onClick: (() -> Unit)?,
  interactionSource: MutableInteractionSource? = null,
  role: Role? = null,
  colors: ListItemColors =
    ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceBright),
  shape: Shape,
) {
  val baseModifier =
    if (onClick == null) modifier.clip(shape)
    else
      modifier
        .clip(shape)
        .clickable(onClick = onClick, interactionSource = interactionSource, role = role)
  Row(
    modifier =
      baseModifier
        .background(colors.containerColor)
        .padding(horizontal = 16.dp)
        .heightIn(min = if (supportingContent == null) 56.dp else 72.dp),
    horizontalArrangement = Arrangement.spacedBy(16.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    leadingContent?.let { ProvideColor(color = colors.leadingContentColor, content = it) }

    Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
      ProvideStyle(
        color = colors.contentColor,
        textStyle = ListItemExpressiveDefaults.headlineTextStyle,
        content = headlineContent,
      )
      supportingContent?.let {
        ProvideStyle(
          color = colors.supportingContentColor,
          textStyle = ListItemExpressiveDefaults.supportingTextStyle,
          content = it,
        )
      }
    }
    trailingContent?.let { ProvideColor(color = colors.trailingContentColor, content = it) }
  }
}

object ListItemExpressiveDefaults {
  val headlineTextStyle: TextStyle
    @Stable
    @Composable
    get() =
      MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight(HEADLINE_TEXT_FONT_WEIGHT))

  val supportingTextStyle: TextStyle
    @Stable @Composable get() = MaterialTheme.typography.bodyMedium.copy(lineHeight = 16.sp)

  private const val HEADLINE_TEXT_FONT_WEIGHT = 450

  fun listedShaped(indexInList: Int, listSize: Int): Shape {
    if (listSize == 1) return singleShape
    val isFirst = indexInList == 0
    val isLast = indexInList == listSize - 1
    return when {
      isFirst -> firstShape
      isLast -> lastShape
      else -> middleShape
    }
  }

  val ListArrangement = Arrangement.spacedBy(2.dp)

  @Stable
  val firstShape: Shape
    get() = RoundedCornerShape(Sizes.large, Sizes.large, Sizes.extraSmall, Sizes.extraSmall)

  @Stable
  val middleShape: Shape
    get() = RoundedCornerShape(Sizes.extraSmall)

  @Stable
  val lastShape: Shape
    get() = RoundedCornerShape(Sizes.extraSmall, Sizes.extraSmall, Sizes.large, Sizes.large)

  @Stable
  val singleShape: Shape
    get() = RoundedCornerShape(Sizes.large)
}

@Preview
@Composable
private fun PreviewListItem1() {
  Column(verticalArrangement = ListItemExpressiveDefaults.ListArrangement) {
    ListItemExpressive(
      modifier = Modifier,
      onClick = null,
      headlineContent = { Text("Headline") },
      supportingContent = { Text("Support") },
      leadingContent = { Icon(imageVector = Symbols.Help, contentDescription = null) },
      shape = ListItemExpressiveDefaults.firstShape,
    )

    var radioState by rememberSaveable { mutableStateOf(false) }
    ListItemExpressive(
      modifier = Modifier,
      onClick = null,
      headlineContent = { Text("Headline") },
      leadingContent = {
        RadioButton(selected = radioState, onClick = { radioState = !radioState })
      },
      shape = ListItemExpressiveDefaults.middleShape,
    )
  }
}
