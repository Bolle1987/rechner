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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp

@Composable
fun IconMenuItem(
    text: @Composable () -> Unit,
    onClick: () -> Unit,
    leadingIcon: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val insets = WindowInsets.safeDrawing
    val sides = insets.getLeft(density, direction) + insets.getRight(density, direction)
    val available = with(density) { (LocalWindowInfo.current.containerSize.width - sides).toDp() } - 8.dp
    val limit = minOf(available.coerceAtLeast(0.dp), if (leadingIcon == null) 280.dp else 316.dp)
    val bounded = modifier.widthIn(max = limit)
    if (leadingIcon == null) {
        DropdownMenuItem(text, onClick, modifier = bounded, enabled = enabled, trailingIcon = trailingIcon)
        return
    }
    val colors = MaterialTheme.colorScheme
    val disabled = colors.onSurface.copy(alpha = 0.38f)
    val iconColor = if (enabled) colors.onSurfaceVariant else disabled
    Row(
        bounded.clickable(enabled = enabled, onClick = onClick).fillMaxWidth()
            .widthIn(min = 112.dp).heightIn(min = 48.dp).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides iconColor) {
            Box(Modifier.widthIn(min = 24.dp), contentAlignment = Alignment.Center) { leadingIcon() }
            Box(Modifier.weight(1f).padding(start = 12.dp, end = if (trailingIcon == null) 0.dp else 12.dp)) {
                CompositionLocalProvider(LocalContentColor provides if (enabled) colors.onSurface else disabled) {
                    ProvideTextStyle(MaterialTheme.typography.labelLarge, text)
                }
            }
            if (trailingIcon != null) {
                Box(Modifier.widthIn(min = 24.dp), contentAlignment = Alignment.Center) { trailingIcon() }
            }
        }
    }
}
