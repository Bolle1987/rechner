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

package digital.boll.rechner.feature.datecalculator.addsubtract

import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.touchlab.kermit.Logger
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.designsystem.ExpressivePreview
import digital.boll.rechner.core.designsystem.icons.symbols.Event
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.designsystem.shapes.Sizes
import digital.boll.rechner.core.ui.EmptyScreen
import digital.boll.rechner.core.ui.SegmentRow
import digital.boll.rechner.core.ui.TextFieldBox
import digital.boll.rechner.core.ui.TextFieldRow
import digital.boll.rechner.core.ui.buttonShapes
import digital.boll.rechner.core.ui.segmentColors
import digital.boll.rechner.feature.datecalculator.ZonedDateTimeUtils
import digital.boll.rechner.feature.datecalculator.components.DateTimeBlock
import digital.boll.rechner.feature.datecalculator.components.DateTimeDialogs
import digital.boll.rechner.feature.datecalculator.components.DialogState
import digital.boll.rechner.feature.datecalculator.components.TimeUnitTextField
import java.time.ZonedDateTime
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.date_calculator_add
import rechner.core.common.generated.resources.date_calculator_calendar_failed
import rechner.core.common.generated.resources.date_calculator_create_event
import rechner.core.common.generated.resources.date_calculator_days
import rechner.core.common.generated.resources.date_calculator_end
import rechner.core.common.generated.resources.date_calculator_hours
import rechner.core.common.generated.resources.date_calculator_minutes
import rechner.core.common.generated.resources.date_calculator_months
import rechner.core.common.generated.resources.date_calculator_start
import rechner.core.common.generated.resources.date_calculator_subtract
import rechner.core.common.generated.resources.date_calculator_weeks
import rechner.core.common.generated.resources.date_calculator_years

@Composable
internal fun AddSubtractPage() {
  val viewModel: AddSubtractViewModel = koinViewModel()
  LaunchedEffect(Unit) { viewModel.observeInput() }

  when (val uiState = viewModel.uiState.collectAsStateWithLifecycle().value) {
    AddSubtractUIState.Loading -> EmptyScreen()
    is AddSubtractUIState.Ready ->
      AddSubtractView(
        uiState = uiState,
        updateStart = viewModel::updateStart,
        updateAddition = viewModel::updateAddition,
      )
  }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AddSubtractView(
  uiState: AddSubtractUIState.Ready,
  updateStart: (ZonedDateTime) -> Unit,
  updateAddition: (Boolean) -> Unit,
) {
  val context = LocalContext.current
  val calendarError = stringResource(Res.string.date_calculator_calendar_failed)
  var dialogState by rememberSaveable(stateSaver = DialogState.saver) { mutableStateOf(DialogState.NONE) }
  val showResult = uiState.result != null && uiState.start != uiState.result

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(Sizes.large),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    AnimatedContent(
      targetState = showResult,
      label = "Reveal result",
      transitionSpec = { fadeIn() togetherWith fadeOut() using SizeTransform() },
    ) { show ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Sizes.small),
      ) {
        DateTimeBlock(
          modifier = Modifier.weight(1f),
          title = stringResource(Res.string.date_calculator_start),
          onTimeClick = { dialogState = DialogState.FROM_TIME },
          onDateClick = { dialogState = DialogState.FROM_DATE },
          onLongClick = { updateStart(ZonedDateTimeUtils.nowWithMinutes()) },
          dateTime = uiState.start,
        )

        if (show && uiState.result != null) {
          DateTimeBlock(
            modifier = Modifier.weight(1f),
            title = stringResource(Res.string.date_calculator_end),
            dateTime = uiState.result,
          )
        }
      }
    }

    OperationSelector(
      modifier = Modifier.fillMaxWidth(),
      updateAddition = updateAddition,
      addition = uiState.addition,
    )

    InputTextFieldsBox(
      modifier = Modifier.fillMaxWidth(),
      formatterSymbols = uiState.formatterSymbols,
      years = uiState.years,
      months = uiState.months,
      weeks = uiState.weeks,
      days = uiState.days,
      hours = uiState.hours,
      minutes = uiState.minutes,
    )

    Button(
      enabled = uiState.result != null,
      onClick = { uiState.result?.let { context.createEvent(uiState.start, it, calendarError) } },
      shapes = buttonShapes(),
      modifier = Modifier.fillMaxWidth().height(ButtonDefaults.MediumContainerHeight),
      contentPadding = ButtonDefaults.TextButtonWithIconContentPadding,
    ) {
      Icon(
        imageVector = Symbols.Event,
        contentDescription = stringResource(Res.string.date_calculator_create_event),
        modifier = Modifier.size(ButtonDefaults.MediumIconSize),
      )
      Spacer(Modifier.size(ButtonDefaults.MediumIconSpacing))
      Text(
        text = stringResource(Res.string.date_calculator_create_event),
        style = ButtonDefaults.textStyleFor(ButtonDefaults.MediumContainerHeight),
      )
    }
  }

  DateTimeDialogs(
    dialogState = dialogState,
    updateDialogState = { dialogState = it },
    date = uiState.start,
    updateDate = updateStart,
    timeState = DialogState.FROM_TIME,
    dateState = DialogState.FROM_DATE,
  )
}

