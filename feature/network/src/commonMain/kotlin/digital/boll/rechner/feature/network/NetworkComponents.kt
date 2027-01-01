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

package digital.boll.rechner.feature.network

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.designsystem.icons.symbols.Language
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.designsystem.shapes.Sizes
import digital.boll.rechner.core.ui.dialogBorder
import digital.boll.rechner.core.ui.ChoiceFrame
import digital.boll.rechner.core.ui.ChoiceList
import digital.boll.rechner.core.ui.ChoiceOption
import digital.boll.rechner.core.ui.ChoiceRow
import digital.boll.rechner.core.ui.LabelledIconButton
import digital.boll.rechner.core.ui.ListItemExpressiveDefaults
import digital.boll.rechner.core.ui.SyllableText
import digital.boll.rechner.core.ui.cardBackground
import digital.boll.rechner.core.ui.rowSubtitle
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.common_cancel
import rechner.core.common.generated.resources.network_prefix
import rechner.core.common.generated.resources.network_public_ip
import rechner.core.common.generated.resources.network_public_ip_consent
import rechner.core.common.generated.resources.network_public_ip_fetch

private const val IP_PROGRESS_DELAY_MS = 300L

internal data class InfoRow(val label: String, val value: AnnotatedString) {
  constructor(label: String, value: String) : this(label, AnnotatedString(value))
}

@Composable
internal fun InfoCard(
  title: String,
  rows: List<InfoRow>,
  modifier: Modifier = Modifier,
  footer: AnnotatedString? = null,
) {
  Column(
    modifier =
      modifier
        .clip(ListItemExpressiveDefaults.singleShape)
        .background(cardBackground())
        .padding(Sizes.large)
        .fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.primary,
    )
    SelectionContainer {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        rows.forEach { row ->
          Column {
            Text(
              text = row.label,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = row.value,
              style = MaterialTheme.typography.titleMedium,
              fontFamily = FontFamily.Monospace,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }
    if (footer != null) {
      Text(
        text = footer,
        style = MaterialTheme.typography.bodySmall,
        color = rowSubtitle(),
      )
    }
  }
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

@Composable
internal fun AddressField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  error: String?,
  message: String?,
  loading: Boolean,
  onPublicIpClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val support = error ?: message
  OutlinedTextField(
    modifier = modifier,
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    singleLine = true,
    isError = error != null,
    supportingText = if (support == null) null else ({ Text(support) }),
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
    textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Monospace),
    trailingIcon = {
      val showProgress = loading && produceState(false) {
        delay(IP_PROGRESS_DELAY_MS)
        this.value = true
      }.value
      if (showProgress) {
        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
      } else {
        val publicIp = stringResource(Res.string.network_public_ip)
        LabelledIconButton(publicIp, onPublicIpClick, enabled = !loading) {
          Icon(Symbols.Language, contentDescription = publicIp)
        }
      }
    },
  )
}

@Composable
internal fun PrefixPicker(
  prefix: Int,
  range: IntRange,
  onPrefixChange: (Int) -> Unit,
  entryLabel: (Int) -> String,
) {
  var open by rememberSaveable { mutableStateOf(false) }
  val title = stringResource(Res.string.network_prefix)
  ChoiceRow(title, entryLabel(prefix), onClick = { open = true })
  if (open) {
    ChoiceFrame(title, onDismiss = { open = false }, scrollContent = false) {
      ChoiceList(range.count(), prefix - range.first, key = { range.first + it }) { index ->
        val value = range.first + index
        ChoiceOption(value == prefix, {
          onPrefixChange(value)
          open = false
        }) {
          SyllableText(entryLabel(value), LocalTextStyle.current)
        }
      }
    }
  }
}

@Composable
internal fun AddressRow(content: @Composable RowScope.() -> Unit) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(Sizes.small),
    verticalAlignment = Alignment.Top,
  ) {
    content()
  }
}

@Composable
internal fun PublicIpConsentDialog(host: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
  AlertDialog(
    modifier = Modifier.dialogBorder(),
    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    tonalElevation = 0.dp,
    titleContentColor = MaterialTheme.colorScheme.onSurface,
    textContentColor = MaterialTheme.colorScheme.onSurface,
    onDismissRequest = onDismiss,
    title = { Text(stringResource(Res.string.network_public_ip)) },
    text = { Text(stringResource(Res.string.network_public_ip_consent, host)) },
    confirmButton = {
      TextButton(onClick = onConfirm) { Text(stringResource(Res.string.network_public_ip_fetch)) }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(stringResource(Res.string.common_cancel)) }
    },
  )
}
