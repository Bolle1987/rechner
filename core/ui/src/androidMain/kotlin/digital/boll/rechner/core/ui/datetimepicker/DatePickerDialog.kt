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

package digital.boll.rechner.core.ui.datetimepicker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import digital.boll.rechner.core.ui.dialogBorder
import digital.boll.rechner.core.ui.EditorDialog
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.ZonedDateTime
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.common_cancel
import rechner.core.common.generated.resources.common_ok

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerDialog(
  modifier: Modifier = Modifier,
  zonedDateTime: ZonedDateTime,
  confirmLabel: String = stringResource(Res.string.common_ok),
  dismissLabel: String = stringResource(Res.string.common_cancel),
  onDismiss: () -> Unit = {},
  onConfirm: (ZonedDateTime) -> Unit,
) {
  // Material's DatePickerDialog is always 360 dp wide.
  val narrow = LocalConfiguration.current.screenWidthDp < 360
  val pickerState =
    rememberDatePickerState(
      initialSelectedDateMillis =
        zonedDateTime.withZoneSameLocal(ZoneOffset.UTC).toEpochSecond() * 1_000,
      yearRange = 0..9_999,
      initialDisplayMode = if (narrow) DisplayMode.Input else DisplayMode.Picker,
    )
  val containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
  val colors = DatePickerDefaults.colors(containerColor = containerColor)
  val confirmButton =
    @Composable {
      TextButton(
        onClick = {
          val millis = pickerState.selectedDateMillis ?: return@TextButton
          val date = LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneOffset.UTC)

          onConfirm(
            zonedDateTime
              .withYear(date.year)
              .withMonth(date.monthValue)
              .withDayOfMonth(date.dayOfMonth)
          )
        },
        shapes = ButtonDefaults.shapes(),
      ) {
        Text(confirmLabel)
      }
    }
  val dismissButton =
    @Composable {
      TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) { Text(dismissLabel) }
    }

  if (narrow || pickerState.displayMode == DisplayMode.Input) {
    EditorDialog(
      onDismissRequest = onDismiss,
      text = {
        DatePicker(
          state = pickerState,
          modifier = if (narrow) modifier else modifier.width(360.dp),
          colors = colors,
          showModeToggle = !narrow,
        )
      },
      confirmButton = {
        Row(
          Modifier.fillMaxWidth().padding(horizontal = 6.dp),
          horizontalArrangement = Arrangement.End,
        ) {
          dismissButton()
          confirmButton()
        }
      },
      horizontalPadding = 0.dp,
    )
  } else {
    DatePickerDialog(
      colors = colors,
      tonalElevation = 0.dp,
      modifier = modifier.dialogBorder(),
      onDismissRequest = onDismiss,
      confirmButton = confirmButton,
      dismissButton = dismissButton,
      content = { DatePicker(pickerState, colors = colors) },
    )
  }
}
