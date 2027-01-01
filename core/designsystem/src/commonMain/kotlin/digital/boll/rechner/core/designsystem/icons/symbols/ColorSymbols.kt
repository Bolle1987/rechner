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

package digital.boll.rechner.core.designsystem.icons.symbols

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

// Google Material Icons (Apache-2.0): https://github.com/google/material-design-icons
val Symbols.FormatColorText: ImageVector by lazy {
  symbol(
    "FormatColorText",
    "M2,20h20v4H2v-4zM5.49,17h2.42l1.27,-3.58h5.65L16.09,17h2.42L13.25,3h-2.5L5.49,17z" +
      "M9.91,11.39l2.03,-5.79h0.12l2.03,5.79H9.91z",
  )
}

val Symbols.FormatColorFill: ImageVector by lazy {
  symbol(
    "FormatColorFill",
    "M16.56,8.94L7.62,0 6.21,1.41l2.38,2.38 -5.15,5.15c-0.59,0.59 -0.59,1.54 " +
      "0,2.12l5.5,5.5c0.29,0.29 0.68,0.44 1.06,0.44s0.77,-0.15 1.06,-0.44l5.5,-5.5c0.59,-0.58 " +
      "0.59,-1.53 0,-2.12zM5.21,10L10,5.21 14.79,10H5.21zM19,11.5s-2,2.17 -2,3.5c0,1.1 0.9,2 " +
      "2,2s2,-0.9 2,-2c0,-1.33 -2,-3.5 -2,-3.5zM2,20h20v4H2v-4z",
  )
}

val Symbols.Subtitles: ImageVector by lazy {
  symbol(
    "Subtitles",
    "M20,4H4c-1.1,0 -2,0.9 -2,2v12c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2V6c0,-1.1 -0.9,-2 " +
      "-2,-2zM20,18H4V6h16v12zM6,10h2v2H6zM6,14h8v2H6zM16,14h2v2h-2zM10,10h8v2h-8z",
  )
}

val Symbols.Save: ImageVector by lazy {
  symbol(
    "Save",
    "M17,3H5c-1.11,0 -2,0.9 -2,2v14c0,1.1 0.89,2 2,2h14c1.1,0 2,-0.9 " +
      "2,-2V7l-4,-4zM19,19H5V5h11.17L19,7.83V19zM12,12c-1.66,0 -3,1.34 -3,3s1.34,3 3,3 3,-1.34 3,-3 " +
      "-1.34,-3 -3,-3zM6,6h9v4H6z",
  )
}

val Symbols.Tune: ImageVector by lazy {
  symbol(
    "Tune",
    "M3,17v2h6v-2H3zM3,5v2h10V5H3zM13,21v-2h8v-2h-8v-2h-2v6h2zM7,9v2H3v2h4v2h2V9H7z" +
      "M21,13v-2H11v2h10zM15,9h2V7h4V5h-4V3h-2v6z",
  )
}

val Symbols.Upload: ImageVector by lazy {
  symbol(
    "Upload",
    "M9,16h6v-6h4l-7,-7l-7,7h4v6zM12,5.83L14.17,8L13,8v6h-2L11,8L9.83,8L12,5.83zM5,18h14" +
      "v2L5,20z",
  )
}

val Symbols.FileOpen: ImageVector by lazy {
  symbol(
    "FileOpen",
    "M15,22H6c-1.1,0,-2,-0.9,-2,-2V4c0,-1.1,0.9,-2,2,-2h8l6,6v6h-2V9h-5V4H6v16h9V22z" +
      "M19,21.66l0,-2.24l2.95,2.95l1.41,-1.41L20.41,18h2.24v-2H17v5.66H19z",
  )
}

val Symbols.Storage: ImageVector by lazy {
  symbol(
    "Storage",
    "M2,20h20v-4L2,16v4zM4,17h2v2L4,19v-2zM2,4v4h20L22,4L2,4zM6,7L4,7L4,5h2v2zM2,14h20v-4" +
      "L2,10v4zM4,11h2v2L4,13v-2z",
  )
}

val Symbols.CleaningServices: ImageVector by lazy {
  symbol(
    "CleaningServices",
    "M16,11h-1V3c0,-1.1,-0.9,-2,-2,-2h-2C9.9,1,9,1.9,9,3v8H8c-2.76,0,-5,2.24,-5,5v7h18v-7" +
      "C21,13.24,18.76,11,16,11zM11,3h2v8h-2V3zM19,21h-2v-3c0,-0.55,-0.45,-1,-1,-1" +
      "s-1,0.45,-1,1v3h-2v-3c0,-0.55,-0.45,-1,-1,-1s-1,0.45,-1,1v3H9v-3" +
      "c0,-0.55,-0.45,-1,-1,-1s-1,0.45,-1,1v3H5v-5c0,-1.65,1.35,-3,3,-3h8c1.65,0,3,1.35,3,3" +
      "V21z",
  )
}

