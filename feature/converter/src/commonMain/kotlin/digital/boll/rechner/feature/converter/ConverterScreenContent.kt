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

package digital.boll.rechner.feature.converter

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.common.ClearKeyLabel
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.common.KBigDecimal
import digital.boll.rechner.core.common.KeypadLayout
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.common.isEqualTo
import digital.boll.rechner.core.common.isExpression
import digital.boll.rechner.core.data.converter.ConverterResult
import digital.boll.rechner.core.data.converter.CurrencyRateUpdateState
import digital.boll.rechner.core.data.converter.UnitID
import digital.boll.rechner.core.designsystem.LocalLocale
import digital.boll.rechner.core.designsystem.icons.symbols.SwapHoriz
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.designsystem.shapes.Sizes
import digital.boll.rechner.core.model.converter.UnitGroup
import digital.boll.rechner.core.model.converter.unit.NormalUnit
import digital.boll.rechner.core.ui.ColumnWithConstraints
import digital.boll.rechner.core.ui.Labelled
import digital.boll.rechner.core.ui.PortraitLandscape
import digital.boll.rechner.core.ui.datetime.formatDateWeekDayMonthYear
import digital.boll.rechner.core.ui.rowSubtitle
import digital.boll.rechner.core.ui.textfield.ExpressionTextField
import digital.boll.rechner.core.ui.textfield.NumberBaseTextField
import digital.boll.rechner.core.ui.textfield.SimpleTextField
import digital.boll.rechner.core.ui.textfield.addBracket
import digital.boll.rechner.core.ui.textfield.addTokens
import digital.boll.rechner.core.ui.textfield.deleteTokens
import digital.boll.rechner.feature.converter.components.BitRepresentation
import digital.boll.rechner.feature.converter.components.DefaultKeyboard
import digital.boll.rechner.feature.converter.components.NumberBaseKeyboard
import digital.boll.rechner.feature.converter.components.UnitSelectionButton
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.calculator_divide_by_zero_error
import rechner.core.common.generated.resources.common_error
import rechner.core.common.generated.resources.common_loading
import rechner.core.common.generated.resources.converter_swap_units_description
import rechner.core.common.generated.resources.unit_attosecond_short
import rechner.core.common.generated.resources.unit_day_short
import rechner.core.common.generated.resources.unit_foot_short
import rechner.core.common.generated.resources.unit_hour_short
import rechner.core.common.generated.resources.unit_inch_short
import rechner.core.common.generated.resources.unit_meter
import rechner.core.common.generated.resources.unit_meter_short
import rechner.core.common.generated.resources.unit_microsecond_short
import rechner.core.common.generated.resources.unit_millisecond_short
import rechner.core.common.generated.resources.unit_minute_short
import rechner.core.common.generated.resources.unit_nanosecond_short
import rechner.core.common.generated.resources.unit_ounce_short
import rechner.core.common.generated.resources.unit_pound_short
import rechner.core.common.generated.resources.unit_second_short

