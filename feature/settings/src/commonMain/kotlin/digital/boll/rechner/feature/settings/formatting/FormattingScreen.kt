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

package digital.boll.rechner.feature.settings.formatting

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.common.KBigDecimal
import digital.boll.rechner.core.common.MAX_PRECISION
import digital.boll.rechner.core.common.Token
import digital.boll.rechner.core.common.collectAsStateWithLifecycleKMP
import digital.boll.rechner.core.common.toFormattedString
import digital.boll.rechner.core.data.region.TaxRateSource
import digital.boll.rechner.core.data.region.countryName
import digital.boll.rechner.core.designsystem.icons.symbols.Architecture
import digital.boll.rechner.core.designsystem.icons.symbols.Payments
import digital.boll.rechner.core.designsystem.icons.symbols.Percent
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.designsystem.icons.symbols._123
import digital.boll.rechner.core.designsystem.theme.NumberTypography
import digital.boll.rechner.core.ui.ChoiceDialog
import digital.boll.rechner.core.ui.EmptyScreen
import digital.boll.rechner.core.ui.NavigateUpButton
import digital.boll.rechner.core.ui.PagedIsland
import digital.boll.rechner.core.ui.textfield.formatExpression
import digital.boll.rechner.feature.settings.components.ClassicSlider
import digital.boll.rechner.feature.settings.components.SearchPage
import digital.boll.rechner.feature.settings.components.SettingsChoice
import digital.boll.rechner.feature.settings.components.SettingsGroup
import digital.boll.rechner.feature.settings.components.SettingsHint
import digital.boll.rechner.feature.settings.components.SettingsPage
import digital.boll.rechner.feature.settings.components.SettingsToggle
import digital.boll.rechner.feature.settings.components.SliderItem
import kotlin.math.ceil
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.common_comma
import rechner.core.common.generated.resources.percent_tax_rate
import rechner.core.common.generated.resources.region_auto_value
import rechner.core.common.generated.resources.region_no_country
import rechner.core.common.generated.resources.region_own_summary
import rechner.core.common.generated.resources.region_tax_auto_summary
import rechner.core.common.generated.resources.region_tax_unknown
import rechner.core.common.generated.resources.settings_auto
import rechner.core.common.generated.resources.settings_currency
import rechner.core.common.generated.resources.settings_decimal_only_space
import rechner.core.common.generated.resources.settings_decimal_separator
import rechner.core.common.generated.resources.settings_indian_numbering_system
import rechner.core.common.generated.resources.settings_page_numbers
import rechner.core.common.generated.resources.settings_period
import rechner.core.common.generated.resources.settings_precision
import rechner.core.common.generated.resources.settings_precision_scope
import rechner.core.common.generated.resources.settings_precision_support
import rechner.core.common.generated.resources.settings_region
import rechner.core.common.generated.resources.settings_space
import rechner.core.common.generated.resources.settings_thousands_separator

@Composable
fun FormattingRoute(navigateUpAction: () -> Unit) {
  val viewModel: FormattingViewModel = koinViewModel()
  when (val uiState = viewModel.uiState.collectAsStateWithLifecycleKMP().value) {
    null -> EmptyScreen()
    else ->
      FormattingScreen(
        navigateUpAction = navigateUpAction,
        uiState = uiState,
        onPrecisionChange = viewModel::updatePrecision,
        updateFormatterSymbols = viewModel::updateFormatterSymbols,
        taxRateUpdate = viewModel.taxRateUpdate.collectAsStateWithLifecycleKMP().value,
        onCurrencyChange = viewModel::updateCurrency,
        onTaxRateChange = viewModel::updateTaxRate,
        onUpdateTaxRates = viewModel::updateTaxRates,
        onTaxRateDialogClosed = viewModel::resetTaxRateUpdate,
      )
  }
}

private enum class Choice(val code: String) {
  GROUPING("GROUPING"),
  DECIMAL("DECIMAL"),
  CURRENCY("CURRENCY"),
  TAX_RATE("TAX_RATE"),
}

private val choiceSaver = Saver<Choice?, String>(
  save = { it?.code },
  restore = { code -> Choice.entries.firstOrNull { it.code == code } },
)

