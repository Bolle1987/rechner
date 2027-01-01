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

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLengthReject
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.designsystem.icons.symbols.Delete
import digital.boll.rechner.core.designsystem.icons.symbols.MoreVert
import digital.boll.rechner.core.designsystem.icons.symbols.Palette
import digital.boll.rechner.core.designsystem.icons.symbols.Share
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.designsystem.icons.symbols.Upload
import digital.boll.rechner.core.theme.ColorSource
import digital.boll.rechner.core.theme.OwnColors
import digital.boll.rechner.core.theme.OwnScheme
import digital.boll.rechner.core.theme.READABLE_CONTRAST
import digital.boll.rechner.core.theme.SchemeLine
import digital.boll.rechner.core.theme.contrast
import digital.boll.rechner.core.theme.freeName
import digital.boll.rechner.core.theme.ownColorScheme
import digital.boll.rechner.core.theme.shownPrimary
import digital.boll.rechner.core.theme.shownSubtitle
import digital.boll.rechner.core.theme.shownText
import digital.boll.rechner.core.theme.standardSubtitle
import digital.boll.rechner.core.theme.standardText
import digital.boll.rechner.core.theme.systemPrimary
import digital.boll.rechner.core.theme.toLine
import digital.boll.rechner.core.ui.AnchoredMenu
import digital.boll.rechner.core.ui.ChoiceFrame
import digital.boll.rechner.core.ui.ChoiceList
import digital.boll.rechner.core.ui.ChoiceOption
import digital.boll.rechner.core.ui.ConfirmDialog
import digital.boll.rechner.core.ui.EditorDialog
import digital.boll.rechner.core.ui.showWholeWhenFocused
import digital.boll.rechner.core.ui.IconMenuItem
import digital.boll.rechner.core.ui.LabelledIconButton
import digital.boll.rechner.core.ui.LocalMenuIcons
import digital.boll.rechner.core.ui.LocalChoiceSheet
import digital.boll.rechner.core.ui.SecondaryText
import digital.boll.rechner.feature.settings.components.RenameIcon
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.common_cancel
import rechner.core.common.generated.resources.common_delete
import rechner.core.common.generated.resources.common_more_options
import rechner.core.common.generated.resources.common_save
import rechner.core.common.generated.resources.common_share
import rechner.core.common.generated.resources.import_action
import rechner.core.common.generated.resources.own_background
import rechner.core.common.generated.resources.own_like_background
import rechner.core.common.generated.resources.own_like_text
import rechner.core.common.generated.resources.own_low_contrast
import rechner.core.common.generated.resources.own_primary
import rechner.core.common.generated.resources.own_scheme
import rechner.core.common.generated.resources.own_scheme_custom
import rechner.core.common.generated.resources.own_scheme_delete
import rechner.core.common.generated.resources.own_scheme_delete_text
import rechner.core.common.generated.resources.own_scheme_empty
import rechner.core.common.generated.resources.own_scheme_import
import rechner.core.common.generated.resources.own_scheme_incomplete
import rechner.core.common.generated.resources.own_scheme_name
import rechner.core.common.generated.resources.own_scheme_rename
import rechner.core.common.generated.resources.own_scheme_save
import rechner.core.common.generated.resources.own_scheme_taken
import rechner.core.common.generated.resources.own_scheme_text
import rechner.core.common.generated.resources.own_scheme_text_wrong
import rechner.core.common.generated.resources.own_subtitle
import rechner.core.common.generated.resources.own_text
import rechner.core.common.generated.resources.own_use_primary
import rechner.core.common.generated.resources.own_use_standard
import rechner.core.common.generated.resources.own_use_system
import rechner.core.common.generated.resources.settings_dark_mode
import rechner.core.common.generated.resources.settings_light_mode
import kotlinx.coroutines.flow.drop

private const val TOO_SIMILAR = 1.5f

internal enum class OwnColorPart(val title: StringResource) {
  TEXT(Res.string.own_text), BACKGROUND(Res.string.own_background), PRIMARY(Res.string.own_primary), SUBTITLE(Res.string.own_subtitle)
}