@Composable
internal fun ConverterDefault(
  modifier: Modifier,
  uiState: ConverterUIState.Default,
  navigateToLeftScreen: (unitFromId: String, group: UnitGroup) -> Unit,
  swapUnits: (String, String) -> Unit,
  navigateToRightScreen:
    (
      unitFromId: String, unitToId: String, group: UnitGroup, mainInput: String, secondaryInput: String,
    ) -> Unit,
  convert: () -> Unit,
) {
  var focusedOnMainInput by rememberSaveable { mutableStateOf(true) }
  val connection by connectivityState()

  LaunchedEffect(connection) {
    if (
      connection is ConnectionState.Available &&
        uiState.result is ConverterResult.Error &&
        uiState.unitFrom.group == UnitGroup.CURRENCY
    )
      delay(RETRY_CURRENCY_UPDATE_DEBOUNCE_MS)
    convert()
  }

  PortraitLandscape(
    modifier = modifier.fillMaxSize(),
    displayContent = { contentModifier ->
      ColumnWithConstraints(modifier = contentModifier) { boxWithConstraintsScope ->
        val textFieldModifier = Modifier.fillMaxWidth().weight(2f)

        CurrencyUpdateStatusBar(
          modifier = Modifier.align(Alignment.CenterHorizontally),
          currencyRateUpdateState = uiState.currencyRateUpdateState,
          unitFromGroup = uiState.unitFrom.group,
        )

        when (uiState.unitFrom.id) {
          UnitID.foot ->
            DoubleUnitInput(
              modifier = textFieldModifier,
              mainInput = uiState.mainInput,
              secondaryInput = uiState.secondaryInput,
              mainInputShortName = stringResource(Res.string.unit_foot_short),
              secondaryInputShortName = stringResource(Res.string.unit_inch_short),
              onFocusedOnMainInputChanged = { focusedOnMainInput = it },
              formatterSymbols = uiState.formatterSymbols,
            )
          UnitID.pound ->
            DoubleUnitInput(
              modifier = textFieldModifier,
              mainInput = uiState.mainInput,
              secondaryInput = uiState.secondaryInput,
              mainInputShortName = stringResource(Res.string.unit_pound_short),
              secondaryInputShortName = stringResource(Res.string.unit_ounce_short),
              onFocusedOnMainInputChanged = { focusedOnMainInput = it },
              formatterSymbols = uiState.formatterSymbols,
            )
          else ->
            SingleUnitInput(
              modifier = textFieldModifier,
              input = uiState.mainInput,
              shortName = stringResource(uiState.unitFrom.shortName),
              result = uiState.result,
              scale = uiState.scale,
              formatterSymbols = uiState.formatterSymbols,
            )
        }

        Column(textFieldModifier) {
          ConverterResultTextField(
            modifier = Modifier.fillMaxWidth().weight(1f),
            result = uiState.result,
            scale = uiState.scale,
            formatterSymbols = uiState.formatterSymbols,
          )
          AnimatedUnitShortName(stringResource(uiState.unitTo.shortName))
        }

        Spacer(modifier = Modifier.height(boxWithConstraintsScope.maxHeight * SPACER_HEIGHT_FACTOR))

        UnitSelectionButtons(
          modifier = Modifier.fillMaxWidth(),
          unitFromLabel = stringResource(uiState.unitFrom.displayName),
          unitToLabel = stringResource(uiState.unitTo.displayName),
          swapUnits = { swapUnits(uiState.unitTo.id, uiState.unitFrom.id) },
          navigateToLeftScreen = {
            navigateToLeftScreen(uiState.unitFrom.id, uiState.unitFrom.group)
          },
          navigateToRightScreen = {
            navigateToRightScreen(
              uiState.unitFrom.id,
              uiState.unitTo.id,
              uiState.unitFrom.group,
              uiState.mainInput.text.toString(),
              uiState.secondaryInput.text.toString(),
            )
          },
        )
      }
    },
    keypadContent = { keypadModifier ->
      DefaultKeyboard(
        modifier = keypadModifier,
        onAddTokenClick = {
          if (focusedOnMainInput) uiState.mainInput.addTokens(it) else uiState.secondaryInput.addTokens(it)
        },
        onClearClick = {
          uiState.mainInput.clearText()
          uiState.secondaryInput.clearText()
        },
        onDeleteClick = {
          if (focusedOnMainInput) uiState.mainInput.deleteTokens() else uiState.secondaryInput.deleteTokens()
        },
        onBracketsClick = {
          if (focusedOnMainInput) uiState.mainInput.addBracket() else uiState.secondaryInput.addBracket()
        },
        decimalSeparator = uiState.formatterSymbols.decimalSeparator,
        keypadLayout = uiState.keypadLayout,
        clearKeyLabel = uiState.clearKeyLabel,
      )
    },
  )
}

