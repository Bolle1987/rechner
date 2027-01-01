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

package digital.boll.rechner.feature.settings.components

import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.ui.ChoiceFrame
import digital.boll.rechner.core.ui.SecondaryText
import digital.boll.rechner.core.ui.SegmentRow
import digital.boll.rechner.core.ui.SyllableText
import digital.boll.rechner.core.ui.rememberAppIcon
import digital.boll.rechner.core.ui.secondaryText
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.zIndex
import digital.boll.rechner.core.designsystem.icons.symbols.Delete
import digital.boll.rechner.core.designsystem.icons.symbols.DragHandle
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.ui.LabelledIconButton
import digital.boll.rechner.core.ui.LocalChoiceSheet
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.reorder_down
import rechner.core.common.generated.resources.reorder_handle
import rechner.core.common.generated.resources.reorder_up


data class RowStyle(val cards: Boolean, val icons: Boolean, val main: Boolean = false)

val LocalRowStyle = staticCompositionLocalOf { RowStyle(cards = true, icons = false) }

enum class Summary {
  TEXT,
  VALUE,
  WARN,
}

@Composable
fun pageColor(cards: Boolean = LocalRowStyle.current.cards): Color {
  val colors = MaterialTheme.colorScheme
  val light = colors.background.luminance() > 0.5f
  return if (cards && light) colors.surfaceContainer else colors.background
}

@Composable
fun cardColor(): Color {
  val colors = MaterialTheme.colorScheme
  val dark = colors.background.luminance() <= 0.5f
  return if (LocalRowStyle.current.cards && dark) colors.surfaceContainerHigh
  else if (LocalRowStyle.current.cards) colors.surfaceContainerLowest
  else colors.background
}

@Composable
fun cardBorder(): Color? {
  val colors = MaterialTheme.colorScheme
  val light = colors.background.luminance() > 0.5f
  return if (LocalRowStyle.current.cards && light && pageColor() == colors.background) colors.outlineVariant
  else null
}

@Composable
fun SettingsHeader(text: String, modifier: Modifier = Modifier) {
  val style = LocalRowStyle.current
  Text(
    text,
    style = MaterialTheme.typography.titleSmall,
    color = if (style.cards) secondaryText() else MaterialTheme.colorScheme.primary,
    modifier =
      if (style.cards) modifier.padding(start = 28.dp, end = 28.dp, top = 14.dp, bottom = 6.dp)
      else modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 4.dp),
  )
}

@Composable
fun SettingsHint(text: String, modifier: Modifier = Modifier) {
  val style = LocalRowStyle.current
  Text(
    text,
    style = MaterialTheme.typography.bodySmall,
    color = secondaryText(),
    modifier = modifier.padding(horizontal = if (style.cards) 28.dp else 20.dp, vertical = 4.dp),
  )
}

internal val SettingsCardShape = RoundedCornerShape(12.dp)
internal val SettingsMargin = 12.dp
internal val SettingsGap = 8.dp
internal val SettingsPagePadding = PaddingValues(top = SettingsMargin - SettingsGap, bottom = SettingsMargin)

@Composable
fun SettingsGroup(
  header: String? = null,
  hint: String? = null,
  spot: String? = null,
  content: @Composable () -> Unit,
) {
  val style = LocalRowStyle.current
  val flash = if (spot != null) flashed(spot) else Modifier
  if (header != null) SettingsHeader(header)
  if (hint != null) SettingsHint(hint)
  if (style.cards) {
    val top = if (header != null || hint != null) 0.dp else SettingsGap
    Box(
      Modifier.padding(start = SettingsMargin, end = SettingsMargin, top = top)
        .then(flash)
        .fillMaxWidth()
        .clip(SettingsCardShape)
        .background(cardColor())
        .then(cardBorder()?.let { Modifier.border(1.dp, it, SettingsCardShape) } ?: Modifier)
    ) {
      DividedColumn(
        inset = if (style.icons) 66.dp else 16.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        content = content,
      )
    }
  } else {
    if (header == null) Spacer(Modifier.height(8.dp))
    Column(flash) { content() }
  }
}