val Symbols.ExitToApp: ImageVector by lazy {
  symbol(
    "ExitToApp",
    "M10.09,15.59L11.5,17l5,-5l-5,-5l-1.41,1.41L12.67,11H3v2h9.67l-2.58,2.59zM19,3H5" +
      "c-1.11,0,-2,0.9,-2,2v4h2V5h14v14H5v-4H3v4c0,1.1,0.89,2,2,2h14c1.1,0,2,-0.9,2,-2V5" +
      "c0,-1.1,-0.9,-2,-2,-2z",
  )
}

val Symbols.AppShortcut: ImageVector by lazy {
  symbol(
    "AppShortcut",
    "M17,18H7V6h10v1h2V3c0,-1.1,-0.9,-2,-2,-2H7C5.9,1,5,1.9,5,3v18c0,1.1,0.9,2,2,2h10" +
      "c1.1,0,2,-0.9,2,-2v-4h-2V18zM7,3h10v1H7V3zM17,21H7v-1h10V21zM20.38,9.62l0.62,1.38" +
      "l0.62,-1.38l1.38,-0.62l-1.38,-0.62l-0.62,-1.38l-0.62,1.38l-1.38,0.62zM16,8" +
      "l-1.25,2.75l-2.75,1.25l2.75,1.25l1.25,2.75l1.25,-2.75l2.75,-1.25l-2.75,-1.25zM21,13" +
      "l-0.62,1.38l-1.38,0.62l1.38,0.62l0.62,1.38l0.62,-1.38l1.38,-0.62l-1.38,-0.62z",
  )
}

val Symbols.Star: ImageVector by lazy {
  symbol(
    "Star",
    "M22,9.24l-7.19,-0.62L12,2L9.19,8.63L2,9.24l5.46,4.73L5.82,21L12,17.27L18.18,21" +
      "l-1.63,-7.03L22,9.24zM12,15.4l-3.76,2.27l1,-4.28l-3.32,-2.88l4.38,-0.38L12,6.1" +
      "l1.71,4.04l4.38,0.38l-3.32,2.88l1,4.28L12,15.4z",
  )
}

val Symbols.Contrast: ImageVector by lazy {
  symbol(
    "Contrast",
    "M12,22c5.52,0,10,-4.48,10,-10S17.52,2,12,2S2,6.48,2,12S6.48,22,12,22zM13,4.07" +
      "c3.94,0.49,7,3.85,7,7.93s-3.05,7.44,-7,7.93V4.07z",
  )
}

val Symbols.ColorLens: ImageVector by lazy {
  symbol(
    "ColorLens",
    "M12,22C6.49,22,2,17.51,2,12S6.49,2,12,2s10,4.04,10,9c0,3.31,-2.69,6,-6,6h-1.77" +
      "c-0.28,0,-0.5,0.22,-0.5,0.5c0,0.12,0.05,0.23,0.13,0.33c0.41,0.47,0.64,1.06,0.64,1.67" +
      "c0,1.38,-1.12,2.5,-2.5,2.5zM12,4c-4.41,0,-8,3.59,-8,8s3.59,8,8,8" +
      "c0.28,0,0.5,-0.22,0.5,-0.5c0,-0.16,-0.08,-0.28,-0.14,-0.35" +
      "c-0.41,-0.46,-0.63,-1.05,-0.63,-1.65c0,-1.38,1.12,-2.5,2.5,-2.5L16,15" +
      "c2.21,0,4,-1.79,4,-4c0,-3.86,-3.59,-7,-8,-7zM6.5,11.5m-1.5,0a1.5,1.5,0,1,1,3,0" +
      "a1.5,1.5,0,1,1,-3,0M9.5,7.5m-1.5,0a1.5,1.5,0,1,1,3,0a1.5,1.5,0,1,1,-3,0M14.5,7.5" +
      "m-1.5,0a1.5,1.5,0,1,1,3,0a1.5,1.5,0,1,1,-3,0M17.5,11.5m-1.5,0a1.5,1.5,0,1,1,3,0" +
      "a1.5,1.5,0,1,1,-3,0",
  )
}

val Symbols.ViewList: ImageVector by lazy {
  symbol(
    "ViewList",
    "M3,5v14h18V5H3zM7,7v2H5V7H7zM5,13v-2h2v2H5zM5,15h2v2H5V15zM19,17H9v-2h10V17zM19,13H9" +
      "v-2h10V13zM19,9H9V7h10V9z",
  )
}

val Symbols.WebAsset: ImageVector by lazy {
  symbol(
    "WebAsset",
    "M19,4L5,4c-1.11,0,-2,0.9,-2,2v12c0,1.1,0.89,2,2,2h14c1.1,0,2,-0.9,2,-2L21,6" +
      "c0,-1.1,-0.89,-2,-2,-2zM19,18L5,18L5,8h14v10z",
  )
}

