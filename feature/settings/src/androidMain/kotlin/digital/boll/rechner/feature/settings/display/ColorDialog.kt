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

package digital.boll.rechner.feature.settings.display

import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.designsystem.icons.symbols.Palette
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.designsystem.icons.symbols.Tune
import digital.boll.rechner.core.ui.ChoiceFrame
import digital.boll.rechner.core.ui.LabelledIconButton
import digital.boll.rechner.core.ui.LocalChoiceSheet
import digital.boll.rechner.core.ui.SecondaryText
import digital.boll.rechner.feature.settings.components.ClassicSlider
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.accent_page_titles_check
import rechner.core.common.generated.resources.accent_page_titles_text
import rechner.core.common.generated.resources.color_field
import rechner.core.common.generated.resources.color_hex
import rechner.core.common.generated.resources.color_hex_wrong
import rechner.core.common.generated.resources.color_palette
import rechner.core.common.generated.resources.color_recent
import rechner.core.common.generated.resources.color_shade
import rechner.core.common.generated.resources.common_ok

class ColorNote(val text: String, val blocks: Boolean = false)

class ColorOpacity(val wrongHex: String, val label: (percent: Int) -> String)

fun opaque(argb: Int): Int = argb or (0xFF shl 24)

private fun Int.withAlphaOf(other: Int) = this and 0xFFFFFF or (other and (0xFF shl 24))

internal fun hexOf(argb: Int, opacity: Boolean) = if (opacity) "%08X".format(argb) else "%06X".format(argb and 0xFFFFFF)

internal fun TextFieldValue.filteredHex(opacity: Boolean, previous: TextFieldValue): TextFieldValue {
  val replacingAll = previous.selection.length == previous.text.length
  val prefix = when {
    !replacingAll -> 0
    text.startsWith("0x", ignoreCase = true) -> 2
    text.startsWith('#') -> 1
    else -> 0
  }
  val skipAlpha = replacingAll && !opacity && text.length == prefix + 8 &&
    text.drop(prefix).all { it in '0'..'9' || it.uppercaseChar() in 'A'..'F' }
  val offset = if (skipAlpha) prefix + 2 else prefix
  fun digits(end: Int) = text.asSequence().take(end).drop(offset)
    .filter { it in '0'..'9' || it.uppercaseChar() in 'A'..'F' }
    .take(if (opacity) 8 else 6).joinToString("").uppercase()
  val code = digits(text.length)
  if (code.length == text.length) return copy(text = code)
  return TextFieldValue(code, TextRange(digits(selection.start).length, digits(selection.end).length))
}

internal fun parseHex(text: String): Int? = when (text.length) {
  6 -> text.toIntOrNull(16)?.let(::opaque)
  8 -> text.toLongOrNull(16)?.toInt()
  else -> null
}

