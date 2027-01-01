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

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimeInputDefaults
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerDialogDefaults
import androidx.compose.material3.TimePickerDisplayMode
import androidx.compose.material3.TimePickerLayoutType
import androidx.compose.material3.TimePickerSelectionMode
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.isInputValid
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.designsystem.LocalIs24Hour
import digital.boll.rechner.core.ui.EditorDialog
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.common_cancel
import rechner.core.common.generated.resources.common_ok
import rechner.core.common.generated.resources.common_select_time

private const val LandscapeDialWidth = 608
private const val LandscapeDialHeight = 460

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TimePickerDialog(
  hour: Int,
  minute: Int,
  onCancel: () -> Unit,
  onConfirm: (hour: Int, minute: Int) -> Unit,
  confirmLabel: String = stringResource(Res.string.common_ok),
) {
  val is24Hour = LocalIs24Hour.current
  var pickerState by rememberSaveable(stateSaver = TimePickerStateSaver) {
    mutableStateOf(TimePickerState(hour, minute, is24Hour))
  }
  LaunchedEffect(is24Hour) {
    val previous = pickerState
    if (previous.is24hour != is24Hour) {
      pickerState = TimePickerState(previous.hour, previous.minute, is24Hour).apply {
        selection = previous.selection
      }
    }
  }
  val configuration = LocalConfiguration.current
  val landscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
  val dialFits = if (landscape) {
    configuration.screenWidthDp >= LandscapeDialWidth && configuration.screenHeightDp >= LandscapeDialHeight
  } else {
    configuration.screenHeightDp.dp >= TimePickerDialogDefaults.MinHeightForTimePicker &&
      configuration.screenWidthDp >= 320
  }
  var displayMode by rememberSaveable(stateSaver = DisplayModeSaver) {
    mutableStateOf(if (dialFits) TimePickerDisplayMode.Picker else TimePickerDisplayMode.Input)
  }
  val containerColor = MaterialTheme.colorScheme.surfaceContainerHigh

  val showDial = dialFits && displayMode == TimePickerDisplayMode.Picker
  val numericInput: @Composable () -> Unit = {
    key(pickerState) {
      TimeInput(state = pickerState, colors = TimeInputDefaults.colors(containerColor = containerColor))
    }
  }
  val actions: @Composable () -> Unit = {
    TextButton(onClick = onCancel, shapes = ButtonDefaults.shapes()) {
      Text(stringResource(Res.string.common_cancel))
    }
    TextButton(
      onClick = { onConfirm(pickerState.hour, pickerState.minute) },
      enabled = showDial || pickerState.isInputValid,
      shapes = ButtonDefaults.shapes(),
    ) {
      Text(confirmLabel)
    }
  }
  val inline = landscape && !dialFits
  EditorDialog(
    wide = landscape,
    onDismissRequest = onCancel,
    title = {
      if (!inline || !WindowInsets.isImeVisible) Text(stringResource(Res.string.common_select_time))
    },
    text = {
      Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        if (inline) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            itemVerticalAlignment = Alignment.CenterVertically,
          ) {
            numericInput()
            FlowRow(
              Modifier.weight(1f, fill = false),
              horizontalArrangement = Arrangement.End,
            ) { actions() }
          }
        } else if (showDial) {
          TimePicker(
            state = pickerState,
            layoutType = if (landscape) TimePickerLayoutType.Horizontal else TimePickerLayoutType.Vertical,
            colors = TimePickerDefaults.colors(containerColor = containerColor),
          )
        } else {
          numericInput()
        }
      }
    },
    confirmButton = {
      if (!inline) Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        if (dialFits) {
          TimePickerDialogDefaults.DisplayModeToggle(
            onDisplayModeChange = {
              displayMode =
                if (displayMode == TimePickerDisplayMode.Picker) TimePickerDisplayMode.Input
                else TimePickerDisplayMode.Picker
            },
            displayMode = displayMode,
            modifier = Modifier.offset(x = (-12).dp),
          )
        }
        FlowRow(
          Modifier.weight(1f),
          horizontalArrangement = Arrangement.End,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          actions()
        }
      }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
private val TimePickerStateSaver =
  listSaver<TimePickerState, Any>(
    save = { state ->
      listOf(state.hour, state.minute, state.is24hour, state.selection == TimePickerSelectionMode.Minute)
    },
    restore = { (hour, minute, is24Hour, minuteSelected) ->
      TimePickerState(hour as Int, minute as Int, is24Hour as Boolean).apply {
        selection = if (minuteSelected as Boolean) TimePickerSelectionMode.Minute else TimePickerSelectionMode.Hour
      }
    },
  )

private val DisplayModeSaver =
  Saver<TimePickerDisplayMode, Int>(
    save = { if (it == TimePickerDisplayMode.Picker) 0 else 1 },
    restore = { if (it == 0) TimePickerDisplayMode.Picker else TimePickerDisplayMode.Input },
  )
