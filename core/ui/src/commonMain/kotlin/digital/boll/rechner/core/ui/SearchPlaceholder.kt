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

package digital.boll.rechner.core.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.common_no_results

@Composable
fun SearchPlaceholder(
  modifier: Modifier = Modifier,
  onButtonClick: () -> Unit,
  supportText: String,
  buttonLabel: String,
  header: (@Composable () -> Unit)? = null,
  scrollState: ScrollState = rememberScrollState(),
) {
  Column(modifier.fillMaxWidth().verticalScroll(scrollState)) {
    header?.invoke()
    SearchMessage(onButtonClick, supportText, buttonLabel)
  }
}

@Composable
private fun SearchMessage(onButtonClick: () -> Unit, supportText: String, buttonLabel: String) {
  Column(
    modifier = Modifier.fillMaxWidth().padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    EmptyIcon()
    Text(
      text = stringResource(Res.string.common_no_results),
      textAlign = TextAlign.Center,
      style = MaterialTheme.typography.bodyLarge,
    )
    Text(
      text = supportText,
      textAlign = TextAlign.Center,
      style = MaterialTheme.typography.bodySmall,
    )
    OutlinedButton(
      onClick = onButtonClick,
      shapes = buttonShapes(),
      contentPadding = ButtonDefaults.SmallContentPadding,
      modifier = Modifier.heightIn(min = ButtonDefaults.MinHeight),
    ) {
      Text(text = buttonLabel, style = ButtonDefaults.textStyleFor(ButtonDefaults.MinHeight))
    }
  }
}
