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

import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusEventModifierNode
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.focus.FocusTargetModifierNode
import androidx.compose.ui.focus.Focusability
import androidx.compose.ui.focus.getFocusedRect
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.TraversableNode
import androidx.compose.ui.node.findNearestAncestor
import androidx.compose.ui.node.requireDensity
import androidx.compose.ui.node.requireLayoutCoordinates
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import digital.boll.rechner.core.navigation.KeepSettingsOpen
import kotlin.math.ceil
import kotlin.math.floor

internal val KeyboardDialogCompactPadding = 4.dp

internal val KeyboardDialogShortForm = 128.dp

internal fun keyboardDialogCompact(height: Dp, gap: Dp = 0.dp): Boolean = height - gap < 240.dp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditorDialog(
  onDismissRequest: () -> Unit,
  text: @Composable () -> Unit,
  title: (@Composable () -> Unit)? = null,
  dismissButton: @Composable () -> Unit = {},
  confirmButton: @Composable () -> Unit = {},
  footer: (@Composable () -> Unit)? = null,
  scrollContent: Boolean = true,
  fixedTitle: Boolean = false,
  horizontalPadding: Dp = 24.dp,
  wide: Boolean = false,
) {
  KeepSettingsOpen()
  BasicAlertDialog(
    onDismissRequest = onDismissRequest,
    properties = editorDialogProperties(wide),
    modifier = Modifier.fillMaxSize().safeDrawingPadding(),
  ) {
    val gap = keyboardGap()
    val keyboardOpen = gap > 0.dp
    BoxWithConstraints(
      Modifier.pointerInput(onDismissRequest) { detectTapGestures { onDismissRequest() } },
      contentAlignment = Alignment.Center,
    ) {
      val compact = keyboardDialogCompact(maxHeight, gap)
      val scrollAround = compact
      val shortForm = keyboardOpen && scrollAround && maxHeight < KeyboardDialogShortForm
      val pinTitle = fixedTitle && !shortForm
      val scrollActions = shortForm || keyboardOpen && scrollAround && fixedTitle
      val scroll = rememberScrollState()
      val focused = remember { FocusedField() }
      ShowFocusedField(keyboardOpen && scrollAround, scroll, focused)
      Surface(
        Modifier.padding(bottom = if (compact) 0.dp else gap)
          .widthIn(min = 280.dp, max = 560.dp)
          .pointerInput(Unit) { detectTapGestures {} },
        shape = AlertDialogDefaults.shape,
        border = dialogBorderStroke(),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
      ) {
        val space = if (compact) KeyboardDialogCompactPadding else 24.dp
        val heading: @Composable () -> Unit = {
          if (title != null) {
            ProvideTextStyle(MaterialTheme.typography.headlineSmall) {
              Box(Modifier.padding(bottom = if (compact) space else 16.dp)) { title() }
            }
          }
        }
        val actions: @Composable () -> Unit = {
          FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            dismissButton()
            confirmButton()
          }
        }
        Column(Modifier.padding(horizontal = horizontalPadding, vertical = space)) {
          if (pinTitle) heading()
          val form = Modifier.weight(1f, fill = false)
          KeyboardScrollColumn(scrollAround, scroll, form.trackFocus(focused)) {
            if (!pinTitle) heading()
            val body = if (scrollAround) Modifier else Modifier.weight(1f, fill = false)
            Column(body.padding(bottom = space)) {
              ProvideTextStyle(MaterialTheme.typography.bodyLarge) {
                val options = if (scrollAround) Modifier else Modifier.weight(1f, fill = false)
                Box(options.dialogContentScroll(!scrollAround && scrollContent, keyboardOpen, scrollContent)) {
                  text()
                }
                footer?.invoke()
              }
            }
            if (scrollActions) actions()
          }
          if (!scrollActions) actions()
        }
      }
    }
  }
}

private val FocusedFieldMargin = 24.dp

private val FocusedFieldLabel = 8.sp

internal class FocusedField {
  internal var target: FocusTargetModifierNode? = null
  internal var whole: DelegatableNode? = null
  var moves by mutableIntStateOf(0)

