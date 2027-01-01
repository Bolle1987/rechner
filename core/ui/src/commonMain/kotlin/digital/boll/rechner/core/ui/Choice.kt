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

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.delete
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.material3.Typography
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import digital.boll.rechner.core.navigation.KeepSettingsOpen
import androidx.compose.ui.unit.sp
import digital.boll.rechner.core.designsystem.icons.symbols.KeyboardArrowDown
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.theme.LocalSecondaryText
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.common_cancel
import rechner.core.common.generated.resources.common_close
import rechner.core.common.generated.resources.file_name


@Composable
internal fun dialogBorderStroke(): BorderStroke {
  val colors = MaterialTheme.colorScheme
  return BorderStroke(1.dp, lerp(colors.surfaceContainerHigh, colors.outline, 0.5f))
}

@Composable
fun Modifier.dialogBorder(): Modifier = border(dialogBorderStroke(), AlertDialogDefaults.shape)

@Composable
fun secondaryText(): Color =
  LocalSecondaryText.current.takeOrElse {
    if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Color(0xFFA1A1A1)
    else Color(0xFF6A6A6F)
  }

@Composable
fun rowSubtitle(): Color =
  LocalSecondaryText.current.takeOrElse { MaterialTheme.colorScheme.onSurfaceVariant }

val LocalChoiceSheet = staticCompositionLocalOf { false }

@Composable
fun choiceDetailText(): Color =
  LocalContentColor.current.copy(alpha = 0.75f)

private val LocalChoiceSettled = compositionLocalOf { true }

private const val ChoiceTitleShrinkMin = 0.85f