val Symbols.EmojiSymbols: ImageVector by lazy {
  symbol(
    "EmojiSymbols",
    "M3,2h8v2h-8zM6,11l2,0l0,-4l3,0l0,-2l-8,0l0,2l3,0zM12.404,20.182l7.778,-7.778" +
      "l1.414,1.414l-7.778,7.778zM14.5,14.5m-1.5,0a1.5,1.5,0,1,1,3,0a1.5,1.5,0,1,1,-3,0" +
      "M19.5,19.5m-1.5,0a1.5,1.5,0,1,1,3,0a1.5,1.5,0,1,1,-3,0M15.5,11" +
      "c1.38,0,2.5,-1.12,2.5,-2.5V4h3V2h-4v4.51C16.58,6.19,16.07,6,15.5,6" +
      "C14.12,6,13,7.12,13,8.5C13,9.88,14.12,11,15.5,11zM9.74,15.96l-1.41,1.41l-0.71,-0.71" +
      "l0.35,-0.35c0.98,-0.98,0.98,-2.56,0,-3.54c-0.49,-0.49,-1.13,-0.73,-1.77,-0.73" +
      "c-0.64,0,-1.28,0.24,-1.77,0.73c-0.98,0.98,-0.98,2.56,0,3.54l0.35,0.35l-1.06,1.06" +
      "c-0.98,0.98,-0.98,2.56,0,3.54C4.22,21.76,4.86,22,5.5,22s1.28,-0.24,1.77,-0.73" +
      "l1.06,-1.06l1.41,1.41l1.41,-1.41l-1.41,-1.41l1.41,-1.41L9.74,15.96zM5.85,14.2" +
      "c0.12,-0.12,0.26,-0.15,0.35,-0.15s0.23,0.03,0.35,0.15c0.19,0.2,0.19,0.51,0,0.71" +
      "l-0.35,0.35L5.85,14.9C5.66,14.71,5.66,14.39,5.85,14.2zM5.85,19.85" +
      "C5.73,19.97,5.59,20,5.5,20s-0.23,-0.03,-0.35,-0.15c-0.19,-0.19,-0.19,-0.51,0,-0.71" +
      "l1.06,-1.06l0.71,0.71L5.85,19.85z",
  )
}

val Symbols.HorizontalRule: ImageVector by lazy {
  symbol(
    "HorizontalRule",
    "M4,11h16v2h-16z",
  )
}

val Symbols.Payments: ImageVector by lazy {
  symbol(
    "Payments",
    "M19,14V6c0,-1.1,-0.9,-2,-2,-2H3C1.9,4,1,4.9,1,6v8c0,1.1,0.9,2,2,2h14" +
      "C18.1,16,19,15.1,19,14zM17,14H3V6h14V14zM10,7c-1.66,0,-3,1.34,-3,3s1.34,3,3,3" +
      "s3,-1.34,3,-3S11.66,7,10,7zM23,7v11c0,1.1,-0.9,2,-2,2H4c0,-1,0,-0.9,0,-2h17V7" +
      "C22.1,7,22,7,23,7z",
  )
}

val Symbols.Dialpad: ImageVector by lazy {
  symbol(
    "Dialpad",
    "M12,19c-1.1,0,-2,0.9,-2,2s0.9,2,2,2s2,-0.9,2,-2s-0.9,-2,-2,-2zM6,1" +
      "c-1.1,0,-2,0.9,-2,2s0.9,2,2,2s2,-0.9,2,-2s-0.9,-2,-2,-2zM6,7c-1.1,0,-2,0.9,-2,2" +
      "s0.9,2,2,2s2,-0.9,2,-2s-0.9,-2,-2,-2zM6,13c-1.1,0,-2,0.9,-2,2s0.9,2,2,2s2,-0.9,2,-2" +
      "s-0.9,-2,-2,-2zM18,5c1.1,0,2,-0.9,2,-2s-0.9,-2,-2,-2s-2,0.9,-2,2s0.9,2,2,2zM12,13" +
      "c-1.1,0,-2,0.9,-2,2s0.9,2,2,2s2,-0.9,2,-2s-0.9,-2,-2,-2zM18,13c-1.1,0,-2,0.9,-2,2" +
      "s0.9,2,2,2s2,-0.9,2,-2s-0.9,-2,-2,-2zM18,7c-1.1,0,-2,0.9,-2,2s0.9,2,2,2s2,-0.9,2,-2" +
      "s-0.9,-2,-2,-2zM12,7c-1.1,0,-2,0.9,-2,2s0.9,2,2,2s2,-0.9,2,-2s-0.9,-2,-2,-2zM12,1" +
      "c-1.1,0,-2,0.9,-2,2s0.9,2,2,2s2,-0.9,2,-2s-0.9,-2,-2,-2z",
  )
}

private fun symbol(name: String, path: String): ImageVector =
  ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).addPath(addPathNodes(path), fill = SolidColor(Color.Black)).build()
