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

package digital.boll.rechner.feature.settings

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import digital.boll.rechner.core.designsystem.icons.symbols.Info
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.ui.Labelled
import digital.boll.rechner.core.ui.openAppInfo
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.app_info
import rechner.core.common.generated.resources.app_info_open_failed

@Composable
internal actual fun AppInfoButton() {
  val context = LocalContext.current
  val info = stringResource(Res.string.app_info)
  val errorMessage = stringResource(Res.string.app_info_open_failed)
  Labelled(info) {
    IconButton(
      onClick = { context.openAppInfo(errorMessage) },
      shapes = IconButtonDefaults.shapes(),
    ) {
      Icon(Symbols.Info, info)
    }
  }
}