@Composable
internal fun OwnColorDialog(
  part: OwnColorPart,
  own: OwnColors,
  recent: List<Int>,
  startPalette: Boolean,
  onPalette: (Boolean) -> Unit,
  onRecent: (Int) -> Unit,
  onConfirm: (OwnColors) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val choices = when (part) {
    OwnColorPart.TEXT -> listOf(Triple(ColorSource.STANDARD, Res.string.own_use_standard, standardText(own.background)))
    OwnColorPart.BACKGROUND -> emptyList()
    OwnColorPart.PRIMARY -> listOf(Triple(ColorSource.STANDARD, Res.string.own_use_system, systemPrimary(context, own)))
    OwnColorPart.SUBTITLE -> listOf(
      Triple(ColorSource.STANDARD, Res.string.own_use_standard, standardSubtitle(own)),
      Triple(ColorSource.PRIMARY, Res.string.own_use_primary, own.shownPrimary(context)),
    )
  }
  val (first, firstSource) = when (part) {
    OwnColorPart.TEXT -> own.shownText() to own.textSource
    OwnColorPart.BACKGROUND -> Color(own.background) to ColorSource.OWN
    OwnColorPart.PRIMARY -> own.shownPrimary(context) to own.primarySource
    OwnColorPart.SUBTITLE -> own.shownSubtitle(context) to own.subtitleSource
  }
  val against = when (part) {
    OwnColorPart.TEXT -> Color(own.background)
    OwnColorPart.BACKGROUND -> if (own.textSource == ColorSource.OWN) Color(own.text) else null
    else -> null
  }
  var pageTitles by rememberSaveable { mutableStateOf(own.pageTitles) }
  ColorDialog(
    stringResource(part.title), first.toArgb(), recent, startPalette, onPalette, onRecent,
    onConfirm = { color, check ->
      val source = check?.let { choices[it].first } ?: ColorSource.OWN
      onConfirm(
        when (part) {
          OwnColorPart.TEXT -> own.copy(textSource = source, text = color)
          OwnColorPart.BACKGROUND -> own.copy(background = color)
          OwnColorPart.PRIMARY -> own.copy(primarySource = source, primary = color, pageTitles = pageTitles)
          OwnColorPart.SUBTITLE -> own.copy(subtitleSource = source, subtitle = color)
        },
      )
    },
    onDismiss = onDismiss,
    checks = choices.map { (_, label, color) -> stringResource(label) to color.toArgb() },
    firstCheck = choices.indexOfFirst { it.first == firstSource }.takeIf { it >= 0 },
    note = { color, check ->
      val ratio = if (against == null || check != null) READABLE_CONTRAST else contrast(Color(color), against)
      when {
        ratio < TOO_SIMILAR -> ColorNote(stringResource(if (part == OwnColorPart.TEXT) Res.string.own_like_background else Res.string.own_like_text), blocks = true)
        ratio < READABLE_CONTRAST -> ColorNote(stringResource(Res.string.own_low_contrast))
        else -> null
      }
    },
    extra = if (part == OwnColorPart.PRIMARY) ({ PageTitlesCheck(pageTitles) { pageTitles = it } }) else null,
  )
}