@Composable
fun ColorDot(color: Color) {
  Box(Modifier.size(32.dp).background(color, CircleShape).border(1.dp, MaterialTheme.colorScheme.outline, CircleShape))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorDialog(
  title: String,
  first: Int,
  recent: List<Int>,
  startPalette: Boolean,
  onPalette: (Boolean) -> Unit,
  onRecent: (Int) -> Unit,
  onConfirm: (color: Int, check: Int?) -> Unit,
  onDismiss: () -> Unit,
  checks: List<Pair<String, Int>> = emptyList(),
  firstCheck: Int? = null,
  opacity: ColorOpacity? = null,
  onPreview: (color: Int, check: Int?) -> Unit = { _, _ -> },
  note: @Composable (color: Int, check: Int?) -> ColorNote? = { _, _ -> null },
  extra: (@Composable () -> Unit)? = null,
) {
  val start = if (opacity != null) first else opaque(first)
  val startHsv = remember { FloatArray(3).also { AndroidColor.colorToHSV(start, it) } }
  var check by rememberSaveable { mutableStateOf(firstCheck) }
  var palette by rememberSaveable { mutableStateOf(startPalette) }
  // Kept apart from the HSV values, so an untouched color comes back unchanged.
  var argb by rememberSaveable { mutableIntStateOf(start) }
  var hue by rememberSaveable { mutableFloatStateOf(startHsv[0]) }
  var saturation by rememberSaveable { mutableFloatStateOf(startHsv[1]) }
  var brightness by rememberSaveable { mutableFloatStateOf(startHsv[2]) }
  var hex by rememberSaveable(stateSaver = TextFieldValue.Saver) {
    mutableStateOf(TextFieldValue(hexOf(start, opacity != null)))
  }
  var wrong by rememberSaveable { mutableStateOf(false) }
  val hexArea = remember { BringIntoViewRequester() }
  LaunchedEffect(wrong) {
    if (wrong) {
      withFrameNanos {}
      hexArea.bringIntoView()
    }
  }
  fun fromHsv() {
    check = null
    argb = AndroidColor.HSVToColor(AndroidColor.alpha(argb), floatArrayOf(hue, saturation, brightness))
    hex = hex.copy(text = hexOf(argb, opacity != null), composition = null)
    wrong = false
  }
  fun show(color: Int) {
    argb = color
    val hsv = FloatArray(3).also { AndroidColor.colorToHSV(color, it) }
    if (hsv[1] > 0f && hsv[2] > 0f) hue = hsv[0]
    saturation = hsv[1]
    brightness = hsv[2]
    wrong = false
  }
  fun pick(color: Int, from: Int? = null) {
    show(color)
    hex = hex.copy(text = hexOf(color, opacity != null), composition = null)
    check = from
  }
  fun pickShade(color: Int) = pick(color.withAlphaOf(argb))
  fun fade(level: Float) {
    check = null
    argb = argb.withAlphaOf((level * 255).roundToInt() shl 24)
    hex = hex.copy(text = hexOf(argb, opacity != null), composition = null)
    wrong = false
  }
  fun fromHex(value: TextFieldValue) {
    val previous = hex.text
    hex = value.filteredHex(opacity != null, hex)
    if (previous != hex.text) {
      check = null
      parseHex(hex.text)?.let(::show)
    }
  }
  LaunchedEffect(argb, check) { onPreview(argb, check) }
  val remark = note(argb, check)
  val remarkArea = remember { BringIntoViewRequester() }
  val keyboardOpen = WindowInsets.isImeVisible
  LaunchedEffect(remark?.text, keyboardOpen) {
    if (remark != null && keyboardOpen) {
      withFrameNanos {}
      remarkArea.bringIntoView()
    }
  }
  val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
  ChoiceFrame(
    title, onDismiss,
    confirm = {
      TextButton(
        onClick = {
          if (check == null && parseHex(hex.text) == null) wrong = true else {
            if (check == null && opaque(argb) != opaque(start)) onRecent(opaque(argb))
            onConfirm(argb, check)
            onDismiss()
          }
        },
        enabled = remark?.blocks != true,
      ) { Text(stringResource(Res.string.common_ok)) }
    },
    keyboard = true,
    wide = landscape,
    titleAction = {
      val other = stringResource(if (palette) Res.string.color_field else Res.string.color_palette)
      LabelledIconButton(other, onClick = { palette = !palette; onPalette(palette) }) {
        Icon(if (palette) Symbols.Tune else Symbols.Palette, other, tint = MaterialTheme.colorScheme.primary)
      }
    },
  ) {
    Column(Modifier.padding(horizontal = if (LocalChoiceSheet.current) 12.dp else 0.dp)) {
      val gap = if (landscape) 4.dp else 12.dp
      val dot = if (landscape) 30.dp else 36.dp
      val checkRows: @Composable () -> Unit = {
        checks.forEachIndexed { index, (label, color) ->
          CheckRow(label, check == index) { checked -> if (checked) pick(color, index) else check = null }
        }
      }
      val pure = Color(AndroidColor.HSVToColor(floatArrayOf(hue, 1f, 1f)))
      val fieldHeight = if (!landscape) 180.dp else if (checks.size > 1 || extra != null) 96.dp else 140.dp
      val field: @Composable () -> Unit = {
        Box(
          Modifier.fillMaxWidth().padding(top = 4.dp).height(fieldHeight).clip(RoundedCornerShape(24.dp))
            .drawBehind {
              drawRect(Brush.horizontalGradient(listOf(Color.White, pure)))
              drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
              val edge = 13.dp.toPx()
              val center = Offset(
                (saturation * size.width).coerceIn(edge, size.width - edge),
                ((1 - brightness) * size.height).coerceIn(edge, size.height - edge),
              )
              drawCircle(Color.Black, 7.dp.toPx(), center, style = Stroke(1.dp.toPx()))
              drawCircle(Color.White, 6.dp.toPx(), center, style = Stroke(2.dp.toPx()))
            }
            .pointerInput(Unit) {
              fun pickAt(at: Offset) {
                saturation = (at.x / size.width).coerceIn(0f, 1f)
                brightness = 1 - (at.y / size.height).coerceIn(0f, 1f)
                fromHsv()
              }
              awaitEachGesture {
                val down = awaitFirstDown()
                down.consume()
                pickAt(down.position)
                drag(down.id) { pickAt(it.position); it.consume() }
              }
            },
        )
      }
      val slider: @Composable () -> Unit = {
        ColorBar(hue / 360f, Modifier.padding(top = gap), { hue = it * 360f; fromHsv() }) {
          drawRect(Brush.horizontalGradient(List(7) { Color(AndroidColor.HSVToColor(floatArrayOf(it * 60f % 360f, 1f, 1f))) }))
        }
      }
      val opacityBar: @Composable () -> Unit = {
        if (opacity != null) {
          val level = AndroidColor.alpha(argb) / 255f
          ColorBar(level, Modifier.padding(top = gap), ::fade) {
            drawCheckerboard()
            drawRect(Brush.horizontalGradient(listOf(Color(argb and 0xFFFFFF), Color(opaque(argb)))))
          }
          SecondaryText(opacity.label((level * 100).roundToInt()), Modifier.padding(top = 4.dp).align(Alignment.CenterHorizontally))
        }
      }
      val paletteHue = remember(argb) { nearestHue(argb) }
      val hues: @Composable () -> Unit = {
        PaletteHues.chunked(PALETTE_COLUMNS).forEachIndexed { row, part ->
          ColorDots(part.map { it[PALETTE_MAIN_SHADE] }, PaletteHues[paletteHue][PALETTE_MAIN_SHADE], dot, Modifier.padding(top = if (landscape && row > 0) 6.dp else 0.dp), ::pickShade)
        }
      }
      val shades: @Composable () -> Unit = { ColorDots(PaletteHues[paletteHue], opaque(argb), dot, onPick = ::pickShade) }
      val code: @Composable () -> Unit = {
        Row(
          Modifier.padding(top = if (landscape && palette) 4.dp else 12.dp).bringIntoViewRequester(hexArea),
          horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
              .drawBehind { if (opacity != null) drawCheckerboard() },
          ) {
            Box(Modifier.weight(1f).fillMaxHeight().background(Color(start)).clickable { pick(start, firstCheck) })
            Box(Modifier.weight(1f).fillMaxHeight().background(Color(argb)))
          }
          OutlinedTextField(
            hex, ::fromHex, Modifier.weight(1f),
            label = { Text(stringResource(Res.string.color_hex)) },
            prefix = { Text("#") },
            singleLine = true,
            isError = wrong,
            supportingText = if (wrong) ({ Text(opacity?.wrongHex ?: stringResource(Res.string.color_hex_wrong)) }) else null,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, autoCorrectEnabled = false),
          )
        }
      }
      val used: @Composable () -> Unit = {
        if (recent.isNotEmpty()) {
          SecondaryText(stringResource(Res.string.color_recent), Modifier.padding(top = 12.dp, bottom = 6.dp))
          ColorDots(recent, null, dot, onPick = ::pickShade)
        }
      }
      val hint: @Composable () -> Unit = {
        if (remark?.blocks == true) {
          Text(remark.text, Modifier.padding(top = 8.dp).bringIntoViewRequester(remarkArea), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        } else if (remark != null) {
          SecondaryText(remark.text, Modifier.padding(top = 8.dp).bringIntoViewRequester(remarkArea))
        }
      }
      if (landscape) Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        Column(Modifier.weight(1f)) {
          checkRows()
          if (palette) {
            extra?.invoke()
            code()
            hint()
            opacityBar()
          } else field()
        }
        Column(Modifier.weight(1f).padding(top = if (palette) 4.dp else 0.dp)) {
          if (palette) {
            hues()
            Spacer(Modifier.height(14.dp))
            shades()
          } else {
            extra?.invoke()
            slider()
            opacityBar()
            code()
            hint()
          }
          used()
        }
      } else {
        checkRows()
        if (palette) {
          Column(Modifier.padding(top = 4.dp).height(fieldHeight), verticalArrangement = Arrangement.SpaceBetween) {
            hues()
            SecondaryText(stringResource(Res.string.color_shade))
          }
          Box(Modifier.padding(top = gap).height(40.dp), contentAlignment = Alignment.Center) { shades() }
        } else {
          field()
          slider()
        }
        opacityBar()
        code()
        used()
        hint()
        extra?.invoke()
      }
    }
  }
}

