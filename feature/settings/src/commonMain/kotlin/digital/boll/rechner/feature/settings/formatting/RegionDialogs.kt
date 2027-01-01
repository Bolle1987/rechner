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

package digital.boll.rechner.feature.settings.formatting

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.common.FormatterSymbols
import digital.boll.rechner.core.data.region.TaxRate
import digital.boll.rechner.core.data.region.TaxRateSource
import digital.boll.rechner.core.data.region.countryName
import digital.boll.rechner.core.data.region.formatDay
import digital.boll.rechner.core.data.region.ownCurrencyOptions
import digital.boll.rechner.core.designsystem.icons.symbols.Cached
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.ui.ButtonShape
import digital.boll.rechner.core.ui.ChoiceFrame
import digital.boll.rechner.core.ui.ChoiceList
import digital.boll.rechner.core.ui.ChoiceNote
import digital.boll.rechner.core.ui.ChoiceOption
import digital.boll.rechner.core.ui.LocalChoiceSheet
import digital.boll.rechner.core.ui.choiceDetailText
import digital.boll.rechner.core.ui.showOnOpen
import digital.boll.rechner.core.ui.showWholeWhenFocused
import digital.boll.rechner.core.ui.textfield.DecimalSeparatorInputTransformation
import digital.boll.rechner.core.ui.textfield.OutlinedDecimalTextField
import digital.boll.rechner.core.ui.textfield.toPlainDecimalOrNull
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.common_ok
import rechner.core.common.generated.resources.common_search_text_field_placeholder
import rechner.core.common.generated.resources.percent_tax_rate
import rechner.core.common.generated.resources.region_no_country
import rechner.core.common.generated.resources.region_no_online_source
import rechner.core.common.generated.resources.region_own_value
import rechner.core.common.generated.resources.region_rate
import rechner.core.common.generated.resources.region_source_app
import rechner.core.common.generated.resources.region_source_eu
import rechner.core.common.generated.resources.region_tax_field
import rechner.core.common.generated.resources.region_tax_unknown
import rechner.core.common.generated.resources.region_update_done
import rechner.core.common.generated.resources.region_update_failed
import rechner.core.common.generated.resources.region_update_hint
import rechner.core.common.generated.resources.region_update_now
import rechner.core.common.generated.resources.region_update_running
import rechner.core.common.generated.resources.settings_auto
import rechner.core.common.generated.resources.settings_currency

@Composable
internal fun currencyLabel(id: String): String? {
  val unit = ownCurrencyOptions.firstOrNull { it.id == id } ?: return null
  return "${stringResource(unit.displayName)} (${id.uppercase()})"
}

@Composable
private fun currencyLabels(): Map<String, String> =
  ownCurrencyOptions.associate { it.id to "${stringResource(it.displayName)} (${it.id.uppercase()})" }

@Composable
internal fun rateText(rate: String, symbols: FormatterSymbols): String =
  stringResource(Res.string.region_rate, rate.replace(".", symbols.decimalSeparator))

@Composable
internal fun sourceText(rate: TaxRate): String? {
  val day = rate.dateMs?.let(::formatDay) ?: return null
  return when (rate.source) {
    TaxRateSource.EU -> stringResource(Res.string.region_source_eu, day)
    TaxRateSource.APP -> stringResource(Res.string.region_source_app, day)
    else -> null
  }
}

@Composable
internal fun CurrencyDialog(
  selected: String,
  autoCurrency: String?,
  onSelect: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  CurrencyPicker(currencyLabels(), selected, autoCurrency, onSelect, onDismiss)
}

@Composable
private fun CurrencyPicker(
  labels: Map<String, String>,
  selected: String,
  autoCurrency: String?,
  onSelect: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val sorted = remember(labels) { labels.entries.sortedBy { it.value.lowercase() } }
  val field = rememberTextFieldState()
  val query = field.text.toString().trim()
  val matches = remember(sorted, query) {
    if (query.isEmpty()) sorted else sorted.filter { it.value.contains(query, ignoreCase = true) }
  }
  val firstCurrency = if (query.isEmpty()) 1 else 0
  val selectedIndex = if (selected.isEmpty() && query.isEmpty()) 0
    else matches.indexOfFirst { it.key == selected }.let { if (it < 0) -1 else firstCurrency + it }
  ChoiceFrame(
    stringResource(Res.string.settings_currency),
    onDismiss,
    keyboard = true,
    fixedTitle = true,
    scrollContent = false,
  ) {
    fun pick(id: String) {
      onSelect(id)
      onDismiss()
    }
    OutlinedTextField(
      state = field,
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = if (LocalChoiceSheet.current) 4.dp else 0.dp)
          .padding(bottom = 8.dp)
          .showWholeWhenFocused(),
      placeholder = { Text(stringResource(Res.string.common_search_text_field_placeholder)) },
      lineLimits = TextFieldLineLimits.SingleLine,
    )
    key(query) {
      ChoiceList(
        count = firstCurrency + matches.size,
        selectedIndex = if (query.isEmpty()) selectedIndex else 0,
        key = { index -> if (index < firstCurrency) index else matches[index - firstCurrency].key },
      ) { index ->
        when {
          index < firstCurrency -> ChoiceOption(selected.isEmpty(), { pick("") }) {
            Text(stringResource(Res.string.settings_auto))
            autoCurrency?.let { labels[it] }?.let { Described(it) }
          }
          else -> {
            val (id, label) = matches[index - firstCurrency]
            ChoiceOption(id == selected, { pick(id) }) { Text(label) }
          }
        }
      }
    }
  }
}