@Composable
private fun DividedColumn(inset: Dp, color: Color, content: @Composable () -> Unit) {
  // Written while placing and read while drawing, which always follows; no state needed.
  val lines = remember { mutableListOf<Int>() }
  Layout(
    content = content,
    modifier =
      Modifier.drawBehind {
        val stroke = 1.dp.toPx()
        lines.forEach { y ->
          val end = Offset(size.width - 16.dp.toPx(), y.toFloat())
          drawLine(color, Offset(inset.toPx(), y.toFloat()), end, stroke)
        }
      },
  ) { measurables, constraints ->
    val placeables = measurables.map { it.measure(constraints.copy(minHeight = 0)) }
    fun switchInset(index: Int): Int {
      if (measurables.getOrNull(index)?.layoutId != "settingsSwitch") return 0
      val free = (placeables[index].height - 32.dp.roundToPx()) / 2
      return (20.dp.roundToPx() - free).coerceAtLeast(0)
    }
    val top = switchInset(0)
    val bottom = switchInset(placeables.lastIndex)
    layout(constraints.maxWidth, top + placeables.sumOf { it.height } + bottom) {
      lines.clear()
      var y = top
      placeables.forEachIndexed { index, placeable ->
        if (index > 0) lines += y
        placeable.placeRelative(0, y)
        y += placeable.height
      }
    }
  }
}

