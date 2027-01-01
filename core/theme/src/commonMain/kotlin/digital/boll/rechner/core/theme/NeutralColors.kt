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

package digital.boll.rechner.core.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

fun ColorScheme.neutral(dark: Boolean, black: Boolean = false): ColorScheme =
  when {
    !dark ->
      copy(
        background = Color(0xFFF3F3F3),
        onBackground = Color(0xFF1B1B1B),
        surface = Color(0xFFF3F3F3),
        onSurface = Color(0xFF1B1B1B),
        surfaceVariant = Color(0xFFE8E8E8),
        onSurfaceVariant = Color(0xFF5E5E5E),
        surfaceTint = primary,
        inverseSurface = Color(0xFF303030),
        inverseOnSurface = Color(0xFFF1F1F1),
        outline = Color(0xFF7A7A7A),
        outlineVariant = Color(0xFFE5E5E5),
        surfaceBright = Color(0xFFFBFBFB),
        surfaceDim = Color(0xFFDADADA),
        surfaceContainerLowest = Color(0xFFFBFBFB),
        surfaceContainerLow = Color(0xFFF7F7F7),
        surfaceContainer = Color(0xFFF3F3F3),
        surfaceContainerHigh = Color(0xFFEEEEEE),
        surfaceContainerHighest = Color(0xFFE8E8E8),
      )
    black ->
      copy(
        background = Color.Black,
        onBackground = Color(0xFFE6E6EB),
        surface = Color.Black,
        onSurface = Color(0xFFE6E6EB),
        surfaceVariant = Color(0xFF303137),
        onSurfaceVariant = Color(0xFFC6C6D0),
        surfaceTint = primary,
        inverseSurface = Color(0xFFE3E2E8),
        inverseOnSurface = Color(0xFF2F3036),
        outline = Color(0xFF8F909A),
        outlineVariant = Color(0xFF2E2D32),
        surfaceBright = Color(0xFF28272B),
        surfaceDim = Color.Black,
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = Color(0xFF0A0A0B),
        surfaceContainer = Color(0xFF0F0F11),
        surfaceContainerHigh = Color(0xFF1D1C21),
        surfaceContainerHighest = Color(0xFF28272B),
      )
    else ->
      copy(
        background = Color(0xFF121318),
        onBackground = Color(0xFFE3E2E8),
        surface = Color(0xFF121318),
        onSurface = Color(0xFFE3E2E8),
        surfaceVariant = Color(0xFF45464F),
        onSurfaceVariant = Color(0xFFC6C6D0),
        surfaceTint = primary,
        inverseSurface = Color(0xFFE3E2E8),
        inverseOnSurface = Color(0xFF2F3036),
        outline = Color(0xFF8F909A),
        outlineVariant = Color(0xFF45464F),
        surfaceBright = Color(0xFF38393F),
        surfaceDim = Color(0xFF121318),
        surfaceContainerLowest = Color(0xFF0D0E13),
        surfaceContainerLow = Color(0xFF1A1B20),
        surfaceContainer = Color(0xFF1E1F25),
        surfaceContainerHigh = Color(0xFF292A2F),
        surfaceContainerHighest = Color(0xFF33343A),
      )
  }