/** Only "OK" takes the choice; rates from "Update now" are kept at once. */
@Composable
internal fun TaxRateDialog(
  region: RegionUIState,
  symbols: FormatterSymbols,
  update: TaxRateUpdate,
  onUpdate: () -> Unit,
  onConfirm: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  var automatic by rememberSaveable { mutableStateOf(region.ownTaxRate.isEmpty()) }
  val start = region.ownTaxRate.ifEmpty { region.autoTaxRate.rate.orEmpty() }
  val own: TextFieldState = rememberTextFieldState(start.replace(".", symbols.decimalSeparator))
  val ownValue = own.text.toPlainDecimalOrNull()?.takeIf { (it.toDoubleOrNull() ?: -1.0) in 0.0..100.0 }
  ChoiceFrame(
    stringResource(Res.string.percent_tax_rate),
    onDismiss,
    keyboard = true,
    confirm = {
      TextButton(
        onClick = {
          onConfirm(if (automatic) "" else ownValue.orEmpty())
          onDismiss()
        },
        enabled = automatic || ownValue != null,
      ) {
        Text(stringResource(Res.string.common_ok))
      }
    },
  ) {
    val auto = region.autoTaxRate
    val autoRate = auto.rate
    val country = countryName(region.country)
    ChoiceOption(automatic, { automatic = true }) {
      Text(stringResource(Res.string.settings_auto))
      when {
        region.country.isEmpty() -> Described(stringResource(Res.string.region_no_country))
        autoRate == null -> Described(stringResource(Res.string.region_tax_unknown, country))
        else -> {
          Described("$country: ${rateText(autoRate, symbols)}")
          sourceText(auto)?.let { Described(it) }
        }
      }
    }
    if (region.isEu) {
      OutlinedButton(
        onClick = onUpdate,
        enabled = update != TaxRateUpdate.Running,
        modifier =
          Modifier.padding(start = if (LocalChoiceSheet.current) 16.dp else 0.dp, top = 4.dp),
        shape = ButtonShape,
      ) {
        Icon(Symbols.Cached, null, Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(Res.string.region_update_now))
      }
      ChoiceNote(
        when (update) {
          TaxRateUpdate.Idle -> stringResource(Res.string.region_update_hint)
          TaxRateUpdate.Running -> stringResource(Res.string.region_update_running)
          is TaxRateUpdate.Done -> stringResource(Res.string.region_update_done, update.countries)
          TaxRateUpdate.Failed -> stringResource(Res.string.region_update_failed)
        },
        top = 4.dp,
        bottom = 8.dp,
      )
    } else if (auto.source == TaxRateSource.APP) {
      ChoiceNote(stringResource(Res.string.region_no_online_source), top = 4.dp, bottom = 8.dp)
    }
    ChoiceOption(!automatic, { automatic = false }) { Text(stringResource(Res.string.region_own_value)) }
    if (!automatic) {
      OutlinedDecimalTextField(
        modifier =
          Modifier.fillMaxWidth()
            .padding(horizontal = if (LocalChoiceSheet.current) 16.dp else 0.dp)
            .padding(top = 8.dp)
            .showOnOpen()
            .showWholeWhenFocused(),
        state = own,
        label = { Text(stringResource(Res.string.region_tax_field)) },
        inputTransformation =
          remember(symbols) { DecimalSeparatorInputTransformation(symbols.decimalSeparator) },
        outputTransformation = null,
        imeAction = ImeAction.Done,
      )
    }
  }
}

@Composable
private fun Described(text: String) {
  Text(
    text,
    style = MaterialTheme.typography.bodyMedium,
    color = choiceDetailText(),
  )
}