@Composable
private fun ChoiceTitle(title: String, style: TextStyle, modifier: Modifier = Modifier) {
  val measurer = rememberTextMeasurer()
  BoxWithConstraints(modifier) {
    val width = constraints.maxWidth
    val fitted = remember(title, style, width) {
      generateSequence(style.fontSize.value) { it - 0.5f }
        .takeWhile { it >= style.fontSize.value * ChoiceTitleShrinkMin }
        .map { style.copy(fontSize = it.sp) }
        .firstOrNull { measurer.measure(title, it, maxLines = 1, softWrap = false).size.width <= width }
    }
    if (fitted != null) {
      Text(title, style = fitted, maxLines = 1)
    } else {
      val (shown, broken) = remember(title, style, width) {
        syllables(title, style.copy(lineBreak = LineBreak.Heading), width, measurer)
      }
      Text(shown, style = broken)
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChoiceFrame(
  title: String,
  onDismiss: () -> Unit,
  subtitle: String? = null,
  confirm: (@Composable () -> Unit)? = null,
  dismissText: String = stringResource(Res.string.common_cancel),
  footer: (@Composable ColumnScope.() -> Unit)? = null,
  neutral: (@Composable () -> Unit)? = null,
  titleAction: (@Composable () -> Unit)? = null,
  wide: Boolean = false,
  keyboard: Boolean = footer != null,
  fixedTitle: Boolean = false,
  dismissEnabled: Boolean = true,
  scrollContent: Boolean = true,
  content: @Composable ColumnScope.() -> Unit,
) {
  if (confirm != null || keyboard) KeepSettingsOpen()
  if (LocalChoiceSheet.current) {
    val sheetState = rememberBottomSheetState(
      initialValue = SheetValue.Hidden,
      enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    ModalBottomSheet(
      onDismissRequest = onDismiss,
      sheetState = sheetState,
      dragHandle = { if (!keyboard || keyboardGap() == 0.dp) BottomSheetDefaults.DragHandle() },
      containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
      contentColor = MaterialTheme.colorScheme.onSurface,
      tonalElevation = 0.dp,
    ) {
      PlainSheetNavigationBar()
      val keyboardOpen = keyboard && keyboardGap() > 0.dp
      BoxWithConstraints {
        val compact = keyboard && keyboardDialogCompact(maxHeight)
        val scrollActions = keyboardOpen && compact && maxHeight < KeyboardDialogShortForm
        val scroll = rememberScrollState()
        val focused = remember { FocusedField() }
        ShowFocusedField(keyboardOpen && compact, scroll, focused)
        val space = if (compact) KeyboardDialogCompactPadding else 8.dp
        val heading: @Composable () -> Unit = {
          if (titleAction != null) {
            Row(Modifier.padding(start = 24.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
              ChoiceTitle(title, MaterialTheme.typography.titleLarge, Modifier.weight(1f))
              titleAction()
            }
          } else if (title.isNotBlank()) {
            ChoiceTitle(title, MaterialTheme.typography.titleLarge, Modifier.padding(horizontal = 24.dp))
          }
          if (subtitle != null) SecondaryText(subtitle, Modifier.padding(horizontal = 24.dp))
          if (title.isNotBlank() || subtitle != null) {
            HorizontalDivider(Modifier.padding(start = 24.dp, end = 24.dp, top = if (compact) space else 12.dp))
          }
        }
        val actions: @Composable () -> Unit = {
          if (confirm != null) {
            DialogButtons(Modifier.padding(horizontal = 16.dp), neutral, listOf({ TextButton(onClick = onDismiss, enabled = dismissEnabled) { Text(dismissText) } }, confirm))
          }
        }
        Column {
          if (fixedTitle) heading()
          val form = Modifier.weight(1f, fill = false)
          KeyboardScrollColumn(compact, scroll, form.trackFocus(focused)) {
            if (!fixedTitle) heading()
            CompositionLocalProvider(LocalChoiceSettled provides (sheetState.currentValue == SheetValue.Expanded)) {
              val options = (if (compact) Modifier else Modifier.weight(1f, fill = false))
                .dialogContentScroll(!compact && scrollContent, keyboardOpen, keyboard && scrollContent)
              Column(options.padding(horizontal = 12.dp, vertical = space), content = content)
            }
            if (footer != null) {
              Column(Modifier.padding(horizontal = 28.dp), content = footer)
              if (compact) Spacer(Modifier.height(space))
            }
            if (scrollActions) actions()
          }
          if (!scrollActions) actions()
          Spacer(Modifier.height(if (compact) space else 16.dp))
        }
      }
    }
  } else {
    val line: @Composable () -> Unit = if (titleAction == null) ({ ChoiceTitle(title, LocalTextStyle.current) }) else ({
      Row(verticalAlignment = Alignment.CenterVertically) {
        ChoiceTitle(title, LocalTextStyle.current, Modifier.weight(1f))
        titleAction()
      }
    })
    val heading: @Composable () -> Unit = {
      if (subtitle == null) {
        line()
      } else {
        Column {
          line()
          SecondaryText(subtitle)
        }
      }
    }
    val dismissButton: @Composable () -> Unit = {
      TextButton(onClick = onDismiss, enabled = dismissEnabled) { Text(dismissText) }
    }
    val plainConfirm = confirm ?: dismissButton
    val plainDismiss = dismissButton.takeIf { confirm != null }
    val buttons: @Composable () -> Unit = { DialogButtons(Modifier, neutral, listOfNotNull(plainDismiss, plainConfirm)) }
    if (keyboard) {
      EditorDialog(
        onDismissRequest = onDismiss,
        title = heading,
        text = { Column(content = content) },
        confirmButton = buttons,
        footer = if (footer != null) ({ Column(content = footer) }) else null,
        fixedTitle = fixedTitle,
        scrollContent = scrollContent,
        wide = wide,
      )
    } else {
      AlertDialog(
        modifier = (if (wide) Modifier.padding(horizontal = 24.dp) else Modifier).dialogBorder(),
        properties = DialogProperties(usePlatformDefaultWidth = !wide),
        onDismissRequest = onDismiss,
        title = heading,
        text = {
          ProvideTextStyle(MaterialTheme.typography.bodyLarge) {
            Column(if (scrollContent) Modifier.verticalScroll(rememberScrollState()) else Modifier, content = content)
          }
        },
        confirmButton = buttons,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
      )
    }
  }
}

private val DialogButtonFontSizeMin = 12.sp

private val DialogButtonDividerWidth = 1.dp

private val DialogButtonDividerHeight = 20.dp

// Each button must emit one layout node: it is composed once per font size, and only the largest set that fits in one row is placed.
@Composable
internal fun DialogButtons(modifier: Modifier, neutral: (@Composable () -> Unit)?, buttons: List<@Composable () -> Unit>) {
  val typography = MaterialTheme.typography
  val label = typography.labelLarge
  val sizes = remember(label.fontSize) {
    generateSequence(label.fontSize.value) { it - 0.5f }.takeWhile { it >= DialogButtonFontSizeMin.value }.toList().ifEmpty { listOf(label.fontSize.value) }
  }
  val all = listOfNotNull(neutral) + buttons
  // Written while placing, read while drawing; drawing always follows the placement of the same frame.
  val dividers = remember { mutableListOf<Int>() }
  val line = MaterialTheme.colorScheme.outlineVariant
  val drawn = modifier.fillMaxWidth().drawBehind {
    val w = DialogButtonDividerWidth.toPx()
    val h = DialogButtonDividerHeight.toPx()
    dividers.forEach { x -> drawRect(line, Offset(x - w / 2, (size.height - h) / 2), Size(w, h)) }
  }
  Layout({
    sizes.forEach { size ->
      MaterialTheme(typography = typography.copy(labelLarge = label.copy(fontSize = size.sp))) { all.forEach { it() } }
    }
  }, drawn) { measurables, constraints ->
    val width = constraints.maxWidth
    val sets = measurables.chunked(all.size)
    val fitting = sets.firstOrNull { set -> set.sumOf { it.maxIntrinsicWidth(constraints.maxHeight) } <= width }
    val oneRow = fitting != null
    val shown = (fitting ?: sets.first()).map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
    val height = if (oneRow) shown.maxOf { it.height } else shown.sumOf { it.height }
    dividers.clear()
    layout(width, height) {
      if (oneRow) {
        var x = width - shown.drop(if (neutral != null) 1 else 0).sumOf { it.width }
        val lefts = shown.mapIndexed { i, button -> if (i == 0 && neutral != null) 0 else x.also { x += button.width } }
        shown.forEachIndexed { i, button -> button.placeRelative(lefts[i], (height - button.height) / 2) }
        if (shown.size > 2) for (i in 1 until shown.size) {
          val between = (lefts[i - 1] + shown[i - 1].width + lefts[i]) / 2
          dividers += if (layoutDirection == LayoutDirection.Rtl) width - between else between
        }
      } else {
        var y = 0
        shown.asReversed().forEach { button ->
          button.placeRelative(width - button.width, y)
          y += button.height
        }
      }
    }
  }
}

@Composable
fun ChoiceList(
  count: Int,
  selectedIndex: Int,
  key: (Int) -> Any,
  row: @Composable (Int) -> Unit,
) {
  val state = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex.coerceAtLeast(0))
  var positioned by rememberSaveable { mutableStateOf(false) }
  BoxWithConstraints {
    if (!constraints.hasBoundedHeight) {
      Column { repeat(count) { row(it) } }
    } else {
      val settled = LocalChoiceSettled.current
      LaunchedEffect(state, settled) {
        if (!settled || positioned) return@LaunchedEffect
        if (selectedIndex in 0 until count) {
          withFrameNanos { }
          if (state.layoutInfo.visibleItemsInfo.none { it.index == selectedIndex }) {
            state.scrollToItem(selectedIndex)
          }
          val layout = state.layoutInfo
          val selected = layout.visibleItemsInfo.firstOrNull { it.index == selectedIndex }
          if (selected != null) {
            state.scrollToItem(selectedIndex, (selected.size - layout.viewportEndOffset).coerceAtMost(0))
          }
        }
        positioned = true
      }
      CompositionLocalProvider(LocalChoiceSettled provides false) {
        LazyColumn(state = state) {
          items(count, key = key) { row(it) }
        }
      }
    }
  }
}

@Composable
fun ChoiceOption(
  selected: Boolean,
  onClick: () -> Unit,
  multiple: Boolean = false,
  enabled: Boolean = true,
  leading: (@Composable () -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val pick =
    if (multiple) Modifier.toggleable(selected, enabled = enabled, role = Role.Checkbox) { onClick() }
    else Modifier.selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
  val faded = Modifier.alpha(if (enabled) 1f else 0.38f).then(if (selected && !multiple) Modifier.showOnOpen() else Modifier)
  val firstLine = with(LocalDensity.current) {
    LocalTextStyle.current.lineHeight.takeIf { it.isSp }?.toDp() ?: 24.dp
  }
  Row(
    Modifier.fillMaxWidth()
      .then(pick)
      .then(faded)
      .heightIn(min = 38.dp)
      .padding(horizontal = if (LocalChoiceSheet.current) 16.dp else 0.dp, vertical = 4.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Box(
      Modifier.heightIn(min = firstLine),
      contentAlignment = Alignment.Center,
    ) {
      if (multiple) Checkbox(checked = selected, onCheckedChange = null)
      else RadioButton(selected = selected, onClick = null)
    }
    if (leading != null) {
      Spacer(Modifier.width(12.dp))
      leading()
    }
    Column(Modifier.padding(start = 12.dp), content = content)
  }
}

@Composable
fun Modifier.showOnOpen(): Modifier {
  val requester = remember { BringIntoViewRequester() }
  val settled = LocalChoiceSettled.current
  LaunchedEffect(settled) {
    if (!settled) return@LaunchedEffect
    withFrameNanos { }
    requester.bringIntoView()
  }
  return bringIntoViewRequester(requester)
}

@Composable
fun ChoiceNote(text: String, top: Dp = 8.dp, bottom: Dp = 0.dp) {
  val side = if (LocalChoiceSheet.current) 16.dp else 0.dp
  SecondaryText(text, Modifier.padding(start = side, end = side, top = top, bottom = bottom))
}

@Composable
fun <T> ChoiceDialog(
  title: String,
  options: List<Pair<T, String>>,
  selected: T,
  onSelect: (T) -> Unit,
  onDismiss: () -> Unit,
  describe: (T) -> String? = { null },
  leading: (@Composable (T) -> Unit)? = null,
) {
  ChoiceFrame(title, onDismiss) {
    options.forEach { (value, label) ->
      val front: (@Composable () -> Unit)? = leading?.let { { it(value) } }
      ChoiceOption(
        value == selected,
        {
          onSelect(value)
          onDismiss()
        },
        leading = front,
      ) {
        SyllableText(label, LocalTextStyle.current)
        describe(value)?.let {
          val color = choiceDetailText()
          Text(it, style = MaterialTheme.typography.bodyMedium, color = color)
        }
      }
    }
  }
}

@Composable
fun MessageDialog(title: String, text: String, onDismiss: () -> Unit) {
  CompositionLocalProvider(LocalChoiceSheet provides false) {
    ChoiceFrame(title, onDismiss, dismissText = stringResource(Res.string.common_close)) {
      Text(text, style = MaterialTheme.typography.bodyMedium)
    }
  }
}

@Composable
fun ConfirmDialog(
  title: String,
  text: String,
  confirm: String,
  onConfirm: () -> Unit,
  dismissText: String = stringResource(Res.string.common_cancel),
  onDismiss: () -> Unit,
) {
  CompositionLocalProvider(LocalChoiceSheet provides false) {
    ChoiceFrame(
      title,
      onDismiss,
      dismissText = dismissText,
      confirm = {
        TextButton(onClick = { onDismiss(); onConfirm() }) {
          Text(confirm)
        }
      },
    ) {
      Text(text, style = MaterialTheme.typography.bodyMedium)
    }
  }
}

private const val FILE_NAME_MAX_LENGTH = 100
private const val FILE_NAME_FORBIDDEN = "\\/:*?\"<>|"

private val FileNameTextStyle = Typography().bodyMedium
private val FileNameLabelStyle = Typography().bodySmall
private val FileNamePlaceholderSize = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = FileNameTextStyle.fontSize, stepSize = 0.5.sp)

private fun fileNameChar(c: Char) = c !in FILE_NAME_FORBIDDEN && !c.isISOControl()

private object FileNameInput : InputTransformation {
  override fun TextFieldBuffer.transformInput() {
    for (i in length - 1 downTo 0) if (!fileNameChar(charAt(i))) delete(i, i + 1)
    if (length > FILE_NAME_MAX_LENGTH) revertAllChanges()
  }
}

@Composable
fun FileNameField(
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  modifier: Modifier = Modifier,
) {
  val focus = LocalFocusManager.current
  val state = rememberTextFieldState(value)
  val change by rememberUpdatedState(onValueChange)
  LaunchedEffect(value) { if (state.text.toString() != value) state.setTextAndPlaceCursorAtEnd(value) }
  LaunchedEffect(state) { snapshotFlow { state.text.toString() }.collect { change(it) } }
  OutlinedTextField(
    state = state,
    modifier = modifier.showWholeWhenFocused(),
    textStyle = FileNameTextStyle,
    labelPosition = TextFieldLabelPosition.Cutout(isAlwaysMinimized = true),
    label = { Text(stringResource(Res.string.file_name), style = FileNameLabelStyle) },
    placeholder = {
      Text(placeholder, style = FileNameTextStyle, color = secondaryText(), maxLines = 1, overflow = TextOverflow.Ellipsis, autoSize = FileNamePlaceholderSize)
    },
    inputTransformation = FileNameInput,
    keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Done),
    onKeyboardAction = { focus.clearFocus() },
    lineLimits = TextFieldLineLimits.SingleLine,
  )
}

fun backupFileName(typed: String, fallback: String, extension: String): String {
  val name = typed.trim()
  val suffix = ".$extension"
  return when {
    !name.endsWith(suffix, ignoreCase = true) -> name.ifEmpty { fallback } + suffix
    name.length > suffix.length -> name
    else -> fallback + suffix
  }
}

@Composable
fun SecondaryText(text: String, modifier: Modifier = Modifier) {
  SyllableText(text, MaterialTheme.typography.bodyMedium, modifier, secondaryText())
}

@Composable
fun ChoiceRow(title: String, value: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
  Row(
    modifier =
      modifier
        .clip(ListItemExpressiveDefaults.singleShape)
        .background(cardBackground())
        .clickable(onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 12.dp)
        .fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(Modifier.weight(1f)) {
      SyllableText(title, MaterialTheme.typography.bodyLarge)
      Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
    }
    Icon(Symbols.KeyboardArrowDown, contentDescription = null, tint = secondaryText())
  }
}