@Composable
private fun ColorBar(value: Float, modifier: Modifier, onValue: (Float) -> Unit, draw: DrawScope.() -> Unit) {
  Box(modifier.fillMaxWidth().height(40.dp), contentAlignment = Alignment.Center) {
    Box(Modifier.fillMaxWidth().height(32.dp).clip(RoundedCornerShape(16.dp)).drawBehind(draw))
    ClassicSlider(value, onValue, {}, 0f..1f, marks = List(9) { it / 8f }, Modifier.padding(horizontal = 4.dp))
  }
}

private fun DrawScope.drawCheckerboard() {
  val side = 8.dp.toPx()
  drawRect(Color.White)
  for (row in 0..(size.height / side).toInt()) for (column in row % 2..(size.width / side).toInt() step 2) {
    drawRect(Color(0xFFCCCCCC), Offset(column * side, row * side), Size(side, side))
  }
}

@Composable
internal fun PageTitlesCheck(checked: Boolean, onChange: (Boolean) -> Unit) {
  CheckRow(
    stringResource(Res.string.accent_page_titles_check), checked,
    stringResource(Res.string.accent_page_titles_text), onChange,
  )
}

@Composable
private fun CheckRow(label: String, checked: Boolean, hint: String? = null, onChange: (Boolean) -> Unit) {
  val firstLine = with(LocalDensity.current) { LocalTextStyle.current.lineHeight.takeIf { it.isSp }?.toDp() ?: 24.dp }
  Row(
    Modifier.fillMaxWidth().toggleable(checked, role = Role.Checkbox, onValueChange = onChange)
        .heightIn(min = 38.dp).padding(vertical = 4.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Box(Modifier.heightIn(min = firstLine), contentAlignment = Alignment.Center) {
        Checkbox(checked = checked, onCheckedChange = null)
    }
    Column(Modifier.padding(start = 12.dp)) {
      Text(label)
      if (hint != null) SecondaryText(hint)
    }
  }
}