@Composable
internal fun OwnSchemeDialog(
  own: OwnColors,
  schemes: List<OwnScheme>,
  onSelect: (OwnColors) -> Unit,
  onSchemes: (List<OwnScheme>) -> Unit,
  sample: String = stringResource(Res.string.own_text),
  onDismiss: () -> Unit,
) {
  var renaming by rememberSaveable { mutableStateOf<String?>(null) }
  var deleting by rememberSaveable { mutableStateOf<String?>(null) }
  var importing by rememberSaveable { mutableStateOf<String?>(null) }
  val context = LocalContext.current
  val sheet = LocalChoiceSheet.current
  val line: @Composable () -> Unit = { HorizontalDivider(Modifier.padding(horizontal = if (sheet) 16.dp else 0.dp, vertical = 8.dp)) }
  val fixed = fixedSchemes()
  val selectedIndex = fixed.indexOfFirst { it.colors.looksLike(own) }.takeIf { it >= 0 }
    ?: schemes.indexOfFirst { it.colors.looksLike(own) }.let { if (it < 0) -1 else fixed.size + it }
  val importIndex = fixed.size + schemes.size
  ChoiceFrame(stringResource(Res.string.own_scheme), onDismiss, scrollContent = false) {
    ChoiceList(
      count = importIndex + 1,
      selectedIndex = selectedIndex,
      key = { index ->
        when {
          index < fixed.size -> index
          index == importIndex -> -1
          else -> schemes[index - fixed.size].name
        }
      },
    ) { index ->
      if (index == importIndex) {
        line()
        Row(
          Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(role = Role.Button) { importing = copiedScheme(context) }
            .heightIn(min = if (sheet) 52.dp else 48.dp).padding(horizontal = if (sheet) 16.dp else 0.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Symbols.Upload, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
          Text(stringResource(Res.string.import_action) + "…", Modifier.padding(start = 12.dp))
        }
      } else if (index < fixed.size) {
        val scheme = fixed[index]
        ChoiceOption(index == selectedIndex, { onSelect(scheme.colors); onDismiss() }) { Text(scheme.name) }
      } else {
        val scheme = schemes[index - fixed.size]
        if (index == fixed.size) line()
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(Modifier.weight(1f)) {
            ChoiceOption(index == selectedIndex, { onSelect(scheme.colors); onDismiss() }) { Text(scheme.name) }
          }
          Box {
            var menu by remember { mutableStateOf(false) }
            LabelledIconButton(stringResource(Res.string.common_more_options), onClick = { menu = true }) {
              Icon(Symbols.MoreVert, stringResource(Res.string.common_more_options))
            }
            AnchoredMenu(menu, { menu = false }, MaterialTheme.colorScheme.surfaceContainerHigh) {
              IconMenuItem(leadingIcon = if (LocalMenuIcons.current) ({ Icon(RenameIcon, null) }) else null, text = { Text(stringResource(Res.string.own_scheme_rename) + "…") }, onClick = { menu = false; renaming = scheme.name })
              IconMenuItem(leadingIcon = if (LocalMenuIcons.current) ({ Icon(Symbols.Share, null) }) else null, text = { Text(stringResource(Res.string.common_share) + "…") }, onClick = { menu = false; shareText(context, scheme.toLine()) })
              IconMenuItem(leadingIcon = if (LocalMenuIcons.current) ({ Icon(Symbols.Delete, null) }) else null, text = { Text(stringResource(Res.string.common_delete) + "…") }, onClick = { menu = false; deleting = scheme.name })
            }
          }
        }
      }
    }
  }
  importing?.let { copied ->
    SchemeImportDialog(copied, own, schemes, sample, { importing = null }) { onSchemes(schemes + it) }
  }
  renaming?.let { old ->
    OwnSchemeNameDialog(old, schemes, { renaming = null }) { name ->
      onSchemes(schemes.map { if (it.name == old) it.copy(name = name) else it })
    }
  }
  deleting?.let { name ->
    ConfirmDialog(
      stringResource(Res.string.own_scheme_delete), stringResource(Res.string.own_scheme_delete_text, name), stringResource(Res.string.common_delete),
      { onSchemes(schemes.filter { it.name != name }) },
    ) { deleting = null }
  }
}

private fun copiedScheme(context: Context): String {
  val clip = context.getSystemService(ClipboardManager::class.java).primaryClip ?: return ""
  return (0 until clip.itemCount).firstNotNullOfOrNull { index -> clip.getItemAt(index).text?.let { SchemeLine.find(it.toString())?.text } }.orEmpty()
}

@Composable
private fun takenNames(schemes: List<OwnScheme>): List<String> =
  fixedSchemes().map { it.name } + stringResource(Res.string.own_scheme_custom) + schemes.map { it.name }

private fun nameError(name: String, taken: List<String>): StringResource? = when {
  name.isEmpty() -> Res.string.own_scheme_empty
  taken.any { it.equals(name, ignoreCase = true) } -> Res.string.own_scheme_taken
  else -> null
}