@Composable
fun BackupProgressDialog(
  title: String,
  message: String,
  count: String,
  percent: String,
  progress: Float,
  cancelLabel: String,
  onCancel: () -> Unit,
  modifier: Modifier = Modifier,
  cancelEnabled: Boolean = true,
) {
  CompositionLocalProvider(LocalChoiceSheet provides false) {
    ChoiceFrame(
      title = title,
      onDismiss = { if (cancelEnabled) onCancel() },
      dismissText = cancelLabel,
      dismissEnabled = cancelEnabled,
    ) {
      Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(message, style = MaterialTheme.typography.bodyMedium)
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth(), drawStopIndicator = {})
        Row(
          Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SyllableText(
            count, MaterialTheme.typography.bodyMedium, Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            percent, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
fun SettingsItem(
  icon: ImageVector?,
  title: String,
  summary: String?,
  kind: Summary = Summary.TEXT,
  summaryEnd: String? = null,
  enabled: Boolean = true,
  systemPage: Boolean = false,
  subpage: Boolean = false,
  onClick: () -> Unit,
  onLongClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
  leading: (@Composable () -> Unit)? = null,
  trailing: (@Composable RowScope.() -> Unit)? = null,
) {
  val style = LocalRowStyle.current
  val colors = MaterialTheme.colorScheme
  val dim = Modifier.alpha(if (enabled) 1f else 0.38f)
  Row(
    modifier
      .then(flashed(title))
      .fillMaxWidth()
      .combinedClickable(enabled = enabled, onClick = onClick, onLongClick = onLongClick)
      .heightIn(min = if (style.cards && !style.main) 0.dp else 56.dp)
      .padding(
        horizontal = if (style.cards) 16.dp else 20.dp,
        vertical =
          when {
            !style.cards -> 12.dp
            style.main -> 14.dp
            else -> 11.dp
          },
      ),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(if (style.cards) 14.dp else 16.dp),
  ) {
    when {
      leading != null -> leading()
      !style.icons -> Unit
      icon == null -> Box(dim) { AppIconAvatar(if (style.cards) 36.dp else 24.dp) }
      else -> Box(dim) { RowIcon(icon) }
    }
    Column(dim.weight(1f)) {
      SyllableText(title, MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
      if (!summary.isNullOrEmpty()) {
        SyllableText(
          buildAnnotatedString {
            append(summary)
            if (summaryEnd != null) withStyle(SpanStyle(color = colors.primary)) { append(summaryEnd) }
          },
          MaterialTheme.typography.bodyMedium,
          color =
            when (kind) {
              Summary.TEXT -> secondaryText()
              Summary.VALUE -> colors.primary
              Summary.WARN -> colors.error
            },
        )
      }
    }
    if (systemPage) Icon(OpenInNewIcon, null, dim.size(20.dp), tint = secondaryText())
    if (subpage) Icon(ChevronRightIcon, null, dim)
    trailing?.invoke(this)
  }
}

@Composable
fun SettingsChoice(
  icon: ImageVector?,
  title: String,
  value: String,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  onClick: () -> Unit,
) =
  SettingsItem(
    icon,
    title,
    value,
    if (enabled) Summary.VALUE else Summary.TEXT,
    enabled = enabled,
    onClick = onClick,
    modifier = modifier,
  )

@Composable
fun SettingsToggle(
  icon: ImageVector?,
  title: String,
  summary: String?,
  checked: Boolean,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  onChange: (Boolean) -> Unit,
) {
  var on by remember(checked) { mutableStateOf(checked) }
  val set = { value: Boolean ->
    on = value
    onChange(value)
  }
  // The row is the switch for TalkBack: title and summary name it, the inner Switch only draws.
  val asSwitch =
    modifier.semantics(mergeDescendants = true) {
      role = Role.Switch
      toggleableState = ToggleableState(on)
    }
  SettingsItem(
    icon,
    title,
    summary,
    enabled = enabled,
    onClick = { set(!on) },
    modifier = asSwitch.layoutId("settingsSwitch"),
  ) {
    SettingsSwitch(checked = on, onCheckedChange = null, enabled = enabled)
  }
}

@Composable
private fun SettingsSwitch(
  checked: Boolean,
  onCheckedChange: ((Boolean) -> Unit)?,
  enabled: Boolean,
  modifier: Modifier = Modifier,
) {
  val colors = SwitchDefaults.colors()
  Switch(
    checked = checked,
    onCheckedChange = onCheckedChange,
    enabled = enabled,
    modifier = if (enabled) modifier else modifier.alpha(0.38f),
    colors =
      colors.copy(
        disabledCheckedThumbColor = colors.checkedThumbColor,
        disabledCheckedTrackColor = colors.checkedTrackColor,
        disabledCheckedBorderColor = colors.checkedBorderColor,
        disabledCheckedIconColor = colors.checkedIconColor,
        disabledUncheckedThumbColor = colors.uncheckedThumbColor,
        disabledUncheckedTrackColor = colors.uncheckedTrackColor,
        disabledUncheckedBorderColor = colors.uncheckedBorderColor,
        disabledUncheckedIconColor = colors.uncheckedIconColor,
      ),
  )
}

// A disabled option stays marked when it is the stored choice.
class Segment<T>(
  val value: T,
  val label: String,
  val enabled: Boolean = true,
  val icon: ImageVector? = null,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SettingsSegments(
  icon: ImageVector,
  title: String,
  options: List<Segment<T>>,
  selected: T,
  modifier: Modifier = Modifier,
  titleStyle: TextStyle = MaterialTheme.typography.bodyLarge,
  disabledHint: String? = null,
  onSelect: (T) -> Unit,
) {
  val style = LocalRowStyle.current
  val colors = MaterialTheme.colorScheme
  Column(
    modifier
      .then(flashed(title))
      .fillMaxWidth()
      .padding(
        horizontal = if (style.cards) 16.dp else 20.dp,
        vertical = if (style.cards && !style.main) 11.dp else 12.dp,
      )
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(if (style.cards) 14.dp else 16.dp),
    ) {
      if (style.icons) RowIcon(icon)
      SyllableText(
        title,
        titleStyle,
        Modifier.alpha(if (disabledHint == null) 1f else 0.38f),
        MaterialTheme.colorScheme.onSurface,
      )
    }
    SegmentRow(
      labels = options.map { it.label },
      selected = options.indexOfFirst { it.value == selected },
      onSelect = { onSelect(options[it].value) },
      modifier = Modifier.padding(top = 8.dp),
      icons = options.map { it.icon },
      enabled = options.map { it.enabled && disabledHint == null },
      colors =
        SegmentedButtonDefaults.colors(
          activeContainerColor = colors.primaryContainer,
          activeContentColor = colors.onPrimaryContainer,
          disabledActiveContainerColor =
            if (disabledHint == null) colors.primaryContainer else colors.primaryContainer.copy(alpha = 0.38f),
        ),
    )
    if (disabledHint != null) SecondaryText(disabledHint, Modifier.padding(top = 6.dp))
  }
}

@Composable
private fun RowIcon(icon: ImageVector) {
  val style = LocalRowStyle.current
  val colors = MaterialTheme.colorScheme
  if (style.cards) {
    Box(
      Modifier.size(36.dp).background(colors.primary.copy(alpha = 0.14f), CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      Icon(icon, null, Modifier.size(20.dp), tint = colors.primary)
    }
  } else {
    Icon(icon, null, Modifier.size(24.dp), tint = colors.primary)
  }
}

@Composable
fun SliderItem(
  icon: ImageVector,
  title: String,
  value: String,
  modifier: Modifier = Modifier,
  summary: String? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val style = LocalRowStyle.current
  Column(
    modifier
      .then(flashed(title))
      .fillMaxWidth()
      .padding(
        horizontal = if (style.cards) 16.dp else 20.dp,
        vertical = if (style.cards && !style.main) 11.dp else 12.dp,
      )
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(if (style.cards) 14.dp else 16.dp),
    ) {
      if (style.icons) RowIcon(icon)
      SyllableText(title, MaterialTheme.typography.bodyLarge, Modifier.weight(1f), MaterialTheme.colorScheme.onSurface)
      Text(
        value,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.primary,
      )
    }
    if (summary != null) SecondaryText(summary)
    content()
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassicSlider(
  value: Float,
  onValueChange: (Float) -> Unit,
  onValueChangeFinished: () -> Unit,
  valueRange: ClosedFloatingPointRange<Float>,
  marks: List<Float>,
  modifier: Modifier = Modifier,
  steps: Int = 0,
  enabled: Boolean = true,
) {
  val colors = MaterialTheme.colorScheme
  val card = cardColor()
  val rest = colors.primary.copy(alpha = 0.3f).compositeOver(card)
  val sliderState = remember(steps, valueRange) { SliderState(value, steps, valueRange) }
  sliderState.value = value
  Slider(
    state = sliderState,
    onValueChange = onValueChange,
    modifier = modifier,
    enabled = enabled,
    onValueChangeFinished = onValueChangeFinished,
    thumb = {
      Box(
        Modifier.size(24.dp)
          .background(card, CircleShape)
          .border(3.dp, colors.primary, CircleShape)
      )
    },
    track = { state ->
      Canvas(Modifier.fillMaxWidth().height(24.dp)) {
        val y = size.height / 2
        val x = state.coercedValueAsFraction * size.width
        drawLine(rest, Offset(0f, y), Offset(size.width, y), 4.dp.toPx(), StrokeCap.Round)
        drawLine(colors.primary, Offset(0f, y), Offset(x, y), 4.dp.toPx(), StrokeCap.Round)
        marks.forEach { fraction ->
          val center = Offset(fraction * size.width, y)
          drawCircle(card, 6.dp.toPx(), center)
          drawCircle(if (center.x <= x) colors.primary else rest, 4.dp.toPx(), center)
        }
      }
    },
  )
}

val ToggleOrderPageRow = 48.dp

@Composable
fun <T : Any> ToggleOrderList(
  items: List<T>,
  onMove: (item: T, to: Int) -> Unit,
  modifier: Modifier = Modifier,
  label: (T) -> String = { it.toString() },
  checked: (T) -> Boolean = { false },
  onCheckedChange: (T, Boolean) -> Unit = { _, _ -> },
  selectable: (T) -> Boolean = { true },
  onMoveEnd: () -> Unit = {},
  minHeight: Dp = 48.dp,
  start: Dp = if (LocalChoiceSheet.current) 16.dp else 0.dp,
  row: @Composable (index: Int) -> Modifier = { Modifier },
  extra: (@Composable (T) -> Unit)? = null,
  badge: (@Composable (T) -> Unit)? = null,
  showCheckbox: Boolean = true,
  onClick: ((T) -> Unit)? = null,
  delete: Pair<String, (T) -> Unit>? = null,
  container: @Composable (item: T, reordering: Boolean, content: @Composable () -> Unit) -> Unit =
    { _, _, content -> content() },
) {
  val moveLabel = stringResource(Res.string.reorder_handle)
  val upLabel = stringResource(Res.string.reorder_up)
  val downLabel = stringResource(Res.string.reorder_down)
  val current by rememberUpdatedState(items)
  val move by rememberUpdatedState(onMove)
  val moved by rememberUpdatedState(onMoveEnd)
  var dragged by remember { mutableStateOf<T?>(null) }
  var offset by remember { mutableFloatStateOf(0f) }
  Column(modifier) {
    items.forEachIndexed { index, item ->
      key(item) {
        var height by remember { mutableIntStateOf(1) }
        val isDragged = dragged == item
        val on = showCheckbox && checked(item)
        val enabled = selectable(item)
        val toggle = Modifier.toggleable(on, enabled = enabled, role = Role.Checkbox) { onCheckedChange(item, it) }
        val action = when {
          onClick != null -> Modifier.clickable { onClick(item) }
          showCheckbox -> toggle
          else -> Modifier
        }
        Box(
          row(index)
            .zIndex(if (isDragged) 1f else 0f)
            .graphicsLayer {
              translationY = if (isDragged) offset else 0f
              shadowElevation = if (isDragged) 8.dp.toPx() else 0f
              shape = RoundedCornerShape(8.dp)
              clip = isDragged
            }
            .background(if (isDragged) MaterialTheme.colorScheme.surfaceContainerHighest else Color.Transparent)
            .fillMaxWidth()
            .onSizeChanged { height = it.height }
        ) {
          container(item, dragged != null) {
            Row(
              Modifier.fillMaxWidth().heightIn(min = maxOf(48.dp, minHeight)).height(IntrinsicSize.Min),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              val lineHeight = rememberTextMeasurer().measure(" ", MaterialTheme.typography.bodyLarge, maxLines = 1).size.height
              val firstLine = with(LocalDensity.current) { lineHeight.toDp() }
              Row(
                Modifier.weight(1f)
                  .fillMaxHeight()
                  .then(action)
                  .wrapContentHeight()
                  .padding(vertical = 4.dp)
                  .padding(start = if (showCheckbox && onClick != null) maxOf(0.dp, start - 14.dp) else start),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                if (delete != null) {
                  val (description, remove) = delete
                  LabelledIconButton(description, { remove(item) }) {
                    Icon(Symbols.Delete, description)
                  }
                }
                if (showCheckbox) {
                  if (onClick == null) {
                    Box(Modifier.heightIn(min = firstLine).align(Alignment.Top), contentAlignment = Alignment.Center) {
                      Checkbox(checked = on, onCheckedChange = null, enabled = enabled)
                    }
                  } else {
                    Box(
                      Modifier.width(48.dp)
                        .fillMaxHeight()
                        .then(toggle)
                        .semantics { contentDescription = label(item) },
                      contentAlignment = Alignment.Center,
                    ) {
                      Checkbox(checked = on, onCheckedChange = null, enabled = enabled)
                    }
                  }
                }
                val alpha = when {
                  !enabled -> 0.38f
                  showCheckbox && !on -> 0.6f
                  else -> 1f
                }
                SyllableText(
                  label(item),
                  MaterialTheme.typography.bodyLarge,
                  Modifier.weight(1f, fill = false)
                    .padding(start = if (showCheckbox && onClick == null) 12.dp else 0.dp, end = 8.dp),
                  LocalContentColor.current.copy(alpha = alpha),
                )
                badge?.invoke(item)
              }
              extra?.invoke(item)
              Box(
                Modifier.width(48.dp)
                  .fillMaxHeight()
                  .pointerInput(item) {
                    detectVerticalDragGestures(
                      onDragStart = {
                        dragged = item
                        offset = 0f
                      },
                      onDragEnd = {
                        dragged = null
                        offset = 0f
                        moved()
                      },
                      onDragCancel = {
                        dragged = null
                        offset = 0f
                        moved()
                      },
                    ) { change, amount ->
                      change.consume()
                      offset += amount
                      val at = current.indexOf(item)
                      if (offset > height / 2f && at < current.lastIndex) {
                        move(item, at + 1)
                        offset -= height
                      } else if (offset < -height / 2f && at > 0) {
                        move(item, at - 1)
                        offset += height
                      }
                    }
                  }
                  .semantics {
                    contentDescription = moveLabel
                    customActions = buildList {
                      if (index > 0) {
                        add(CustomAccessibilityAction(upLabel) { move(item, index - 1); moved(); true })
                      }
                      if (index < items.lastIndex) {
                        add(CustomAccessibilityAction(downLabel) { move(item, index + 1); moved(); true })
                      }
                    }
                  },
                contentAlignment = Alignment.Center,
              ) {
                Icon(Symbols.DragHandle, null)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun AppIconAvatar(size: Dp, modifier: Modifier = Modifier) {
  val icon = rememberAppIcon(size) ?: return
  Image(icon, null, modifier.size(size).clip(RoundedCornerShape(size * 0.24f)))
}

// Google Material Icons: open_in_new and keyboard_arrow_right in the round style (Apache-2.0);
// embedded to avoid an icon dependency.
// Sources: https://github.com/google/material-design-icons/blob/master/src/action/open_in_new/materialicons/24px.svg
//          https://github.com/google/material-design-icons/tree/master/src/hardware/keyboard_arrow_right
private val OpenInNewIcon =
  materialIcon(
    "OpenInNew",
    "M19,19H5V5h7V3H5c-1.11,0 -2,0.9 -2,2v14c0,1.1 0.89,2 2,2h14c1.1,0 2,-0.9 2,-2v-7h-2v7z" +
      "M14,3v2h3.59l-9.83,9.83 1.41,1.41L19,6.41V10h2V3h-7z",
    mirror = true,
  )

private val ChevronRightIcon =
  materialIcon(
    "KeyboardArrowRight",
    "M9.29,15.88L13.17,12 9.29,8.12c-0.39,-0.39 -0.39,-1.02 0,-1.41 0.39,-0.39 1.02,-0.39 1.41,0l4.59,4.59" +
      "c0.39,0.39 0.39,1.02 0,1.41L10.7,17.3c-0.39,0.39 -1.02,0.39 -1.41,0 -0.38,-0.39 -0.39,-1.03 0,-1.42z",
    mirror = true,
  )

private const val ICON_SIZE = 24f

private fun materialIcon(name: String, path: String, mirror: Boolean = false): ImageVector =
  ImageVector.Builder(name, ICON_SIZE.dp, ICON_SIZE.dp, ICON_SIZE, ICON_SIZE, autoMirror = mirror)
    .addPath(addPathNodes(path), fill = SolidColor(Color.Black))
    .build()