@Composable
internal fun NumberBase(
  modifier: Modifier,
  uiState: ConverterUIState.NumberBase,
  navigateToLeftScreen: (unitFromId: String, group: UnitGroup) -> Unit,
  swapUnits: (String, String) -> Unit,
  navigateToRightScreen:
    (unitFromId: String, unitToId: String, group: UnitGroup, mainInput: String, secondaryInput: String) -> Unit,
) {
  PortraitLandscape(
    modifier = modifier.fillMaxSize(),
    displayContent = { contentModifier ->
      ColumnWithConstraints(modifier = contentModifier) {
        val textFieldModifier = Modifier.weight(2f)

        NumberBaseTextField(
          modifier = textFieldModifier,
          minRatio = 0.7f,
          placeholder = Token.Digit.DIGIT_0,
          state = uiState.input,
          textColor = converterTextFieldColor,
        )
        AnimatedUnitShortName(stringResource(uiState.unitFrom.shortName))

        ConverterResultTextField(modifier = textFieldModifier, result = uiState.result)
        AnimatedUnitShortName(stringResource(uiState.unitTo.shortName))

        Spacer(modifier = Modifier.height(it.maxHeight * SPACER_HEIGHT_FACTOR))

        UnitSelectionButtons(
          modifier = Modifier.fillMaxWidth(),
          unitFromLabel = stringResource(uiState.unitFrom.displayName),
          unitToLabel = stringResource(uiState.unitTo.displayName),
          swapUnits = { swapUnits(uiState.unitTo.id, uiState.unitFrom.id) },
          navigateToLeftScreen = {
            navigateToLeftScreen(uiState.unitFrom.id, uiState.unitFrom.group)
          },
          navigateToRightScreen = {
            navigateToRightScreen(
              uiState.unitFrom.id,
              uiState.unitTo.id,
              uiState.unitFrom.group,
              uiState.input.text.toString(),
              // No secondary measurement is needed for number-base conversion.
              "",
            )
          },
        )

        BitRepresentation(
          modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
          value = uiState.input.text.toString(),
          radix = uiState.unitFrom.factor.intValueExact(),
        )
      }
    },
    keypadContent = { keypadModifier ->
      NumberBaseKeyboard(
        modifier = keypadModifier,
        onAddTokenClick = { uiState.input.addTokens(it) },
        onDeleteClick = { uiState.input.deleteTokens() },
        onClearClick = { uiState.input.clearText() },
      )
    },
  )
}

@Composable
private fun CalculationResultTextField(
  modifier: Modifier,
  mainInput: CharSequence,
  result: ConverterResult,
  scale: Int,
  formatterSymbols: FormatterSymbols,
) {
  val showCalculation =
    remember(mainInput, result) {
      if (mainInput.toString().isExpression() && result is ConverterResult.Default) {
        return@remember !result.calculation.isEqualTo(KBigDecimal.ZERO)
      }
      false
    }

  AnimatedVisibility(
    visible = showCalculation,
    modifier = modifier,
    enter = expandVertically(clip = false),
    exit = shrinkVertically(clip = false),
  ) {
    val calculationTextField =
      remember(result, scale) {
        val text =
          if (result is ConverterResult.Default) {
            result.calculation.toResultText(scale)
          } else {
            ""
          }
        TextFieldState(text)
      }
    ExpressionTextField(
      modifier = Modifier,
      state = calculationTextField,
      minRatio = 0.7f,
      textColor = converterTextFieldColor.copy(alpha = 0.6f),
      formatterSymbols = formatterSymbols,
      readOnly = true,
    )
  }
}