@Composable
private fun OperationSelector(
  modifier: Modifier,
  updateAddition: (Boolean) -> Unit,
  addition: Boolean,
) {
  SegmentRow(
    labels =
      listOf(
        "+ ${stringResource(Res.string.date_calculator_add)}",
        "− ${stringResource(Res.string.date_calculator_subtract)}",
      ),
    selected = if (addition) 0 else 1,
    onSelect = { updateAddition(it == 0) },
    modifier = modifier,
    colors = segmentColors(),
  )
}

@Composable
private fun InputTextFieldsBox(
  modifier: Modifier,
  formatterSymbols: FormatterSymbols,
  years: TextFieldState,
  months: TextFieldState,
  weeks: TextFieldState,
  days: TextFieldState,
  hours: TextFieldState,
  minutes: TextFieldState,
) {
  TextFieldBox(modifier = modifier) {
    TextFieldRow {
      TimeUnitTextField(
        modifier = Modifier.weight(1f),
        state = years,
        label = stringResource(Res.string.date_calculator_years),
        maxValue = MAX_YEARS_AND_MONTHS,
        formatterSymbols = formatterSymbols,
        allowFraction = false,
      )

      TimeUnitTextField(
        modifier = Modifier.weight(1f),
        state = months,
        label = stringResource(Res.string.date_calculator_months),
        maxValue = MAX_YEARS_AND_MONTHS,
        formatterSymbols = formatterSymbols,
        allowFraction = false,
      )
    }

    TextFieldRow {
      TimeUnitTextField(
        modifier = Modifier.weight(1f),
        state = weeks,
        label = stringResource(Res.string.date_calculator_weeks),
        maxValue = MAX_WEEKS_AND_DAYS,
        formatterSymbols = formatterSymbols,
        allowFraction = false,
      )

      TimeUnitTextField(
        modifier = Modifier.weight(1f),
        state = days,
        label = stringResource(Res.string.date_calculator_days),
        maxValue = MAX_WEEKS_AND_DAYS,
        formatterSymbols = formatterSymbols,
        allowFraction = false,
      )
    }

    TextFieldRow {
      TimeUnitTextField(
        modifier = Modifier.weight(1f),
        state = hours,
        label = stringResource(Res.string.date_calculator_hours),
        maxValue = MAX_HOURS,
        formatterSymbols = formatterSymbols,
        allowFraction = false,
      )

      TimeUnitTextField(
        modifier = Modifier.weight(1f),
        state = minutes,
        label = stringResource(Res.string.date_calculator_minutes),
        formatterSymbols = formatterSymbols,
        maxValue = MAX_MINUTES,
        imeAction = ImeAction.Done,
        allowFraction = false,
      )
    }
  }
}

private fun Context.createEvent(start: ZonedDateTime, end: ZonedDateTime, error: String) {
  val millisecondsInSecond = 1_000
  val startMillis: Long = start.toEpochSecond() * millisecondsInSecond
  val endMillis: Long = end.toEpochSecond() * millisecondsInSecond
  val intent =
    Intent(Intent.ACTION_INSERT)
      .setData(CalendarContract.Events.CONTENT_URI)
      .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startMillis)
      .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMillis)
      .putExtra(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_BUSY)
  try {
    startActivity(intent)
  } catch (e: Exception) {
    Logger.e(e, TAG) { "Failed to create event" }
    Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
  }
}

private const val TAG = "AddSubtractPage"

@Preview
@Composable
private fun AddSubtractViewPreview() = ExpressivePreview {
  AddSubtractView(
    uiState =
      AddSubtractUIState.Ready(
        addition = true,
        start = ZonedDateTimeUtils.nowWithMinutes(),
        result = ZonedDateTimeUtils.nowWithMinutes().plusSeconds(1),
        years = remember { TextFieldState("12") },
        months = remember { TextFieldState("12") },
        weeks = remember { TextFieldState("12") },
        days = remember { TextFieldState("12") },
        hours = remember { TextFieldState("12") },
        minutes = remember { TextFieldState("12") },
        formatterSymbols = FormatterSymbols(Token.SPACE, Token.PERIOD, false),
      ),
    updateStart = {},
    updateAddition = {},
  )
}
