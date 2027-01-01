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

package digital.boll.rechner.feature.datecalculator.unixtime

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.designsystem.LocalIs24Hour
import digital.boll.rechner.core.designsystem.LocalLocale
import digital.boll.rechner.core.designsystem.shapes.Sizes
import digital.boll.rechner.core.ui.FilterChip
import digital.boll.rechner.core.ui.ListItemExpressiveDefaults
import digital.boll.rechner.core.ui.cardBackground
import digital.boll.rechner.core.ui.rowSubtitle
import digital.boll.rechner.core.ui.textfield.TimestampInputTransformation
import digital.boll.rechner.core.ui.textfield.toPlainDecimalOrNull
import digital.boll.rechner.feature.datecalculator.ZonedDateTimeUtils
import digital.boll.rechner.feature.datecalculator.components.DateFormattingViewModel
import digital.boll.rechner.feature.datecalculator.components.DateTimeBlock
import digital.boll.rechner.feature.datecalculator.components.DateTimeDialogs
import digital.boll.rechner.feature.datecalculator.components.DialogState
import digital.boll.rechner.feature.datecalculator.components.RelativeTime
import digital.boll.rechner.feature.datecalculator.components.ResultCard
import digital.boll.rechner.feature.datecalculator.components.ResultRow
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.date_calculator_unix_auto
import rechner.core.common.generated.resources.date_calculator_unix_date_time
import rechner.core.common.generated.resources.date_calculator_unix_detected
import rechner.core.common.generated.resources.date_calculator_unix_from_date
import rechner.core.common.generated.resources.date_calculator_unix_input_utc
import rechner.core.common.generated.resources.date_calculator_unix_local_time
import rechner.core.common.generated.resources.date_calculator_unix_microseconds
import rechner.core.common.generated.resources.date_calculator_unix_milliseconds
import rechner.core.common.generated.resources.date_calculator_unix_milliseconds_value
import rechner.core.common.generated.resources.date_calculator_unix_nanoseconds
import rechner.core.common.generated.resources.date_calculator_unix_not_a_number
import rechner.core.common.generated.resources.date_calculator_unix_note
import rechner.core.common.generated.resources.date_calculator_unix_now
import rechner.core.common.generated.resources.date_calculator_unix_out_of_range
import rechner.core.common.generated.resources.date_calculator_unix_relative
import rechner.core.common.generated.resources.date_calculator_unix_result
import rechner.core.common.generated.resources.date_calculator_unix_seconds
import rechner.core.common.generated.resources.date_calculator_unix_seconds_value
import rechner.core.common.generated.resources.date_calculator_unix_timestamp
import rechner.core.common.generated.resources.date_calculator_unix_to_date
import rechner.core.common.generated.resources.date_calculator_unix_use_now

private const val CLOCK_INTERVAL_MS = 250L
private const val MAX_INPUT_LENGTH = 21

private val timestampUnitSaver = Saver<TimestampUnit?, Long>(
  save = { it?.nanos },
  restore = { nanos -> TimestampUnit.entries.firstOrNull { it.nanos == nanos } },
)

internal val TimestampUnit.label: StringResource
  get() =
    when (this) {
      TimestampUnit.SECONDS -> Res.string.date_calculator_unix_seconds
      TimestampUnit.MILLISECONDS -> Res.string.date_calculator_unix_milliseconds
      TimestampUnit.MICROSECONDS -> Res.string.date_calculator_unix_microseconds
      TimestampUnit.NANOSECONDS -> Res.string.date_calculator_unix_nanoseconds
    }

@Composable
internal fun UnixTimePage() {
  val viewModel: DateFormattingViewModel = koinViewModel()
  val formatterSymbols = viewModel.formatterSymbols.collectAsStateWithLifecycle().value ?: return
  UnixTimeView(formatterSymbols)
}