@Composable
fun FormattingScreen(
  navigateUpAction: () -> Unit,
  uiState: FormattingUIState,
  onPrecisionChange: (Int) -> Unit,
  updateFormatterSymbols: (groupingSeparator: String, decimalSeparator: String, indianGrouping: Boolean) -> Unit,
  taxRateUpdate: TaxRateUpdate,
  onCurrencyChange: (String) -> Unit,
  onTaxRateChange: (String) -> Unit,
  onUpdateTaxRates: () -> Unit,
  onTaxRateDialogClosed: () -> Unit,
) {
  var open by rememberSaveable(stateSaver = choiceSaver) { mutableStateOf<Choice?>(null) }
  var scale by rememberSaveable(uiState.precision) { mutableIntStateOf(uiState.precision) }
  val symbols = uiState.formatterSymbols
  val precisionText = scale.toString()

  val space = stringResource(Res.string.settings_space)
  val period = stringResource(Res.string.settings_period)
  val comma = stringResource(Res.string.common_comma)
  val groupingOptions = listOf(Token.SPACE to space, Token.PERIOD to period, Token.COMMA to comma)
  val decimalOptions = listOf(Token.PERIOD to period, Token.COMMA to comma)
  fun label(options: List<Pair<*, String>>, value: Any) = options.firstOrNull { it.first == value }?.second.orEmpty()

  SettingsPage(
    title = stringResource(Res.string.settings_page_numbers),
    navigationIcon = { NavigateUpButton(navigateUpAction) },
    searchPage = SearchPage.NUMBERS,
  ) {
    PreviewBox(
      modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 8.dp),
      scale = scale,
      formatterSymbols = symbols,
    )
    SettingsGroup {
      SliderItem(
        Symbols.Architecture,
        stringResource(Res.string.settings_precision),
        precisionText,
        summary = stringResource(Res.string.settings_precision_support),
      ) {
        ClassicSlider(
          value = scale.toFloat(),
          onValueChange = { scale = it.roundToInt() },
          onValueChangeFinished = { onPrecisionChange(scale) },
          valueRange = 0f..MAX_PRECISION.toFloat(),
          marks = listOf(0f, 0.25f, 0.5f, 0.75f, 1f),
          steps = MAX_PRECISION - 1,
          modifier = Modifier.padding(top = 4.dp),
        )
      }
    }
    SettingsHint(stringResource(Res.string.settings_precision_scope))
    SettingsGroup {
      SettingsChoice(
        Symbols._123,
        stringResource(Res.string.settings_thousands_separator),
        label(groupingOptions, symbols.groupingSeparator),
      ) {
        open = Choice.GROUPING
      }
      val canChooseDecimalSeparator = symbols.groupingSeparator == Token.SPACE
      SettingsChoice(
        Symbols._123,
        stringResource(Res.string.settings_decimal_separator),
        if (canChooseDecimalSeparator) label(decimalOptions, symbols.decimalSeparator)
        else stringResource(Res.string.settings_decimal_only_space),
        enabled = canChooseDecimalSeparator,
      ) {
        open = Choice.DECIMAL
      }
      SettingsToggle(
        Symbols._123,
        stringResource(Res.string.settings_indian_numbering_system),
        null,
        symbols.indianGrouping,
        onChange = { updateFormatterSymbols(symbols.groupingSeparator, symbols.decimalSeparator, it) },
      )
    }
    val region = uiState.region
    SettingsGroup(stringResource(Res.string.settings_region)) {
      SettingsChoice(
        Symbols.Payments,
        stringResource(Res.string.settings_currency),
        if (region.currency.isEmpty()) {
          val auto = region.autoCurrency?.let { currencyLabel(it) }
          if (auto != null) stringResource(Res.string.region_auto_value, auto)
          else stringResource(Res.string.settings_auto)
        } else {
          currencyLabel(region.currency) ?: region.currency.uppercase()
        },
      ) {
        open = Choice.CURRENCY
      }
      val tax = region.taxRate
      val rate = tax.rate
      SettingsChoice(
        Symbols.Percent,
        stringResource(Res.string.percent_tax_rate),
        when {
          rate == null && region.country.isEmpty() -> stringResource(Res.string.region_no_country)
          rate == null -> stringResource(Res.string.region_tax_unknown, countryName(region.country))
          tax.source == TaxRateSource.OWN ->
            stringResource(Res.string.region_own_summary, rateText(rate, symbols))
          else ->
            stringResource(
              Res.string.region_tax_auto_summary,
              rateText(rate, symbols),
              countryName(region.country),
            )
        },
      ) {
        open = Choice.TAX_RATE
      }
    }
  }

  when (open) {
    Choice.GROUPING ->
      ChoiceDialog(
        title = stringResource(Res.string.settings_thousands_separator),
        options = groupingOptions,
        selected = symbols.groupingSeparator,
        onSelect = { groupingSeparator ->
          val decimalSeparator =
            when (groupingSeparator) {
              Token.PERIOD -> Token.COMMA
              Token.COMMA -> Token.PERIOD
              else -> symbols.decimalSeparator
            }
          updateFormatterSymbols(groupingSeparator, decimalSeparator, symbols.indianGrouping)
        },
        onDismiss = { open = null },
      )
    Choice.DECIMAL ->
      ChoiceDialog(
        title = stringResource(Res.string.settings_decimal_separator),
        options = decimalOptions,
        selected = symbols.decimalSeparator,
        onSelect = { updateFormatterSymbols(Token.SPACE, it, symbols.indianGrouping) },
        onDismiss = { open = null },
      )
    Choice.CURRENCY ->
      CurrencyDialog(
        selected = uiState.region.currency,
        autoCurrency = uiState.region.autoCurrency,
        onSelect = onCurrencyChange,
        onDismiss = { open = null },
      )
    Choice.TAX_RATE ->
      TaxRateDialog(
        region = uiState.region,
        symbols = symbols,
        update = taxRateUpdate,
        onUpdate = onUpdateTaxRates,
        onConfirm = onTaxRateChange,
        onDismiss = {
          open = null
          onTaxRateDialogClosed()
        },
      )
    null -> Unit
  }
}

@Composable
private fun PreviewBox(
  modifier: Modifier,
  scale: Int,
  formatterSymbols: FormatterSymbols,
) {
  PagedIsland(modifier = modifier, pageCount = 2) { currentPage ->
    val preview =
      remember(currentPage, scale, formatterSymbols) {
        val decimalString =
          if (currentPage == 0) "123456.${"7890123456".repeat(ceil(scale.toDouble() / 10.0).toInt())}"
          else "0.${"1".padStart(scale, '0')}"

        try {
          KBigDecimal(decimalString)
            .toFormattedString(scale)
            .formatExpression(formatterSymbols)
        } catch (_: Exception) {
          ""
        }
      }

    Text(
      text = preview,
      style = NumberTypography.displayMedium,
      maxLines = 1,
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      textAlign = TextAlign.End,
      color = MaterialTheme.colorScheme.onSecondaryContainer,
    )
  }
}
