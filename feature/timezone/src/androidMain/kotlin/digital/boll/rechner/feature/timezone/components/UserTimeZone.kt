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

package digital.boll.rechner.feature.timezone.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.designsystem.LocalIs24Hour
import digital.boll.rechner.core.designsystem.LocalLocale
import digital.boll.rechner.core.designsystem.icons.symbols.History
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.designsystem.shapes.Sizes
import digital.boll.rechner.core.ui.buttonShapes
import digital.boll.rechner.core.ui.cardBackground
import digital.boll.rechner.core.ui.datetime.formatDateDayMonthYear
import digital.boll.rechner.core.ui.datetime.formatTimeAmPm
import digital.boll.rechner.core.ui.datetime.formatTimeHours
import digital.boll.rechner.core.ui.datetime.formatTimeMinutes
import digital.boll.rechner.core.ui.datetime.formatZone
import digital.boll.rechner.core.ui.squashable
import java.time.ZonedDateTime
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.time_zone_hint
import rechner.core.common.generated.resources.time_zone_now
import rechner.core.common.generated.resources.time_zone_selected_time

@Composable
internal fun UserTimeZone(
  modifier: Modifier,
  userTime: ZonedDateTime,
  onClick: () -> Unit,
  onResetClick: () -> Unit,
  showReset: Boolean,
) {
  val locale = LocalLocale.current
  val is24Hour = LocalIs24Hour.current

  Row(
    modifier =
      modifier
        .squashable(
          onClick = onClick,
          onLongClick = onResetClick,
          cornerRadiusRange = Sizes.small..Sizes.extraLarge,
          interactionSource = remember { MutableInteractionSource() },
        )
        .background(cardBackground())
        .padding(horizontal = 16.dp, vertical = 12.dp)
  ) {
    Column(Modifier.weight(1f)) {
      AnimatedVisibility(visible = showReset) {
        Text(
          text = stringResource(Res.string.time_zone_selected_time),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
          modifier =
            Modifier.padding(bottom = 4.dp)
              .background(
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                MaterialTheme.shapes.small,
              )
              .padding(horizontal = 8.dp, vertical = 2.dp),
        )
      }
      Text(
        text = userTime.formatZone(locale),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Row(verticalAlignment = Alignment.Bottom) {
        SlidingText(userTime.formatTimeHours(locale, is24Hour))
        TimeSeparator()
        SlidingText(userTime.formatTimeMinutes(locale))
        Spacer(Modifier.padding(4.dp))
        if (!is24Hour) {
          SlidingText(userTime.formatTimeAmPm(locale))
        }
      }

      Text(
        text = userTime.formatDateDayMonthYear(locale),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      AnimatedVisibility(visible = !showReset) {
        Text(
          text = stringResource(Res.string.time_zone_hint),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(top = 8.dp),
        )
      }
    }
    AnimatedVisibility(
      visible = showReset,
      enter = scaleIn() + fadeIn(),
      exit = scaleOut() + fadeOut(),
    ) {
      OutlinedButton(
        onClick = onResetClick,
        shapes = buttonShapes(),
        colors =
          ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurface
          ),
      ) {
        Icon(
          imageVector = Symbols.History,
          contentDescription = null,
          modifier = Modifier.padding(end = 6.dp).size(18.dp),
        )
        Text(stringResource(Res.string.time_zone_now))
      }
    }
  }
}

@Composable
private fun SlidingText(text: String) {
  AnimatedContent(
    targetState = text,
    label = "user time change",
    transitionSpec = {
      slideInVertically { height -> height } + fadeIn() togetherWith
        slideOutVertically { height -> -height } + fadeOut() using
        SizeTransform()
    },
  ) { target ->
    Text(
      text = target,
      style = MaterialTheme.typography.displayLarge,
      color = MaterialTheme.colorScheme.onSurface,
      overflow = TextOverflow.Visible,
      maxLines = 1,
    )
  }
}

@Composable
private fun TimeSeparator() {
  Text(
    text = ":",
    style = MaterialTheme.typography.displayLarge,
    color = MaterialTheme.colorScheme.onSurface,
    overflow = TextOverflow.Visible,
    maxLines = 1,
  )
}

@Preview
@Composable
private fun PreviewUserTimeZone() {
  UserTimeZone(
    modifier = Modifier,
    userTime = ZonedDateTime.now(),
    onClick = {},
    onResetClick = {},
    showReset = true,
  )
}
