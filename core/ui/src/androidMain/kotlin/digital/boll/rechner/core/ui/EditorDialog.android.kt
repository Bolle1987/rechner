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

package digital.boll.rechner.core.ui

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider

internal actual fun editorDialogProperties(wide: Boolean): DialogProperties =
  DialogProperties(usePlatformDefaultWidth = !wide, decorFitsSystemWindows = false)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal actual fun keyboardGap(): Dp = if (WindowInsets.isImeVisible) 16.dp else 0.dp

@Composable
actual fun PlainSheetNavigationBar() {
  val window = (LocalView.current.parent as? DialogWindowProvider)?.window
  SideEffect { window?.isNavigationBarContrastEnforced = false }
}
