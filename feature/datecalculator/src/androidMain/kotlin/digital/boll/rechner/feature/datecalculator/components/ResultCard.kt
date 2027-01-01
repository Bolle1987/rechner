/*
 * Rechner
 * Copyright (c) 2027 Bolle - https://github.com/Bolle1987
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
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

import android.icu.text.DecimalFormat
import android.icu.text.NumberFormat
import android.icu.text.RelativeDateTimeFormatter
import android.icu.text.RelativeDateTimeFormatter.AbsoluteUnit
import android.icu.text.RelativeDateTimeFormatter.Direction
import android.icu.text.RelativeDateTimeFormatter.RelativeUnit
import android.icu.util.ULocale
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.common.stateIn
import digital.boll.rechner.core.datastore.UserPreferencesRepository
import digital.boll.rechner.core.designsystem.shapes.Sizes
import digital.boll.rechner.core.ui.ListItemExpressiveDefaults
import digital.boll.rechner.core.ui.cardBackground
import digital.boll.rechner.core.ui.textfield.formatExpression
import java.time.Duration
import java.time.Instant
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

internal data class ResultRow(val label: String, val value: String)

@Composable
internal fun ResultCard(modifier: Modifier = Modifier, title: String, rows: List<ResultRow>) {
  Column(
    modifier =
      modifier
        .clip(ListItemExpressiveDefaults.singleShape)
        .background(cardBackground())
        .padding(Sizes.large)
        .fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.primary,
    )
    SelectionContainer {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        rows.forEach { row ->
          Column {
            Text(
              text = row.label,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = row.value,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }
  }
}

internal fun Long.formatGrouped(formatterSymbols: FormatterSymbols): String =
  toString().formatExpression(formatterSymbols)

internal class RelativeTime(locale: Locale, formatterSymbols: FormatterSymbols) {
  private val formatter: RelativeDateTimeFormatter

  init {
    val numberFormat = NumberFormat.getIntegerInstance(ULocale.forLocale(locale))
    if (numberFormat is DecimalFormat) {
      val grouping = formatterSymbols.groupingSeparator.firstOrNull()
      if (grouping == null) {
        numberFormat.isGroupingUsed = false
      } else {
        numberFormat.decimalFormatSymbols =
          numberFormat.decimalFormatSymbols.apply { groupingSeparator = grouping }
      }
    }
    formatter = RelativeDateTimeFormatter.getInstance(ULocale.forLocale(locale), numberFormat)
  }

  fun days(days: Long): String =
    when {
      days == 0L -> formatter.format(Direction.THIS, AbsoluteUnit.DAY)
      days > 0 -> formatter.format(days.toDouble(), Direction.NEXT, RelativeUnit.DAYS)
      else -> formatter.format(abs(days).toDouble(), Direction.LAST, RelativeUnit.DAYS)
    }

  fun between(instant: Instant, now: Instant): String {
    val seconds = Duration.between(now, instant).seconds
    val direction = if (seconds < 0) Direction.LAST else Direction.NEXT
    val absSeconds = abs(seconds)
    val (unit, unitSeconds) =
      units.firstOrNull { (_, length) -> absSeconds >= length } ?: (RelativeUnit.SECONDS to 1L)
    val amount = (absSeconds.toDouble() / unitSeconds).roundToLong()
    return formatter.format(amount.toDouble(), direction, unit)
  }

  private companion object {
    val units =
      listOf(
        RelativeUnit.YEARS to 31_557_600L,
        RelativeUnit.MONTHS to 2_629_800L,
        RelativeUnit.WEEKS to 604_800L,
        RelativeUnit.DAYS to 86_400L,
        RelativeUnit.HOURS to 3_600L,
        RelativeUnit.MINUTES to 60L,
      )
  }
}

internal class DateFormattingViewModel(userPrefsRepository: UserPreferencesRepository) :
  ViewModel() {
  val formatterSymbols: StateFlow<FormatterSymbols?> =
    userPrefsRepository.formattingPrefs
      .map<_, FormatterSymbols?> { it.formatterSymbols }
      .stateIn(viewModelScope, null)
}
