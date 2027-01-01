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

package digital.boll.rechner.feature.datecalculator.birthday

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.designsystem.LocalLocale
import digital.boll.rechner.core.designsystem.shapes.Sizes
import digital.boll.rechner.core.ui.ListItemExpressiveDefaults
import digital.boll.rechner.core.ui.cardBackground
import digital.boll.rechner.core.ui.datetime.formatDateWeekDayMonthYear
import digital.boll.rechner.core.ui.datetimepicker.DatePickerDialog
import digital.boll.rechner.feature.datecalculator.components.DateFormattingViewModel
import digital.boll.rechner.feature.datecalculator.components.RelativeTime
import digital.boll.rechner.feature.datecalculator.components.ResultCard
import digital.boll.rechner.feature.datecalculator.components.ResultRow
import digital.boll.rechner.feature.datecalculator.components.formatGrouped
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.date_calculator_birthday_age
import rechner.core.common.generated.resources.date_calculator_birthday_date
import rechner.core.common.generated.resources.date_calculator_birthday_future
import rechner.core.common.generated.resources.date_calculator_birthday_lived
import rechner.core.common.generated.resources.date_calculator_birthday_lived_days
import rechner.core.common.generated.resources.date_calculator_birthday_lived_hours
import rechner.core.common.generated.resources.date_calculator_birthday_lived_months
import rechner.core.common.generated.resources.date_calculator_birthday_lived_weeks
import rechner.core.common.generated.resources.date_calculator_birthday_milestone_days
import rechner.core.common.generated.resources.date_calculator_birthday_milestone_years
import rechner.core.common.generated.resources.date_calculator_birthday_milestones
import rechner.core.common.generated.resources.date_calculator_birthday_new_age
import rechner.core.common.generated.resources.date_calculator_birthday_next
import rechner.core.common.generated.resources.date_calculator_birthday_next_date
import rechner.core.common.generated.resources.date_calculator_birthday_pick
import rechner.core.common.generated.resources.date_calculator_birthday_weekday
import rechner.core.common.generated.resources.date_calculator_birthday_when
import rechner.core.common.generated.resources.date_calculator_days
import rechner.core.common.generated.resources.date_calculator_months
import rechner.core.common.generated.resources.date_calculator_years

private const val DEFAULT_PICKER_AGE = 30L

@Composable
internal fun BirthdayPage() {
  val viewModel: DateFormattingViewModel = koinViewModel()
  val formatterSymbols = viewModel.formatterSymbols.collectAsStateWithLifecycle().value ?: return
  BirthdayView(formatterSymbols)
}

@Composable
private fun BirthdayView(formatterSymbols: FormatterSymbols) {
  val locale = LocalLocale.current
  val zone = remember { ZoneId.systemDefault() }
  var birth by rememberSaveable { mutableStateOf<LocalDate?>(null) }
  var showPicker by rememberSaveable { mutableStateOf(false) }
  val today = LocalDate.now(zone)
  val result = remember(birth, today) { birth?.let { birthday(it, today) } }
  val relativeTime = remember(locale, formatterSymbols) { RelativeTime(locale, formatterSymbols) }
  val shortDate =
    remember(locale) { DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale) }
  val longDate: (LocalDate) -> String = { it.atStartOfDay(zone).formatDateWeekDayMonthYear(locale) }

  Column(
    modifier =
      Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Sizes.large),
    verticalArrangement = Arrangement.spacedBy(Sizes.small),
  ) {
    Spacer(modifier = Modifier.height(Sizes.large))

    Column(
      modifier =
        Modifier.clip(ListItemExpressiveDefaults.singleShape)
          .clickable { showPicker = true }
          .background(cardBackground())
          .padding(Sizes.large)
          .fillMaxWidth()
    ) {
      Text(
        text = stringResource(Res.string.date_calculator_birthday_date),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = birth?.let(longDate) ?: stringResource(Res.string.date_calculator_birthday_pick),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }

    when (result) {
      null -> Unit
      is BirthdayResult.Future ->
        Text(
          text =
            stringResource(
              Res.string.date_calculator_birthday_future,
              relativeTime.days(result.daysUntil),
              longDate(result.birth),
            ),
          style = MaterialTheme.typography.bodyLarge,
          modifier = Modifier.padding(vertical = Sizes.small),
        )
      is BirthdayResult.Born -> {
        val grouped: (Long) -> String = { it.formatGrouped(formatterSymbols) }
        ResultCard(
          title = stringResource(Res.string.date_calculator_birthday_age),
          rows =
            listOf(
              ResultRow(stringResource(Res.string.date_calculator_years), result.age.years.toString()),
              ResultRow(stringResource(Res.string.date_calculator_months), result.age.months.toString()),
              ResultRow(stringResource(Res.string.date_calculator_days), result.age.days.toString()),
              ResultRow(
                stringResource(Res.string.date_calculator_birthday_weekday),
                result.birth.dayOfWeek.getDisplayName(TextStyle.FULL, locale),
              ),
            ),
        )
        ResultCard(
          title = stringResource(Res.string.date_calculator_birthday_next),
          rows =
            listOf(
              ResultRow(
                stringResource(Res.string.date_calculator_birthday_next_date),
                longDate(result.nextBirthday),
              ),
              ResultRow(
                stringResource(Res.string.date_calculator_birthday_when),
                relativeTime.days(result.daysUntilNext),
              ),
              ResultRow(
                stringResource(Res.string.date_calculator_birthday_new_age),
                result.nextAge.toString(),
              ),
            ),
        )
        ResultCard(
          title = stringResource(Res.string.date_calculator_birthday_lived),
          rows =
            listOf(
              ResultRow(
                stringResource(Res.string.date_calculator_birthday_lived_hours),
                "~" + grouped(result.totalHours),
              ),
              ResultRow(
                stringResource(Res.string.date_calculator_birthday_lived_days),
                grouped(result.totalDays),
              ),
              ResultRow(
                stringResource(Res.string.date_calculator_birthday_lived_weeks),
                grouped(result.totalWeeks),
              ),
              ResultRow(
                stringResource(Res.string.date_calculator_birthday_lived_months),
                grouped(result.totalMonths),
              ),
            ),
        )
        ResultCard(
          title = stringResource(Res.string.date_calculator_birthday_milestones),
          rows =
            result.milestones.map { (milestone, date, daysFromToday) ->
              val label =
                if (milestone.days > 0) {
                  stringResource(
                    Res.string.date_calculator_birthday_milestone_days,
                    grouped(milestone.days),
                  )
                } else {
                  stringResource(
                    Res.string.date_calculator_birthday_milestone_years,
                    milestone.years.toString(),
                  )
                }
              val whenText = relativeTime.days(daysFromToday)
              val value =
                if (daysFromToday == 0L) whenText else "${shortDate.format(date)} · $whenText"
              ResultRow(label, value)
            },
        )
      }
    }

    Spacer(modifier = Modifier.height(Sizes.large))
  }

  if (showPicker) {
    DatePickerDialog(
      zonedDateTime = (birth ?: today.minusYears(DEFAULT_PICKER_AGE)).atStartOfDay(zone),
      onDismiss = { showPicker = false },
      onConfirm = {
        birth = it.toLocalDate()
        showPicker = false
      },
    )
  }
}
