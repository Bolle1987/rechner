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

import android.content.Context
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance

const val READABLE_CONTRAST = 4.5f

fun contrast(a: Color, b: Color): Float {
  val first = a.luminance()
  val second = b.luminance()
  return (maxOf(first, second) + 0.05f) / (minOf(first, second) + 0.05f)
}

private fun isDarkColor(color: Color) = contrast(Color.White, color) > contrast(Color.Black, color)

private fun Color.mix(other: Color, amount: Float) = other.copy(alpha = amount).compositeOver(this)

private fun Color.readableOn(surface: Color, lighten: Boolean = isDarkColor(surface)): Color {
  val target = if (lighten) Color.White else Color.Black
  val best = contrast(target, surface)
  val needed = if (best >= READABLE_CONTRAST) READABLE_CONTRAST else best * 0.75f
  return (0..50).map { mix(target, it / 50f) }.firstOrNull { contrast(it, surface) >= needed } ?: target
}

private class Surfaces(val ground: Color, val dark: Boolean = isDarkColor(ground)) {
  val bright = ground.luminance() > 0.5f
  private val lighter = if (dark) isDarkColor(ground.mix(Color.White, 0.1f)) else !bright
  val card = when {
    !dark -> ground.mix(Color.White, 0.65f)
    lighter -> ground.mix(Color.White, 0.1f)
    else -> ground.mix(Color.Black, 0.15f)
  }
  val dialog = if (bright) ground.mix(Color.Black, 0.02f) else card
  val lineBase = if (dark && lighter) card else ground
  private val hardest = when {
    dark && lighter -> card
    bright -> dialog
    else -> ground
  }

  fun readable(color: Color) = color.readableOn(hardest, dark)

  fun raised(amount: Float) = when {
    lighter -> ground.mix(Color.White, amount)
    dark -> ground.mix(Color.Black, amount * 5 / 3)
    else -> ground.mix(Color.Black, amount / 2)
  }
}

val OwnColors.dark: Boolean
  get() {
    val ground = Color(background)
    return if (textSource == ColorSource.OWN) Color(text).luminance() > ground.luminance() else isDarkColor(ground)
  }

private fun OwnColors.surfaces() = Surfaces(Color(background), dark)

fun OwnColors.shownText(): Color = if (textSource == ColorSource.OWN) Color(text) else standardText(background)

fun standardText(background: Int): Color =
  Surfaces(Color(background)).let { it.readable(if (it.dark) Color(0xFFE3E2E8) else Color(0xFF1B1B1B)) }

fun standardSubtitle(own: OwnColors): Color =
  own.surfaces().let { it.readable(if (it.dark) Color(0xFFA1A1A1) else Color(0xFF6A6A6F)) }

fun systemPrimary(context: Context, own: OwnColors): Color =
  own.surfaces().readable(neutralSystemScheme(context, own.dark).primary)

fun OwnColors.shownPrimary(context: Context): Color =
  if (primarySource == ColorSource.OWN) Color(primary) else systemPrimary(context, this)

fun OwnColors.shownSubtitle(context: Context): Color = when (subtitleSource) {
  ColorSource.STANDARD -> standardSubtitle(this)
  ColorSource.PRIMARY -> shownPrimary(context)
  ColorSource.OWN -> Color(subtitle)
}

fun ownColorScheme(context: Context, own: OwnColors): ColorScheme {
  val surfaces = own.surfaces()
  val ground = surfaces.ground
  val card = surfaces.card
  val base = neutralSystemScheme(context, surfaces.dark)
  val text = own.shownText()
  val primary = own.shownPrimary(context)
  val onPrimary = if (isDarkColor(primary)) Color.White else Color(0xFF1B1B1F)
  val ownPrimary = own.primarySource == ColorSource.OWN
  val container = if (ownPrimary) card.mix(primary, 0.35f) else base.primaryContainer
  val onContainer = if (ownPrimary) primary.mix(if (surfaces.dark) Color.White else Color.Black, 0.5f).readableOn(container) else base.onPrimaryContainer
  val error = surfaces.readable(base.error)
  return base.copy(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = container,
    onPrimaryContainer = onContainer,
    secondary = primary,
    onSecondary = onPrimary,
    secondaryContainer = container,
    onSecondaryContainer = onContainer,
    surfaceTint = primary,
    background = ground,
    onBackground = text,
    surface = ground,
    onSurface = text,
    surfaceVariant = surfaces.raised(0.2f),
    onSurfaceVariant = text.mix(card, 0.2f),
    outline = surfaces.lineBase.mix(text, 0.5f),
    outlineVariant = surfaces.lineBase.mix(text, 0.15f),
    surfaceBright = if (surfaces.dark) surfaces.raised(0.17f) else card,
    surfaceDim = if (surfaces.dark) ground else surfaces.raised(0.2f),
    surfaceContainerLowest = if (surfaces.dark) ground else card,
    surfaceContainerLow = if (surfaces.dark) surfaces.raised(0.04f) else ground.mix(Color.White, 0.3f),
    surfaceContainer = if (surfaces.dark) surfaces.raised(0.06f) else ground,
    surfaceContainerHigh = surfaces.dialog,
    surfaceContainerHighest = surfaces.raised(0.14f),
    error = error,
    onError = if (isDarkColor(error)) Color.White else Color(0xFF1B1B1F),
  )
}

private fun neutralSystemScheme(context: Context, dark: Boolean) = systemColorScheme(context, dark).neutral(dark)

private const val VISIBLE_CONTRAST = 1.1f

fun ownCalculatorScheme(context: Context, own: OwnColors): ColorScheme {
  val base = ownColorScheme(context, own)
  val ground = base.background
  val text = base.onSurface
  val raised = base.surfaceBright.takeIf { contrast(it, ground) >= VISIBLE_CONTRAST }
  fun Color.visible() =
    raised?.takeIf { contrast(this, ground) < VISIBLE_CONTRAST && contrast(text, it) >= contrast(text, this) } ?: this
  val card = base.surfaceContainerHigh.visible()
  fun worst(color: Color) = minOf(contrast(color, ground), contrast(color, card))
  val muted = base.onSurfaceVariant.takeIf { worst(it) >= minOf(READABLE_CONTRAST, worst(text)) } ?: text
  val keeps = listOf(muted, base.primary).map { it to minOf(READABLE_CONTRAST, contrast(it, ground)) }
  fun Color.readable() =
    (0..10).map { mix(ground, it / 10f) }.firstOrNull { surface -> keeps.all { (color, needed) -> contrast(color, surface) >= needed } }?.visible() ?: ground
  val operators = card.mix(base.primaryContainer, 0.5f)
  return base.copy(
    inversePrimary = base.primary.readableOn(text),
    secondaryContainer = operators,
    onSecondaryContainer = base.onPrimaryContainer.readableOn(operators),
    surfaceVariant = base.surfaceVariant.readable(),
    onSurfaceVariant = muted,
    inverseSurface = text,
    inverseOnSurface = card,
    surfaceBright = base.surfaceBright.readable(),
    surfaceContainer = ground,
    surfaceContainerHigh = card,
    surfaceContainerHighest = base.surfaceContainerHighest.readable(),
  )
}
