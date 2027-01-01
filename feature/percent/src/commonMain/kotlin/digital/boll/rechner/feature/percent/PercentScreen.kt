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

package digital.boll.rechner.feature.percent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.common.KBigDecimal
import digital.boll.rechner.core.common.KRoundingMode
import digital.boll.rechner.core.common.collectAsStateWithLifecycleKMP
import digital.boll.rechner.core.common.isLessThan
import digital.boll.rechner.core.common.toFormattedString
import digital.boll.rechner.core.designsystem.shapes.Sizes
import digital.boll.rechner.core.ui.ChoiceDialog
import digital.boll.rechner.core.ui.ChoiceRow
import digital.boll.rechner.core.ui.DrawerButton
import digital.boll.rechner.core.ui.EmptyScreen
import digital.boll.rechner.core.ui.HeaderTitle
import digital.boll.rechner.core.ui.LocalChoiceSheet
import digital.boll.rechner.core.ui.ScaffoldWithTopBar
import digital.boll.rechner.core.ui.SegmentRow
import digital.boll.rechner.core.ui.TextFieldBox
import digital.boll.rechner.core.ui.TextFieldRow
import digital.boll.rechner.core.ui.cardBackground
import digital.boll.rechner.core.ui.rowSubtitle
import digital.boll.rechner.core.ui.segmentColors
import digital.boll.rechner.core.ui.textfield.DecimalSeparatorInputTransformation
import digital.boll.rechner.core.ui.textfield.OutlinedDecimalTextField
import digital.boll.rechner.core.ui.textfield.formatExpression
import digital.boll.rechner.core.ui.textfield.toPlainDecimalOrNull
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.percent_add_subtract
import rechner.core.common.generated.resources.percent_amount
import rechner.core.common.generated.resources.percent_base_value
import rechner.core.common.generated.resources.percent_change
import rechner.core.common.generated.resources.percent_current_value
import rechner.core.common.generated.resources.percent_deduction
import rechner.core.common.generated.resources.percent_denominator
import rechner.core.common.generated.resources.percent_description_add_subtract
import rechner.core.common.generated.resources.percent_description_after_discount
import rechner.core.common.generated.resources.percent_description_base
import rechner.core.common.generated.resources.percent_description_change
import rechner.core.common.generated.resources.percent_description_discount_rate
import rechner.core.common.generated.resources.percent_description_fraction
import rechner.core.common.generated.resources.percent_description_original
import rechner.core.common.generated.resources.percent_description_original_price
import rechner.core.common.generated.resources.percent_description_rate
import rechner.core.common.generated.resources.percent_description_value
import rechner.core.common.generated.resources.percent_description_vat
import rechner.core.common.generated.resources.percent_discount
import rechner.core.common.generated.resources.percent_discount_after
import rechner.core.common.generated.resources.percent_discount_rate
import rechner.core.common.generated.resources.percent_format
import rechner.core.common.generated.resources.percent_fraction
import rechner.core.common.generated.resources.percent_gross_amount
import rechner.core.common.generated.resources.percent_increase
import rechner.core.common.generated.resources.percent_initial_value
import rechner.core.common.generated.resources.percent_less
import rechner.core.common.generated.resources.percent_mode
import rechner.core.common.generated.resources.percent_more
import rechner.core.common.generated.resources.percent_net_amount
import rechner.core.common.generated.resources.percent_new_value
import rechner.core.common.generated.resources.percent_numerator
import rechner.core.common.generated.resources.percent_old_value
import rechner.core.common.generated.resources.percent_original_price
import rechner.core.common.generated.resources.percent_original_value
import rechner.core.common.generated.resources.percent_part
import rechner.core.common.generated.resources.percent_percent
import rechner.core.common.generated.resources.percent_percentage
import rechner.core.common.generated.resources.percent_percentage_value
import rechner.core.common.generated.resources.percent_reduced_price
import rechner.core.common.generated.resources.percent_tax_rate
import rechner.core.common.generated.resources.percent_title
import rechner.core.common.generated.resources.percent_title_short
import rechner.core.common.generated.resources.percent_total
import rechner.core.common.generated.resources.percent_vat

@Composable
internal fun PercentRoute(openDrawer: () -> Unit) {
  val viewModel: PercentViewModel = koinViewModel()
  when (val uiState = viewModel.uiState.collectAsStateWithLifecycleKMP().value) {
    PercentUIState.Loading -> EmptyScreen()
    is PercentUIState.Ready ->
      CompositionLocalProvider(LocalChoiceSheet provides uiState.choiceSheet) {
        PercentScreen(
          uiState = uiState,
          updateOptions = viewModel::updateOptions,
          openDrawer = openDrawer,
        )
      }
  }
}