@Composable
private fun UnixTimeView(formatterSymbols: FormatterSymbols) {
  val locale = LocalLocale.current
  val input = rememberTextFieldState()
  var unit by rememberSaveable(stateSaver = timestampUnitSaver) { mutableStateOf<TimestampUnit?>(null) }
  var dateTime by rememberSaveable { mutableStateOf(ZonedDateTimeUtils.nowWithMinutes()) }
  var inputIsUtc by rememberSaveable { mutableStateOf(false) }
  var dialogState by rememberSaveable(stateSaver = DialogState.saver) { mutableStateOf(DialogState.NONE) }

  var now by remember { mutableStateOf(Instant.now()) }
  LaunchedEffect(Unit) {
    while (true) {
      now = Instant.now()
      delay(CLOCK_INTERVAL_MS)
    }
  }

  val relativeTime = remember(locale, formatterSymbols) { RelativeTime(locale, formatterSymbols) }
  val is24Hour = LocalIs24Hour.current
  val dateTimeFormatter =
    remember(locale, is24Hour) {
      val pattern = DateFormat.getBestDateTimePattern(locale, if (is24Hour) "yMMMMEEEEdHms" else "yMMMMEEEEdhms")
      DateTimeFormatter.ofPattern(pattern, locale)
    }
  val parsed = remember(input.text, unit) {
    val text = input.text.toString()
    val value = if ('E' in text || 'e' in text) text.toPlainDecimalOrNull(MAX_INPUT_LENGTH) else text
    parseTimestamp(value.orEmpty(), unit)
  }
  val zone = remember { ZoneId.systemDefault() }

  Column(
    modifier =
      Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Sizes.large),
    verticalArrangement = Arrangement.spacedBy(Sizes.small),
  ) {
    Spacer(modifier = Modifier.height(Sizes.large))

    Column(
      modifier =
        Modifier.clip(ListItemExpressiveDefaults.singleShape)
          .background(cardBackground())
          .padding(Sizes.large)
          .fillMaxWidth()
    ) {
      Text(
        text = stringResource(Res.string.date_calculator_unix_now),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      SelectionContainer {
        Column {
          Text(
            text = now.epochSecond.toString(),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${now.toEpochMilli()} ms",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
      TextButton(
        onClick = {
          input.setTextAndPlaceCursorAtEnd(now.epochSecond.toString())
          unit = null
        },
        colors =
          ButtonDefaults.textButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurface
          ),
      ) {
        Text(stringResource(Res.string.date_calculator_unix_use_now))
      }
    }

    SectionTitle(stringResource(Res.string.date_calculator_unix_to_date))

    val error =
      when (parsed) {
        TimestampResult.NotANumber -> stringResource(Res.string.date_calculator_unix_not_a_number)
        TimestampResult.OutOfRange -> stringResource(Res.string.date_calculator_unix_out_of_range)
        else -> null
      }
    val valid = parsed as? TimestampResult.Valid
    val hint =
      valid?.detectedFromDigits?.let { digits ->
        stringResource(
          Res.string.date_calculator_unix_detected,
          stringResource(valid.unit.label),
          digits,
        )
      }
    val support = error ?: hint
    val supportingText: (@Composable () -> Unit)? =
      if (support == null) null else ({ Text(support) })
    OutlinedTextField(
      modifier = Modifier.fillMaxWidth(),
      state = input,
      inputTransformation = remember { TimestampInputTransformation(MAX_INPUT_LENGTH) },
      label = { Text(stringResource(Res.string.date_calculator_unix_timestamp)) },
      lineLimits = TextFieldLineLimits.SingleLine,
      isError = error != null,
      supportingText = supportingText,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )

    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      FilterChip(
        isSelected = unit == null,
        onClick = { unit = null },
        label = stringResource(Res.string.date_calculator_unix_auto),
      )
      TimestampUnit.entries.forEach { option ->
        FilterChip(
          isSelected = unit == option,
          onClick = { unit = option },
          label = stringResource(option.label),
        )
      }
    }

    if (parsed is TimestampResult.Valid) {
      val instant = parsed.instant
      ResultCard(
        title = stringResource(Res.string.date_calculator_unix_result),
        rows =
          listOf(
            ResultRow("ISO 8601", DateTimeFormatter.ISO_INSTANT.format(instant)),
            ResultRow("UTC", dateTimeFormatter.format(instant.atZone(ZoneOffset.UTC))),
            ResultRow(
              stringResource(Res.string.date_calculator_unix_local_time, zone.id),
              dateTimeFormatter.format(instant.atZone(zone)),
            ),
            ResultRow(
              stringResource(Res.string.date_calculator_unix_relative),
              relativeTime.between(instant, now),
            ),
          ),
      )
    }

    SectionTitle(stringResource(Res.string.date_calculator_unix_from_date))

    DateTimeBlock(
      modifier = Modifier.fillMaxWidth(),
      title = stringResource(Res.string.date_calculator_unix_date_time),
      onTimeClick = { dialogState = DialogState.FROM_TIME },
      onDateClick = { dialogState = DialogState.FROM_DATE },
      onLongClick = { dateTime = ZonedDateTimeUtils.nowWithMinutes() },
      dateTime = dateTime,
    )

    Row(verticalAlignment = Alignment.CenterVertically) {
      Switch(checked = inputIsUtc, onCheckedChange = { inputIsUtc = it })
      Text(
        text = stringResource(Res.string.date_calculator_unix_input_utc),
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(start = Sizes.medium),
      )
    }

    val fromDate =
      (if (inputIsUtc) dateTime.withZoneSameLocal(ZoneOffset.UTC) else dateTime).toInstant()
    ResultCard(
      title = stringResource(Res.string.date_calculator_unix_result),
      rows =
        listOf(
          ResultRow(
            stringResource(Res.string.date_calculator_unix_seconds_value),
            fromDate.epochSecond.toString(),
          ),
          ResultRow(
            stringResource(Res.string.date_calculator_unix_milliseconds_value),
            fromDate.toEpochMilli().toString(),
          ),
          ResultRow("ISO 8601", DateTimeFormatter.ISO_INSTANT.format(fromDate)),
        ),
    )

    Text(
      text = stringResource(Res.string.date_calculator_unix_note),
      style = MaterialTheme.typography.bodySmall,
      color = rowSubtitle(),
      modifier = Modifier.padding(vertical = Sizes.small),
    )

    Spacer(modifier = Modifier.height(Sizes.large))
  }

  DateTimeDialogs(
    dialogState = dialogState,
    updateDialogState = { dialogState = it },
    date = dateTime,
    updateDate = { dateTime = it },
    timeState = DialogState.FROM_TIME,
    dateState = DialogState.FROM_DATE,
  )
}

@Composable
internal fun SectionTitle(text: String) {
  Text(
    text = text,
    style = MaterialTheme.typography.titleSmall,
    color = MaterialTheme.colorScheme.primary,
    modifier = Modifier.padding(top = Sizes.medium),
  )
}