@Composable
private fun SingleUnitInput(
  modifier: Modifier,
  input: TextFieldState,
  shortName: String,
  result: ConverterResult,
  scale: Int,
  formatterSymbols: FormatterSymbols,
) {
  Column(modifier = modifier) {
    ExpressionTextField(
      modifier = Modifier.fillMaxWidth().weight(2f),
      textColor = converterTextFieldColor,
      state = input,
      minRatio = 0.7f,
      formatterSymbols = formatterSymbols,
      placeholder = Token.Digit.DIGIT_0,
    )
    CalculationResultTextField(
      modifier = Modifier.fillMaxWidth().weight(1f),
      mainInput = input.text,
      result = result,
      scale = scale,
      formatterSymbols = formatterSymbols,
    )
    AnimatedUnitShortName(shortName)
  }
}

@Composable
private fun DoubleUnitInput(
  modifier: Modifier,
  mainInput: TextFieldState,
  secondaryInput: TextFieldState,
  mainInputShortName: String,
  secondaryInputShortName: String,
  onFocusedOnMainInputChanged: (Boolean) -> Unit,
  formatterSymbols: FormatterSymbols,
) {
  Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
      ExpressionTextField(
        modifier = Modifier.fillMaxWidth().weight(1f),
        textColor = converterTextFieldColor,
        state = mainInput,
        minRatio = 0.7f,
        formatterSymbols = formatterSymbols,
        placeholder = Token.Digit.DIGIT_0,
      )
      AnimatedUnitShortName(mainInputShortName)
    }

    VerticalDivider()

    Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
      ExpressionTextField(
        modifier =
          Modifier.fillMaxWidth().weight(1f).onFocusEvent { state ->
            onFocusedOnMainInputChanged(!state.hasFocus)
          },
        state = secondaryInput,
        textColor = converterTextFieldColor,
        minRatio = 0.7f,
        formatterSymbols = formatterSymbols,
        placeholder = Token.Digit.DIGIT_0,
      )
      AnimatedUnitShortName(secondaryInputShortName)
    }
  }
}

