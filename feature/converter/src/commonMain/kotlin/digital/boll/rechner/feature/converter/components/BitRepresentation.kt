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

package digital.boll.rechner.feature.converter.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.common.KBigInteger
import digital.boll.rechner.core.ui.FilterChip
import digital.boll.rechner.core.ui.PlainSheetNavigationBar
import digital.boll.rechner.core.ui.rowSubtitle
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.number_base_bits_even
import rechner.core.common.generated.resources.number_base_bits_length
import rechner.core.common.generated.resources.number_base_bits_no
import rechner.core.common.generated.resources.number_base_bits_odd
import rechner.core.common.generated.resources.number_base_bits_overflow
import rechner.core.common.generated.resources.number_base_bits_parity
import rechner.core.common.generated.resources.number_base_bits_power_of_two
import rechner.core.common.generated.resources.number_base_bits_set
import rechner.core.common.generated.resources.number_base_bits_signed
import rechner.core.common.generated.resources.number_base_bits_title
import rechner.core.common.generated.resources.number_base_bits_width

internal val bitWidths = listOf(8, 16, 32, 64)

/**
 * @property bits The lowest [width] bits, most significant first.
 * @property signed Two's complement value in [width] bits, null if the value does not fit.
 */
internal data class BitInfo(
  val width: Int,
  val bits: String,
  val signed: String?,
  val bitLength: Int,
  val powerOfTwoExponent: Int?,
  val isEven: Boolean,
  val setBits: Int,
)

internal fun bitInfo(value: String, radix: Int, width: Int): BitInfo? {
  val number = runCatching { KBigInteger(value.trim().ifEmpty { "0" }, radix) }.getOrNull()
  val binary = number?.toString(2) ?: return null
  if (binary.startsWith("-")) return null

  val bits = binary.padStart(width, '0').takeLast(width)
  val signed =
    when {
      binary.length > width -> null
      binary.length == width && binary.first() == '1' ->
        (number - KBigInteger("2").pow(width)).toString()
      else -> number.toString()
    }
  val isPowerOfTwo = binary.first() == '1' && binary.drop(1).all { it == '0' }

  return BitInfo(
    width = width,
    bits = bits,
    signed = signed,
    bitLength = binary.length,
    powerOfTwoExponent = if (isPowerOfTwo) binary.length - 1 else null,
    isEven = binary.last() == '0',
    setBits = bits.count { it == '1' },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BitRepresentation(modifier: Modifier, value: String, radix: Int) {
  var width by rememberSaveable { mutableStateOf<Int?>(null) }
  val info = remember(value, radix, width) { width?.let { bitInfo(value, radix, it) } }

  Column(modifier = modifier) {
    Text(
      text = stringResource(Res.string.number_base_bits_title),
      style = MaterialTheme.typography.labelLarge,
      color = rowSubtitle(),
    )
    WidthChips(width) { width = it }
  }

  if (info != null) {
    ModalBottomSheet(
      onDismissRequest = { width = null },
      sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
      ),
      containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
      contentColor = MaterialTheme.colorScheme.onSurface,
      tonalElevation = 0.dp,
    ) {
      PlainSheetNavigationBar()
      Column(
        modifier = Modifier.padding(horizontal = 24.dp).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = stringResource(Res.string.number_base_bits_title),
          style = MaterialTheme.typography.titleLarge,
        )
        WidthChips(width) { picked -> if (picked != null) width = picked }
        BitDetails(info)
      }
    }
  }
}

@Composable
private fun WidthChips(width: Int?, onPick: (Int?) -> Unit) {
  FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    bitWidths.forEach { option ->
      FilterChip(
        isSelected = option == width,
        onClick = { onPick(if (option == width) null else option) },
        label = stringResource(Res.string.number_base_bits_width, option),
      )
    }
  }
}

@Composable
private fun BitDetails(info: BitInfo) {
  val noLabel = stringResource(Res.string.number_base_bits_no)
  val rows =
    listOf(
      stringResource(Res.string.number_base_bits_signed, info.width) to
        (info.signed?.replace('-', '−') ?: stringResource(Res.string.number_base_bits_overflow)),
      stringResource(Res.string.number_base_bits_length) to info.bitLength.toString(),
      stringResource(Res.string.number_base_bits_power_of_two) to
        (info.powerOfTwoExponent?.let { "2^$it" } ?: noLabel),
      stringResource(Res.string.number_base_bits_parity) to
        stringResource(
          if (info.isEven) Res.string.number_base_bits_even else Res.string.number_base_bits_odd
        ),
      stringResource(Res.string.number_base_bits_set) to "${info.setBits} / ${info.width}",
    )

  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    rows.forEach { (label, value) ->
      Row(modifier = Modifier.fillMaxWidth()) {
        Text(
          text = label,
          style = MaterialTheme.typography.bodyMedium,
          color = rowSubtitle(),
          modifier = Modifier.weight(1f),
        )
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
      }
    }
    BitGrid(info, modifier = Modifier.padding(top = 6.dp))
  }
}

@Composable
private fun BitGrid(info: BitInfo, modifier: Modifier) {
  val setColor = MaterialTheme.colorScheme.primary
  val unsetColor = MaterialTheme.colorScheme.onSurfaceVariant
  Column(modifier = modifier) {
    info.bits.chunked(16).forEachIndexed { lineIndex, line ->
      val high = info.width - 1 - lineIndex * 16
      val low = high - line.length + 1
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "$high–$low".padStart(5),
          style = MaterialTheme.typography.labelSmall,
          fontFamily = FontFamily.Monospace,
          color = unsetColor,
          modifier = Modifier.padding(end = 8.dp),
        )
        Text(
          text =
            buildAnnotatedString {
              line.forEachIndexed { index, bit ->
                if (index > 0 && index % 4 == 0) append(' ')
                withStyle(SpanStyle(color = if (bit == '1') setColor else unsetColor)) {
                  append(bit)
                }
              }
            },
          style = MaterialTheme.typography.bodyMedium,
          fontFamily = FontFamily.Monospace,
        )
      }
    }
  }
}