@Composable
private fun PercentScreen(
  uiState: PercentUIState.Ready,
  updateOptions: ((PercentOptions) -> PercentOptions) -> Unit,
  openDrawer: () -> Unit,
) {
  val options = uiState.options
  val display by
    remember(options, uiState.fields) {
      derivedStateOf { options.toInput(uiState.fields).toDisplay() }
    }

  ScaffoldWithTopBar(
    title = {
      HeaderTitle(
        stringResource(Res.string.percent_title),
        short = stringResource(Res.string.percent_title_short),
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
    ) {
      ModePicker(mode = options.mode, onModeChange = { mode -> updateOptions { it.copy(mode = mode) } })

      Text(
        text = stringResource(options.description),
        style = MaterialTheme.typography.bodyLarge,
        color = rowSubtitle(),
      )

      ModeOptions(options = options, updateOptions = updateOptions)

      val (firstField, secondField) = options.fields
      TextFieldBox(modifier = Modifier.fillMaxWidth()) {
        TextFieldRow {
          PercentTextField(
            modifier = Modifier.weight(1f),
            state = uiState.fields.getValue(firstField),
            label = fieldLabel(firstField),
            formatterSymbols = uiState.formatterSymbols,
          )
        }
        TextFieldRow {
          PercentTextField(
            modifier = Modifier.weight(1f),
            state = uiState.fields.getValue(secondField),
            label = fieldLabel(secondField),
            formatterSymbols = uiState.formatterSymbols,
            imeAction = ImeAction.Done,
          )
        }
      }

      PercentResult(display = display, formatterSymbols = uiState.formatterSymbols)
    }
  }
}

@Composable
private fun ModeOptions(
  options: PercentOptions,
  updateOptions: ((PercentOptions) -> PercentOptions) -> Unit,
) {
  val choices: List<Triple<StringResource, Boolean, (PercentOptions) -> PercentOptions>> =
    when (options.mode) {
      PercentMode.ADD_SUBTRACT ->
        listOf(
          Triple(Res.string.percent_increase, options.add) { it.copy(add = true) },
          Triple(Res.string.percent_deduction, !options.add) { it.copy(add = false) },
        )
      PercentMode.ORIGINAL ->
        listOf(
          Triple(Res.string.percent_more, options.more) { it.copy(more = true) },
          Triple(Res.string.percent_less, !options.more) { it.copy(more = false) },
        )
      PercentMode.DISCOUNT ->
        DiscountMode.entries.map { discountMode ->
          Triple(discountMode.label, options.discountMode == discountMode) {
            it.copy(discountMode = discountMode)
          }
        }
      PercentMode.VAT ->
        listOf(
          Triple(Res.string.percent_gross_amount, options.amountIsGross) {
            it.copy(amountIsGross = true)
          },
          Triple(Res.string.percent_net_amount, !options.amountIsGross) {
            it.copy(amountIsGross = false)
          },
        )
      else -> return
    }

  SegmentRow(
    labels = choices.map { stringResource(it.first) },
    selected = choices.indexOfFirst { it.second },
    onSelect = { updateOptions(choices[it].third) },
    colors = segmentColors(),
  )
}

@Composable
private fun PercentTextField(
  modifier: Modifier,
  state: TextFieldState,
  label: String,
  formatterSymbols: FormatterSymbols,
  imeAction: ImeAction = ImeAction.Next,
) {
  OutlinedDecimalTextField(
    modifier = modifier,
    state = state,
    label = { Text(label) },
    colors =
      OutlinedTextFieldDefaults.colors(
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
      ),
    inputTransformation =
      remember(formatterSymbols) {
        DecimalSeparatorInputTransformation(formatterSymbols.decimalSeparator)
      },
    outputTransformation = null,
    imeAction = imeAction,
  )
}

@Composable
private fun PercentResult(display: PercentDisplay, formatterSymbols: FormatterSymbols) {
  when (display) {
    PercentDisplay.Empty -> Unit
    is PercentDisplay.Error ->
      Text(
        text = stringResource(display.message),
        modifier =
          Modifier.clip(MaterialTheme.shapes.extraLarge)
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(Sizes.large)
            .fillMaxWidth(),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onErrorContainer,
      )
    is PercentDisplay.Result ->
      Column(
        modifier =
          Modifier.clip(MaterialTheme.shapes.extraLarge)
            .background(cardBackground())
            .padding(Sizes.large)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Sizes.small),
      ) {
        Text(
          text = formatValue(display.main, formatterSymbols),
          style = MaterialTheme.typography.displaySmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = lineLabel(display.main, formatterSymbols),
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        display.details.forEach { line ->
          Text(
            text = "${lineLabel(line, formatterSymbols)}: ${formatValue(line, formatterSymbols)}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        display.note?.let { note ->
          Text(
            text = stringResource(note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
  }
}

@Composable
private fun lineLabel(line: PercentLine, formatterSymbols: FormatterSymbols): String {
  val percent = line.labelPercent ?: return stringResource(line.label)
  return stringResource(line.label, formatPercent(percent, formatterSymbols, signed = false))
}

@Composable
private fun formatValue(line: PercentLine, formatterSymbols: FormatterSymbols): String =
  when (line.kind) {
    ValueKind.NUMBER -> line.value.formatNumber(NUMBER_SCALE, formatterSymbols)
    ValueKind.SIGNED_NUMBER ->
      line.value.signPrefix() + line.value.formatNumber(NUMBER_SCALE, formatterSymbols)
    ValueKind.PERCENT -> formatPercent(line.value, formatterSymbols, signed = false)
    ValueKind.SIGNED_PERCENT -> formatPercent(line.value, formatterSymbols, signed = true)
    ValueKind.MONEY ->
      line.value
        .setScale(MONEY_SCALE, KRoundingMode.HALF_EVEN)
        .toPlainString()
        .formatExpression(formatterSymbols)
  }

@Composable
private fun formatPercent(
  value: KBigDecimal,
  formatterSymbols: FormatterSymbols,
  signed: Boolean,
): String {
  val number = value.formatNumber(PERCENT_SCALE, formatterSymbols)
  return stringResource(
    Res.string.percent_format,
    if (signed) value.signPrefix() + number else number,
  )
}

private fun KBigDecimal.formatNumber(scale: Int, formatterSymbols: FormatterSymbols): String =
  toFormattedString(scale).formatExpression(formatterSymbols)

private fun KBigDecimal.signPrefix(): String = if (isLessThan(KBigDecimal.ZERO)) "" else "+"

private fun PercentOptions.toInput(fields: Map<PercentField, TextFieldState>): PercentInput =
  PercentInput(
    mode = mode,
    discountMode = discountMode,
    add = add,
    more = more,
    amountIsGross = amountIsGross,
    values =
      this.fields.toList().associateWith { field ->
        fields.getValue(field).text.toPlainDecimalOrNull()?.let {
          runCatching { KBigDecimal(it) }.getOrNull()
        }
      },
  )

private val PercentOptions.fields: Pair<PercentField, PercentField>
  get() =
    when (mode) {
      PercentMode.VALUE -> PercentField.VALUE_PERCENT to PercentField.VALUE_BASE
      PercentMode.BASE -> PercentField.BASE_VALUE to PercentField.BASE_PERCENT
      PercentMode.RATE -> PercentField.RATE_PART to PercentField.RATE_TOTAL
      PercentMode.CHANGE -> PercentField.CHANGE_OLD to PercentField.CHANGE_NEW
      PercentMode.ADD_SUBTRACT -> PercentField.ADD_BASE to PercentField.ADD_PERCENT
      PercentMode.ORIGINAL -> PercentField.ORIGINAL_CURRENT to PercentField.ORIGINAL_PERCENT
      PercentMode.DISCOUNT ->
        when (discountMode) {
          DiscountMode.AFTER_DISCOUNT ->
            PercentField.DISCOUNT_PRICE to PercentField.DISCOUNT_PERCENT
          DiscountMode.DISCOUNT_RATE ->
            PercentField.DISCOUNT_RATE_ORIGINAL to PercentField.DISCOUNT_RATE_REDUCED
          DiscountMode.ORIGINAL_PRICE ->
            PercentField.ORIGINAL_PRICE_REDUCED to PercentField.ORIGINAL_PRICE_PERCENT
        }
      PercentMode.VAT -> PercentField.VAT_AMOUNT to PercentField.VAT_RATE
      PercentMode.FRACTION -> PercentField.FRACTION_NUMERATOR to PercentField.FRACTION_DENOMINATOR
    }

@Composable
private fun fieldLabel(field: PercentField): String {
  val label =
    stringResource(
      when (field) {
        PercentField.VALUE_PERCENT,
        PercentField.ADD_PERCENT,
        PercentField.ORIGINAL_PERCENT -> Res.string.percent_percent
        PercentField.VALUE_BASE -> Res.string.percent_base_value
        PercentField.ADD_BASE -> Res.string.percent_initial_value
        PercentField.BASE_VALUE -> Res.string.percent_percentage_value
        PercentField.BASE_PERCENT -> Res.string.percent_percentage
        PercentField.RATE_PART -> Res.string.percent_part
        PercentField.RATE_TOTAL -> Res.string.percent_total
        PercentField.CHANGE_OLD -> Res.string.percent_old_value
        PercentField.CHANGE_NEW -> Res.string.percent_new_value
        PercentField.ORIGINAL_CURRENT -> Res.string.percent_current_value
        PercentField.DISCOUNT_PRICE,
        PercentField.DISCOUNT_RATE_ORIGINAL -> Res.string.percent_original_price
        PercentField.DISCOUNT_PERCENT,
        PercentField.ORIGINAL_PRICE_PERCENT -> Res.string.percent_discount
        PercentField.DISCOUNT_RATE_REDUCED,
        PercentField.ORIGINAL_PRICE_REDUCED -> Res.string.percent_reduced_price
        PercentField.VAT_AMOUNT -> Res.string.percent_amount
        PercentField.VAT_RATE -> Res.string.percent_tax_rate
        PercentField.FRACTION_NUMERATOR -> Res.string.percent_numerator
        PercentField.FRACTION_DENOMINATOR -> Res.string.percent_denominator
      }
    )
  return if (field.isPercent) "$label, %" else label
}

@Composable
private fun ModePicker(mode: PercentMode, onModeChange: (PercentMode) -> Unit) {
  var open by rememberSaveable { mutableStateOf(false) }
  val title = stringResource(Res.string.percent_mode)
  ChoiceRow(title, stringResource(mode.label), onClick = { open = true })
  if (open) {
    ChoiceDialog(
      title = title,
      options = PercentMode.entries.map { it to stringResource(it.label) },
      selected = mode,
      onSelect = onModeChange,
      onDismiss = { open = false },
    )
  }
}

private val PercentMode.label: StringResource
  get() =
    when (this) {
      PercentMode.VALUE -> Res.string.percent_percentage_value
      PercentMode.BASE -> Res.string.percent_base_value
      PercentMode.RATE -> Res.string.percent_percentage
      PercentMode.CHANGE -> Res.string.percent_change
      PercentMode.ADD_SUBTRACT -> Res.string.percent_add_subtract
      PercentMode.ORIGINAL -> Res.string.percent_original_value
      PercentMode.DISCOUNT -> Res.string.percent_discount
      PercentMode.VAT -> Res.string.percent_vat
      PercentMode.FRACTION -> Res.string.percent_fraction
    }

private val DiscountMode.label: StringResource
  get() =
    when (this) {
      DiscountMode.AFTER_DISCOUNT -> Res.string.percent_discount_after
      DiscountMode.DISCOUNT_RATE -> Res.string.percent_discount_rate
      DiscountMode.ORIGINAL_PRICE -> Res.string.percent_original_price
    }

private val PercentOptions.description: StringResource
  get() =
    when (mode) {
      PercentMode.VALUE -> Res.string.percent_description_value
      PercentMode.BASE -> Res.string.percent_description_base
      PercentMode.RATE -> Res.string.percent_description_rate
      PercentMode.CHANGE -> Res.string.percent_description_change
      PercentMode.ADD_SUBTRACT -> Res.string.percent_description_add_subtract
      PercentMode.ORIGINAL -> Res.string.percent_description_original
      PercentMode.DISCOUNT ->
        when (discountMode) {
          DiscountMode.AFTER_DISCOUNT -> Res.string.percent_description_after_discount
          DiscountMode.DISCOUNT_RATE -> Res.string.percent_description_discount_rate
          DiscountMode.ORIGINAL_PRICE -> Res.string.percent_description_original_price
        }
      PercentMode.VAT -> Res.string.percent_description_vat
      PercentMode.FRACTION -> Res.string.percent_description_fraction
    }

private const val NUMBER_SCALE = 6
private const val PERCENT_SCALE = 4
private const val MONEY_SCALE = 2
