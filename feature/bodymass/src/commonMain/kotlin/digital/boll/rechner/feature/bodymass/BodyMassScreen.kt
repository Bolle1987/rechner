/*
 * Unitto is a calculator for Android
 * Copyright (c) 2024-2026 Elshan Agaev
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

package digital.boll.rechner.feature.bodymass

import androidx.compose.material3.MaterialTheme
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.common.KBigDecimal
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.common.collectAsStateWithLifecycleKMP
import digital.boll.rechner.core.common.isEqualTo
import digital.boll.rechner.core.ui.dialogBorder
import digital.boll.rechner.core.ui.DrawerButton
import digital.boll.rechner.core.ui.EmptyScreen
import digital.boll.rechner.core.ui.HeaderTitle
import digital.boll.rechner.core.ui.ScaffoldWithTopBar
import digital.boll.rechner.core.ui.SegmentRow
import digital.boll.rechner.core.ui.TextFieldBox
import digital.boll.rechner.core.ui.TextFieldRow
import digital.boll.rechner.core.ui.buttonShapes
import digital.boll.rechner.core.ui.segmentColors
import digital.boll.rechner.feature.bodymass.components.BodyMassResult
import digital.boll.rechner.feature.bodymass.components.BodyMassTextField
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.body_mass_height
import rechner.core.common.generated.resources.body_mass_help
import rechner.core.common.generated.resources.body_mass_imperial
import rechner.core.common.generated.resources.body_mass_metric
import rechner.core.common.generated.resources.body_mass_title
import rechner.core.common.generated.resources.body_mass_title_short
import rechner.core.common.generated.resources.body_mass_weight
import rechner.core.common.generated.resources.common_close
import rechner.core.common.generated.resources.common_help
import rechner.core.common.generated.resources.unit_centimeter_short
import rechner.core.common.generated.resources.unit_foot_short
import rechner.core.common.generated.resources.unit_inch_short
import rechner.core.common.generated.resources.unit_kilogram_short
import rechner.core.common.generated.resources.unit_pound_short

@Composable
internal fun BodyMassRoute(openDrawer: () -> Unit) {
  val viewModel: BodyMassViewModel = koinViewModel()
  LaunchedEffect(Unit) { viewModel.observeInput() }

  when (val uiState = viewModel.uiState.collectAsStateWithLifecycleKMP().value) {
    BodyMassUIState.Loading -> EmptyScreen()
    is BodyMassUIState.Ready ->
      BodyMassScreen(
        uiState = uiState,
        updateIsMetric = viewModel::updateIsMetric,
        openDrawer = openDrawer,
      )
  }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BodyMassScreen(
  uiState: BodyMassUIState.Ready,
  updateIsMetric: (Boolean) -> Unit,
  openDrawer: () -> Unit,
) {
  val weightShortLabel =
    stringResource(
      if (uiState.isMetric) Res.string.unit_kilogram_short else Res.string.unit_pound_short
    )

  ScaffoldWithTopBar(
    title = {
      HeaderTitle(
        stringResource(Res.string.body_mass_title),
        short = stringResource(Res.string.body_mass_title_short),
      )
    },
    navigationIcon = { DrawerButton(openDrawer) },
  ) { paddingValues ->
    Column(
      modifier =
        Modifier.verticalScroll(rememberScrollState())
          .padding(paddingValues)
          .padding(16.dp)
          .fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      BodyMassInputModeSelector(
        modifier = Modifier.fillMaxWidth(),
        updateIsMetric = updateIsMetric,
        isMetric = uiState.isMetric,
      )

      BodyMassInputBox(
        modifier = Modifier.fillMaxWidth(),
        uiState = uiState,
        weightShortLabel = weightShortLabel,
      )

      AnimatedContent(
        modifier = Modifier.fillMaxWidth(),
        targetState = uiState.result,
        transitionSpec = { (fadeIn() togetherWith fadeOut()) using SizeTransform(false) },
        label = "Body mass value visibility",
      ) { targetState ->
        if (targetState.isEqualTo(KBigDecimal.ZERO)) return@AnimatedContent

        BodyMassResult(
          value = targetState,
          range = uiState.normalWeightRange,
          rangeSuffix = weightShortLabel,
          formatterSymbols = uiState.formatterSymbols,
        )
      }

      var showHelpDialog by rememberSaveable { mutableStateOf(false) }
      OutlinedButton(
        onClick = { showHelpDialog = true },
        shapes = buttonShapes(),
        contentPadding = ButtonDefaults.SmallContentPadding,
        modifier = Modifier.heightIn(min = ButtonDefaults.MinHeight),
      ) {
        Text(
          text = stringResource(Res.string.common_help),
          style = ButtonDefaults.textStyleFor(ButtonDefaults.MinHeight),
        )
      }
      if (showHelpDialog) {
        AlertDialog(
          modifier = Modifier.dialogBorder(),
          containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
          tonalElevation = 0.dp,
          titleContentColor = MaterialTheme.colorScheme.onSurface,
          textContentColor = MaterialTheme.colorScheme.onSurface,
          title = {
            HeaderTitle(
              stringResource(Res.string.body_mass_title),
              short = stringResource(Res.string.body_mass_title_short),
            )
          },
          text = { Text(stringResource(Res.string.body_mass_help)) },
          confirmButton = {
            TextButton(onClick = { showHelpDialog = false }, shapes = ButtonDefaults.shapes()) {
              Text(stringResource(Res.string.common_close))
            }
          },
          onDismissRequest = { showHelpDialog = false },
        )
      }
    }
  }
}

@Composable
private fun BodyMassInputBox(modifier: Modifier, uiState: BodyMassUIState.Ready, weightShortLabel: String) {
  TextFieldBox(modifier = modifier) {
    Crossfade(targetState = uiState.isMetric, label = "Measurement system change") { isMetric ->
      if (isMetric) {
        TextFieldRow {
          BodyMassTextField(
            modifier = Modifier.fillMaxWidth(),
            state = uiState.mainHeight,
            label =
              "${stringResource(Res.string.body_mass_height)}, ${stringResource(Res.string.unit_centimeter_short)}",
            formatterSymbols = uiState.formatterSymbols,
          )
        }
      } else {
        TextFieldRow {
          BodyMassTextField(
            modifier = Modifier.weight(1f),
            state = uiState.mainHeight,
            label =
              "${stringResource(Res.string.body_mass_height)}, ${stringResource(Res.string.unit_foot_short)}",
            formatterSymbols = uiState.formatterSymbols,
          )
          BodyMassTextField(
            modifier = Modifier.weight(1f),
            state = uiState.secondaryHeight,
            label =
              "${stringResource(Res.string.body_mass_height)}, ${stringResource(Res.string.unit_inch_short)}",
            formatterSymbols = uiState.formatterSymbols,
          )
        }
      }
    }

    TextFieldRow {
      BodyMassTextField(
        modifier = Modifier.fillMaxWidth(),
        state = uiState.weight,
        label = "${stringResource(Res.string.body_mass_weight)}, $weightShortLabel",
        formatterSymbols = uiState.formatterSymbols,
        imeAction = ImeAction.Done,
      )
    }
  }
}

@Composable
private fun BodyMassInputModeSelector(
  modifier: Modifier,
  updateIsMetric: (Boolean) -> Unit,
  isMetric: Boolean,
) {
  SegmentRow(
    labels = listOf(stringResource(Res.string.body_mass_metric), stringResource(Res.string.body_mass_imperial)),
    selected = if (isMetric) 0 else 1,
    onSelect = { updateIsMetric(it == 0) },
    modifier = modifier,
    colors = segmentColors(),
  )
}

@Preview
@Composable
private fun PreviewBodyMassScreen() {
  BodyMassScreen(
    uiState =
      BodyMassUIState.Ready(
        isMetric = false,
        mainHeight = remember { TextFieldState() },
        secondaryHeight = remember { TextFieldState() },
        weight = remember { TextFieldState() },
        normalWeightRange = KBigDecimal(30.0) to KBigDecimal(50.0),
        result = KBigDecimal(18.5),
        formatterSymbols = FormatterSymbols(Token.SPACE, Token.PERIOD, false),
      ),
    updateIsMetric = {},
    openDrawer = {},
  )
}