@Composable
private fun SchemeImportDialog(
  copied: String, own: OwnColors, schemes: List<OwnScheme>, sample: String, onDismiss: () -> Unit, onImport: (OwnScheme) -> Unit,
) {
  val taken = takenNames(schemes)
  val text = rememberTextFieldState(copied)
  val source = text.text.toString()
  val found = remember(source) { SchemeLine.find(source) }
  val name = key(source) { rememberTextFieldState(found?.let { freeName(it.name, taken) }.orEmpty()) }
  var checked by rememberSaveable(source, name.text.toString()) { mutableStateOf(false) }
  val error = if (checked) nameError(name.text.toString().trim(), taken) else null
  val colors = found?.colors(own)
  val wrong = found == null && text.text.isNotBlank()
  val ratio = colors?.let { contrast(it.shownText(), Color(it.background)) } ?: 0f
  val nameArea = remember { BringIntoViewRequester() }
  LaunchedEffect(error) {
    if (error != null) {
      withFrameNanos {}
      nameArea.bringIntoView()
    }
  }
  EditorDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(Res.string.own_scheme_import)) },
    text = {
      val density = LocalDensity.current
      val insets = WindowInsets.safeDrawing
      val available = LocalWindowInfo.current.containerSize.height - insets.getTop(density) - insets.getBottom(density)
      val compact = available < with(density) { 240.dp.roundToPx() }
      val lines = if (compact) 2 else 3
      Column {
        OutlinedTextField(
          state = text,
          modifier = Modifier.fillMaxWidth().showWholeWhenFocused().padding(top = if (compact) 8.dp else 0.dp),
          label = { Text(stringResource(Res.string.own_scheme_text)) },
          lineLimits = TextFieldLineLimits.MultiLine(lines, lines),
          isError = wrong,
          supportingText = if (wrong) ({ Text(stringResource(Res.string.own_scheme_text_wrong)) }) else null,
          keyboardOptions = KeyboardOptions(autoCorrectEnabled = false),
        )
        if (found != null && colors != null) {
          if (!found.complete) SecondaryText(stringResource(Res.string.own_scheme_incomplete), Modifier.padding(top = 12.dp))
          if (ratio < READABLE_CONTRAST) SecondaryText(stringResource(Res.string.own_low_contrast), Modifier.padding(top = 12.dp))
          SchemePreview(colors, sample, Modifier.padding(vertical = 12.dp))
          OutlinedTextField(
            state = name,
            modifier = Modifier.fillMaxWidth().bringIntoViewRequester(nameArea),
            inputTransformation = InputTransformation.maxLengthReject(OwnScheme.NAME_MAX_LENGTH),
            label = { Text(stringResource(Res.string.own_scheme_name)) },
            lineLimits = TextFieldLineLimits.SingleLine,
            isError = error != null,
            supportingText = error?.let { { Text(stringResource(it)) } },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
          )
        }
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.common_cancel)) } },
    confirmButton = {
      TextButton(
        onClick = {
          val trimmed = name.text.toString().trim()
          if (nameError(trimmed, taken) != null) checked = true
          else if (colors != null) {
            onImport(OwnScheme(trimmed, colors))
            onDismiss()
          }
        },
        enabled = ratio >= TOO_SIMILAR,
      ) { Text(stringResource(Res.string.import_action)) }
    },
  )
}

@Composable
private fun SchemePreview(colors: OwnColors, sample: String, modifier: Modifier) {
  val context = LocalContext.current
  val scheme = remember(colors) { ownColorScheme(context, colors) }
  val subtitle = remember(colors) { colors.shownSubtitle(context) }
  Box(
    modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(scheme.background)
      .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)).padding(8.dp),
  ) {
    Row(
      Modifier.fillMaxWidth().background(scheme.surfaceContainerHigh, RoundedCornerShape(12.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Column(Modifier.weight(1f)) {
        Text(sample, color = scheme.onSurface, style = MaterialTheme.typography.titleSmall)
        Text(stringResource(Res.string.own_subtitle), color = subtitle, style = MaterialTheme.typography.bodyMedium)
      }
      Icon(Symbols.Palette, null, Modifier.align(Alignment.CenterVertically), tint = scheme.primary)
    }
  }
}

@Composable
internal fun OwnSchemeNameDialog(current: String?, schemes: List<OwnScheme>, onDismiss: () -> Unit, onName: (String) -> Unit) {
  val name = rememberTextFieldState(current.orEmpty(), TextRange(0, current.orEmpty().length))
  var checked by rememberSaveable { mutableStateOf(false) }
  val taken = takenNames(schemes.filter { it.name != current })
  val error = if (checked) nameError(name.text.toString().trim(), taken) else null
  LaunchedEffect(name) { snapshotFlow { name.text.toString() }.drop(1).collect { checked = false } }
  EditorDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(if (current == null) Res.string.own_scheme_save else Res.string.own_scheme_rename)) },
    text = {
      val focus = remember { FocusRequester() }
      LaunchedEffect(Unit) { focus.requestFocus() }
      OutlinedTextField(
        state = name,
        modifier = Modifier.fillMaxWidth().focusRequester(focus),
        inputTransformation = InputTransformation.maxLengthReject(OwnScheme.NAME_MAX_LENGTH),
        label = { Text(stringResource(Res.string.own_scheme_name)) },
        lineLimits = TextFieldLineLimits.SingleLine,
        isError = error != null,
        supportingText = error?.let { { Text(stringResource(it)) } },
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
      )
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.common_cancel)) } },
    confirmButton = {
      TextButton(onClick = {
        val trimmed = name.text.toString().trim()
        if (nameError(trimmed, taken) != null) checked = true
        else {
          onName(trimmed)
          onDismiss()
        }
      }) { Text(stringResource(Res.string.common_save)) }
    },
  )
}

@Composable
internal fun fixedSchemes(): List<OwnScheme> = listOf(
  OwnScheme(stringResource(Res.string.settings_light_mode), OwnColors.LIGHT),
  OwnScheme(stringResource(Res.string.settings_dark_mode), OwnColors.DARK),
)
