/*
 * Unitto is a calculator for Android
 * Copyright (c) 2023-2024 Elshan Agaev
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

package digital.boll.rechner.feature.datecalculator.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import digital.boll.rechner.core.designsystem.LocalIs24Hour
import digital.boll.rechner.core.designsystem.LocalLocale
import digital.boll.rechner.core.designsystem.shapes.Sizes
import digital.boll.rechner.core.ui.ListItemExpressiveDefaults
import digital.boll.rechner.core.ui.cardBackground
import digital.boll.rechner.core.ui.datetime.formatDateDayMonthYear
import digital.boll.rechner.core.ui.datetime.formatDateWeekDayMonthYear
import digital.boll.rechner.core.ui.datetime.formatTime
import digital.boll.rechner.feature.datecalculator.ZonedDateTimeUtils
import java.time.ZonedDateTime

@Composable
internal fun DateTimeBlock(
  modifier: Modifier = Modifier,
  title: String,
  onTimeClick: () -> Unit = {},
  onDateClick: () -> Unit = {},
  onLongClick: () -> Unit = {},
  dateTime: ZonedDateTime,
) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.Start,
    verticalArrangement = ListItemExpressiveDefaults.ListArrangement,
  ) {
    val locale = LocalLocale.current
    Column(
      modifier =
        Modifier.clip(ListItemExpressiveDefaults.firstShape)
          .combinedClickable(onClick = onTimeClick, onLongClick = onLongClick)
          .background(cardBackground())
          .padding(
            start = Sizes.large,
            end = Sizes.large,
            top = Sizes.large,
            bottom = Sizes.extraSmall,
          )
          .fillMaxWidth()
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        maxLines = 1,
        color = MaterialTheme.colorScheme.onSurface,
      )
      val is24Hour = LocalIs24Hour.current
      val formattedTime =
        remember(dateTime, locale, is24Hour) { dateTime.formatTime(locale, is24Hour) }
      AnimatedText(
        modifier = Modifier,
        targetState = formattedTime,
        style = MaterialTheme.typography.displaySmall,
      )
    }
    val dates =
      remember(dateTime, locale) {
        listOf(dateTime.formatDateWeekDayMonthYear(locale), dateTime.formatDateDayMonthYear(locale))
      }
    val style = MaterialTheme.typography.bodyLarge
    val textMeasurer = rememberTextMeasurer()
    BoxWithConstraints(
      modifier =
        Modifier.clip(ListItemExpressiveDefaults.lastShape)
          .combinedClickable(onClick = onDateClick, onLongClick = onLongClick)
          .background(cardBackground())
          .padding(Sizes.large)
          .fillMaxWidth()
    ) {
      val width = constraints.maxWidth
      fun fits(text: String, size: Float) =
        textMeasurer.measure(text, style.copy(fontSize = size.sp), maxLines = 1).size.width <= width
      val full = style.fontSize.value
      val sizes = generateSequence(full) { it - 0.5f }.takeWhile { it >= DateFontSizeMin.value }
      val (formattedDate, size) =
        dates.firstOrNull { fits(it, full) }?.let { it to full }
          ?: (sizes.firstOrNull { fits(dates.last(), it) } ?: DateFontSizeMin.value).let {
            dates.last() to it
          }
      val lineHeight =
        with(LocalDensity.current) { textMeasurer.measure(dates.last(), style).size.height.toDp() }
      AnimatedText(
        modifier = Modifier.heightIn(min = lineHeight),
        targetState = formattedDate,
        style = style.copy(fontSize = size.sp),
      )
    }
  }
}

private val DateFontSizeMin = 12.sp

@Composable
private fun AnimatedText(modifier: Modifier, targetState: String, style: TextStyle) {
  AnimatedContent(
    modifier = modifier,
    targetState = targetState,
    transitionSpec = {
      slideInVertically { height -> height } + fadeIn() togetherWith
        slideOutVertically { height -> -height } + fadeOut() using
        SizeTransform()
    },
    label = "Animated date",
  ) { text ->
    Text(
      text = text,
      style = style,
      maxLines = 1,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Preview
@Composable
private fun DateTimeBlockPreview() {
  DateTimeBlock(
    modifier = Modifier.width(224.dp),
    title = "End",
    dateTime = ZonedDateTimeUtils.nowWithMinutes(),
  )
}