  suspend fun showIn(scroll: ScrollState) {
    val node = target?.takeIf { it.node.isAttached } ?: return
    val wholeField = whole?.takeIf { it.node.isAttached }
    val rect = wholeField
      ?.let { node.requireLayoutCoordinates().localBoundingBoxOf(it.requireLayoutCoordinates(), clipBounds = false) }
      ?: node.getFocusedRect() ?: return
    val viewport = scroll.viewportSize
    if (viewport == 0) return
    val density = node.requireDensity()
    val label = with(density) { FocusedFieldLabel.roundToPx() }
    val margin = with(density) { FocusedFieldMargin.roundToPx() } + label
    val bottomGap = with(density) { KeyboardDialogCompactPadding.roundToPx() }
    val fieldTop = floor(rect.top).toInt() - if (wholeField == null) label else 0
    val fieldBottom = ceil(rect.bottom).toInt()
    val viewportTop = scroll.value
    val viewportBottom = viewportTop + viewport
    if (fieldTop >= viewportTop && fieldBottom + bottomGap <= viewportBottom) return
    val top = minOf(maxOf(fieldTop - margin, fieldBottom + bottomGap - viewport), fieldTop)
        .coerceIn(0, scroll.maxValue)
    if (top == viewportTop) return
    scroll.scroll(MutatePriority.PreventUserInput) { scrollBy((top - scroll.value).toFloat()) }
  }
}

@Composable
internal fun ShowFocusedField(enabled: Boolean, scroll: ScrollState, focused: FocusedField) {
  LaunchedEffect(enabled, scroll, focused) {
    if (enabled) {
      snapshotFlow { Triple(scroll.maxValue, scroll.viewportSize, focused.moves) }.collect { focused.showIn(scroll) }
    }
  }
}

@Composable
internal fun Modifier.dialogContentScroll(
  scroll: Boolean,
  keyboardOpen: Boolean,
  trackWholeField: Boolean = true,
): Modifier {
  if (!trackWholeField) return if (scroll) verticalScroll(rememberScrollState()) else this
  val state = rememberScrollState()
  val focused = remember { FocusedField() }
  ShowFocusedField(scroll && keyboardOpen, state, focused)
  val content = if (scroll) verticalScroll(state) else this
  return content.trackFocus(focused)
}

private object FocusedFieldKey

private class FocusedFieldNode(var field: FocusedField) : DelegatingNode(), TraversableNode {
  val target = delegate(FocusTargetModifierNode(Focusability.Never))
  override val traverseKey = FocusedFieldKey

  override fun onAttach() {
    field.target = target
  }
}

private class FocusedFieldElement(val field: FocusedField) : ModifierNodeElement<FocusedFieldNode>() {
  override fun create() = FocusedFieldNode(field)

  override fun update(node: FocusedFieldNode) {
    node.field = field
    field.target = node.target
  }

  override fun equals(other: Any?) = other is FocusedFieldElement && other.field === field

  override fun hashCode() = field.hashCode()
}

internal fun Modifier.trackFocus(field: FocusedField): Modifier =
  this then FocusedFieldElement(field) then Modifier.onFocusEvent { field.moves++ }

private class WholeFieldNode : Modifier.Node(), FocusEventModifierNode {
  override fun onFocusEvent(focusState: FocusState) {
    var ancestor = findNearestAncestor(FocusedFieldKey) as? FocusedFieldNode
    while (ancestor != null) {
      val field = ancestor.field
      if (focusState.isFocused && field.whole !== this) {
        field.whole = this
        field.moves++
      } else if (!focusState.isFocused && field.whole === this) {
        field.whole = null
        field.moves++
      }
      ancestor = ancestor.findNearestAncestor(FocusedFieldKey) as? FocusedFieldNode
    }
  }
}

private object WholeFieldElement : ModifierNodeElement<WholeFieldNode>() {
  override fun create() = WholeFieldNode()

  override fun update(node: WholeFieldNode) = Unit

  override fun equals(other: Any?) = other === this

  override fun hashCode() = 0
}

fun Modifier.showWholeWhenFocused(): Modifier = this then WholeFieldElement

@Composable
internal fun KeyboardScrollColumn(
  compact: Boolean,
  scroll: ScrollState,
  modifier: Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  Column(
    (if (compact) Modifier.verticalScroll(scroll) else Modifier).then(modifier),
    content = content,
  )
}

internal expect fun editorDialogProperties(wide: Boolean): DialogProperties

@Composable internal expect fun keyboardGap(): Dp

@Composable expect fun PlainSheetNavigationBar()
