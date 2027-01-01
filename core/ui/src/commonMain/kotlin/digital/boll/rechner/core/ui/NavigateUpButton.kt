/*
 * Unitto is a calculator for Android
 * Copyright (c) 2022-2025 Elshan Agaev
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

import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import digital.boll.rechner.core.designsystem.icons.symbols.ArrowBack
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.common_back

/**
 * Button that is used in Top bars
 *
 * @param onClick Action to be called when button is clicked.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NavigateUpButton(onClick: () -> Unit) {
  val label = stringResource(Res.string.common_back)
  Labelled(label) {
    IconButton(
      onClick = onClick,
      shapes = IconButtonDefaults.shapes(),
      modifier =
        Modifier.size(
          IconButtonDefaults.smallContainerSize(IconButtonDefaults.IconButtonWidthOption.Uniform)
        ),
    ) {
      Icon(
        imageVector = Symbols.ArrowBack,
        contentDescription = label,
        modifier = Modifier.size(IconButtonDefaults.mediumIconSize),
      )
    }
  }
}