@Composable
private fun CurrencyUpdateStatusBar(
  modifier: Modifier,
  currencyRateUpdateState: CurrencyRateUpdateState,
  unitFromGroup: UnitGroup,
) {
  val locale = Locale(LocalLocale.current)
  val lastUpdate by
    remember(currencyRateUpdateState, unitFromGroup, locale) {
      derivedStateOf {
        if (
          unitFromGroup == UnitGroup.CURRENCY &&
            currencyRateUpdateState is CurrencyRateUpdateState.Ready
        ) {
          currencyRateUpdateState.date.formatDateWeekDayMonthYear(locale)
        } else {
          null
        }
      }
    }

  AnimatedVisibility(
    visible = lastUpdate != null,
    enter = expandVertically() + fadeIn(),
    exit = shrinkVertically() + fadeOut(),
  ) {
    Text(
      modifier =
        modifier
          .clip(MaterialTheme.shapes.medium)
          .background(MaterialTheme.colorScheme.inverseOnSurface)
          .fillMaxWidth(),
      text = lastUpdate.orEmpty(),
      minLines = 1,
      color = rowSubtitle(),
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun ConverterResultTextField(
  modifier: Modifier,
  result: ConverterResult,
  scale: Int = 0,
  formatterSymbols: FormatterSymbols = FormatterSymbols(Token.SPACE, Token.PERIOD, false),
) {
  when (result) {
    is ConverterResult.Default -> {
      val state =
        remember(result, scale) {
          TextFieldState(result.value.toResultText(scale))
        }
      ExpressionTextField(
        modifier = modifier,
        state = state,
        textColor = converterTextFieldColor,
        minRatio = 0.7f,
        minTextSize = resultMinTextSize,
        formatterSymbols = formatterSymbols,
        readOnly = true,
      )
    }
    is ConverterResult.NumberBase -> {
      val state = remember(result) { TextFieldState(result.value.uppercase()) }
      NumberBaseTextField(
        modifier = modifier,
        textColor = converterTextFieldColor,
        state = state,
        minRatio = 0.7f,
        minTextSize = resultMinTextSize,
        readOnly = true,
      )
    }
    is ConverterResult.Time -> {
      val dayLabel = stringResource(Res.string.unit_day_short)
      val hourLabel = stringResource(Res.string.unit_hour_short)
      val minuteLabel = stringResource(Res.string.unit_minute_short)
      val secondLabel = stringResource(Res.string.unit_second_short)
      val millisecondLabel = stringResource(Res.string.unit_millisecond_short)
      val microsecondLabel = stringResource(Res.string.unit_microsecond_short)
      val nanosecondLabel = stringResource(Res.string.unit_nanosecond_short)
      val attosecondLabel = stringResource(Res.string.unit_attosecond_short)
      val state =
        remember(result, formatterSymbols) {
          TextFieldState(
            result.format(
              formatterSymbols = formatterSymbols,
              dayLabel = dayLabel,
              hourLabel = hourLabel,
              minuteLabel = minuteLabel,
              secondLabel = secondLabel,
              millisecondLabel = millisecondLabel,
              microsecondLabel = microsecondLabel,
              nanosecondLabel = nanosecondLabel,
              attosecondLabel = attosecondLabel,
            )
          )
        }
      SimpleTextField(
        modifier = modifier,
        textColor = converterTextFieldColor,
        state = state,
        minRatio = 0.7f,
        minTextSize = resultMinTextSize,
        readOnly = true,
      )
    }
    is ConverterResult.FootInch -> {
      val footLabel = stringResource(Res.string.unit_foot_short)
      val inchLabel = stringResource(Res.string.unit_inch_short)
      val state =
        remember(result, scale, formatterSymbols) {
          TextFieldState(
            result.format(
              footLabel = footLabel,
              inchLabel = inchLabel,
              scale = scale,
              formatterSymbols = formatterSymbols,
            )
          )
        }
      SimpleTextField(
        modifier = modifier,
        textColor = converterTextFieldColor,
        state = state,
        minRatio = 0.7f,
        minTextSize = resultMinTextSize,
        readOnly = true,
      )
    }
    is ConverterResult.PoundOunce -> {
      val poundLabel = stringResource(Res.string.unit_pound_short)
      val ounceLabel = stringResource(Res.string.unit_ounce_short)
      val state =
        remember(result, scale, formatterSymbols) {
          TextFieldState(
            result.format(
              poundLabel = poundLabel,
              ounceLabel = ounceLabel,
              scale = scale,
              formatterSymbols = formatterSymbols,
            )
          )
        }
      SimpleTextField(
        modifier = modifier,
        textColor = converterTextFieldColor,
        state = state,
        minRatio = 0.7f,
        minTextSize = resultMinTextSize,
        readOnly = true,
      )
    }
    ConverterResult.Empty -> Spacer(modifier)
    is ConverterResult.Loading -> {
      val showLoading by produceState(false) {
        delay(RESULT_LOADING_DELAY_MS)
        value = true
      }
      if (showLoading) {
        SimpleTextField(
          modifier = modifier,
          state = TextFieldState(stringResource(Res.string.common_loading)),
          textColor = converterTextFieldColor,
          minRatio = 0.7f,
          readOnly = true,
        )
      } else {
        Spacer(modifier)
      }
    }
    is ConverterResult.Error.DivideByZeroError ->
      SimpleTextField(
        modifier = modifier,
        state = TextFieldState(stringResource(Res.string.calculator_divide_by_zero_error)),
        minRatio = 0.4f,
        readOnly = true,
        textColor = MaterialTheme.colorScheme.error,
      )
    is ConverterResult.Error.CurrencyError ->
      SimpleTextField(
        modifier = modifier,
        state = TextFieldState(stringResource(Res.string.common_error)),
        minRatio = 0.7f,
        readOnly = true,
        textColor = MaterialTheme.colorScheme.error,
      )
  }
}

@Composable
private fun AnimatedUnitShortName(label: String = stringResource(Res.string.common_loading)) {
  AnimatedContent(
    modifier = Modifier.fillMaxWidth(),
    targetState = label,
    transitionSpec = {
      // Enter animation
      (expandHorizontally(clip = false, expandFrom = Alignment.Start) + fadeIn() togetherWith
        fadeOut()) using SizeTransform(clip = false)
    },
    label = "Animated short name from",
  ) { value ->
    Text(text = value, style = MaterialTheme.typography.bodyMedium.copy(textAlign = TextAlign.End))
  }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun UnitSelectionButtons(
  modifier: Modifier,
  unitFromLabel: String,
  unitToLabel: String,
  swapUnits: () -> Unit,
  navigateToLeftScreen: () -> Unit,
  navigateToRightScreen: () -> Unit,
) {
  var swapped by remember { mutableStateOf(false) }
  val swapButtonRotation: Float by
    animateFloatAsState(
      targetValue = if (swapped) 0f else 180f,
      animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
      label = "Swap button rotation",
    )

  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(Sizes.small),
  ) {
    UnitSelectionButton(
      modifier = Modifier.weight(1f),
      label = unitFromLabel,
      onClick = navigateToLeftScreen,
    )
    val swap = stringResource(Res.string.converter_swap_units_description)
    Labelled(swap) {
      IconButton(
        onClick = {
          swapUnits()
          swapped = !swapped
        },
        shapes = IconButtonDefaults.shapes(),
        modifier =
          Modifier.size(
            IconButtonDefaults.smallContainerSize(IconButtonDefaults.IconButtonWidthOption.Uniform)
          ),
      ) {
        Icon(
          modifier = Modifier.rotate(swapButtonRotation).size(IconButtonDefaults.mediumIconSize),
          imageVector = Symbols.SwapHoriz,
          contentDescription = swap,
        )
      }
    }
    UnitSelectionButton(
      modifier = Modifier.weight(1f),
      label = unitToLabel,
      onClick = navigateToRightScreen,
    )
  }
}

private val converterTextFieldColor: Color
  @Composable get() = MaterialTheme.colorScheme.onSurface

@Preview
@Composable
private fun PreviewCurrencyUpdateStatusBar() {
  CurrencyUpdateStatusBar(
    modifier = Modifier,
    currencyRateUpdateState = CurrencyRateUpdateState.Ready(LocalDate(2024, 3, 4)),
    unitFromGroup = UnitGroup.CURRENCY,
  )
}

@Composable
@Preview
private fun PreviewConverterDefault() {
  ConverterDefault(
    modifier = Modifier.background(MaterialTheme.colorScheme.background),
    convert = {},
    uiState =
      ConverterUIState.Default(
        mainInput = TextFieldState("123"),
        secondaryInput = TextFieldState("456"),
        scale = 3,
        keypadLayout = KeypadLayout.Default,
        unitFrom =
          NormalUnit(
            UnitID.meter,
            KBigDecimal("1000000000000000000"),
            UnitGroup.LENGTH,
            Res.string.unit_meter,
            Res.string.unit_meter_short,
          ),
        unitTo =
          NormalUnit(
            UnitID.meter,
            KBigDecimal("1000000000000000000"),
            UnitGroup.LENGTH,
            Res.string.unit_meter,
            Res.string.unit_meter_short,
          ),
        clearKeyLabel = ClearKeyLabel.Default,
        formatterSymbols = FormatterSymbols(Token.SPACE, Token.PERIOD, false),
        currencyRateUpdateState = CurrencyRateUpdateState.Nothing,
        result = ConverterResult.Default(KBigDecimal.ZERO, KBigDecimal.ZERO),
      ),
    navigateToRightScreen = { _, _, _, _, _ -> },
    navigateToLeftScreen = { _, _ -> },
    swapUnits = { _, _ -> },
  )
}

private val resultMinTextSize = 20.dp
private const val SPACER_HEIGHT_FACTOR = 0.03f
private const val RESULT_LOADING_DELAY_MS = 300L
private const val RETRY_CURRENCY_UPDATE_DEBOUNCE_MS = 1_000L
