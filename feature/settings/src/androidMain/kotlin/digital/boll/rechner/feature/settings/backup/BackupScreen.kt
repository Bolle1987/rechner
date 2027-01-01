/*
 * Unitto is a calculator for Android
 * Copyright (c) 2024-2025 Elshan Agaev
 * Copyright (c) 2027 Bolle (changes) - https://github.com/Bolle1987
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package digital.boll.rechner.feature.settings.backup

import android.text.format.Formatter
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import digital.boll.rechner.core.backup.BackupContents
import digital.boll.rechner.core.backup.BackupPart
import digital.boll.rechner.core.common.R as CommonR
import digital.boll.rechner.core.datastore.SettingsExitDelay
import digital.boll.rechner.core.navigation.KeepSettingsOpen
import digital.boll.rechner.core.navigation.LocalNavigator
import digital.boll.rechner.feature.settings.navigation.LauncherShortcutsRoute
import digital.boll.rechner.core.designsystem.icons.symbols.AppShortcut
import digital.boll.rechner.core.designsystem.icons.symbols.CleaningServices
import digital.boll.rechner.core.designsystem.icons.symbols.CloudUpload
import digital.boll.rechner.core.designsystem.icons.symbols.ExitToApp
import digital.boll.rechner.core.designsystem.icons.symbols.FileOpen
import digital.boll.rechner.core.designsystem.icons.symbols.KeyboardDoubleArrowLeft
import digital.boll.rechner.core.designsystem.icons.symbols.Lan
import digital.boll.rechner.core.designsystem.icons.symbols.Symbols
import digital.boll.rechner.core.designsystem.icons.symbols.Translate
import digital.boll.rechner.core.ui.ChoiceFrame
import digital.boll.rechner.core.ui.ChoiceNote
import digital.boll.rechner.core.ui.ChoiceOption
import digital.boll.rechner.core.ui.EmptyScreen
import digital.boll.rechner.core.ui.FileNameField
import digital.boll.rechner.core.ui.LocalChoiceSheet
import digital.boll.rechner.core.ui.MessageDialog
import digital.boll.rechner.core.ui.backupFileName
import digital.boll.rechner.core.ui.secondaryText
import digital.boll.rechner.core.ui.NavigateUpButton
import digital.boll.rechner.feature.settings.SettingsUIState
import digital.boll.rechner.feature.settings.SettingsViewModel
import digital.boll.rechner.feature.settings.ExternalStart
import digital.boll.rechner.feature.settings.startExternal
import digital.boll.rechner.feature.settings.about.AboutDialog
import digital.boll.rechner.feature.settings.about.crashCountText
import digital.boll.rechner.feature.settings.about.rememberDiagnosis
import digital.boll.rechner.feature.settings.components.BackupIcon
import digital.boll.rechner.feature.settings.components.BackupProgressDialog
import digital.boll.rechner.feature.settings.components.pageColor
import digital.boll.rechner.feature.settings.components.SearchPage
import digital.boll.rechner.feature.settings.components.SettingsGroup
import digital.boll.rechner.feature.settings.components.SettingsItem
import digital.boll.rechner.feature.settings.components.SettingsPage
import digital.boll.rechner.feature.settings.components.SettingsToggle
import java.text.NumberFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.about_app
import rechner.core.common.generated.resources.about_summary
import rechner.core.common.generated.resources.backup_part_history
import rechner.core.common.generated.resources.cloud_backup
import rechner.core.common.generated.resources.cloud_backup_text
import rechner.core.common.generated.resources.backup_part_rates
import rechner.core.common.generated.resources.backup_part_settings
import rechner.core.common.generated.resources.backup_part_time_zones
import rechner.core.common.generated.resources.backup_part_units
import rechner.core.common.generated.resources.backup_part_widgets
import rechner.core.common.generated.resources.common_next
import rechner.core.common.generated.resources.backup_cancelled
import rechner.core.common.generated.resources.backup_export
import rechner.core.common.generated.resources.backup_progress_bytes
import rechner.core.common.generated.resources.backup_progress_message
import rechner.core.common.generated.resources.common_cancel
import rechner.core.common.generated.resources.backup_export_text
import rechner.core.common.generated.resources.backup_failed
import rechner.core.common.generated.resources.backup_verification_failed
import rechner.core.common.generated.resources.backup_read_error
import rechner.core.common.generated.resources.backup_nothing_to_restore
import rechner.core.common.generated.resources.external_open_denied
import rechner.core.common.generated.resources.no_file_picker
import rechner.core.common.generated.resources.settings_clear_cache
import rechner.core.common.generated.resources.settings_language
import digital.boll.rechner.feature.settings.components.Summary
import rechner.core.common.generated.resources.common_ok
import rechner.core.common.generated.resources.home_always
import rechner.core.common.generated.resources.settings_exit_delay
import rechner.core.common.generated.resources.home_hour
import rechner.core.common.generated.resources.home_minutes
import rechner.core.common.generated.resources.home_never
import rechner.core.common.generated.resources.home_note
import rechner.core.common.generated.resources.double_back_to_exit
import rechner.core.common.generated.resources.settings_page_app
import rechner.core.common.generated.resources.settings_public_ip_consent
import rechner.core.common.generated.resources.settings_public_ip_consent_support
import rechner.core.common.generated.resources.backup_import
import rechner.core.common.generated.resources.backup_import_text
import rechner.core.common.generated.resources.diagnosis_short
import rechner.core.common.generated.resources.restore_failed
import rechner.core.common.generated.resources.restore_text
import rechner.core.common.generated.resources.restore_confirm
import rechner.core.common.generated.resources.launcher_shortcuts_title
import rechner.core.common.generated.resources.launcher_shortcuts_summary

@Composable
internal fun BackupRoute(navigateUpAction: () -> Unit) {
  val viewModel: BackupViewModel = koinViewModel()
  val settingsViewModel: SettingsViewModel = koinViewModel()
  val settings = settingsViewModel.uiState.collectAsStateWithLifecycle().value
  when (val uiState: BackupUIState = viewModel.uiState.collectAsStateWithLifecycle().value) {
    BackupUIState.Loading -> EmptyScreen()
    BackupUIState.InProgress -> {
      KeepSettingsOpen()
      BackupScreenInProgress()
    }
    is BackupUIState.Ready -> {
      if (settings !is SettingsUIState.Ready) return EmptyScreen()
      AppDataScreen(
        settings = settings,
        error = uiState.error,
        navigateUpAction = navigateUpAction,
        updateSettingsExitDelay = { settingsViewModel.updateSettingsExitDelay(it) },
        updateDoubleBack = { settingsViewModel.updateDoubleBackToExit(it) },
        updatePublicIpConsent = { settingsViewModel.updatePublicIpConsent(it) },
        updateCloudBackup = { settingsViewModel.updateCloudBackup(it) },
        clearCache = { settingsViewModel.clearCache() },
        viewModel = viewModel,
      )
    }
  }
}

@Composable
private fun AppDataScreen(
  settings: SettingsUIState.Ready,
  error: BackupError?,
  navigateUpAction: () -> Unit,
  updateSettingsExitDelay: (SettingsExitDelay) -> Unit,
  updateDoubleBack: (Boolean) -> Unit,
  updatePublicIpConsent: (Boolean) -> Unit,
  updateCloudBackup: (Boolean) -> Unit,
  clearCache: () -> Unit,
  viewModel: BackupViewModel,
) {
  val context = LocalContext.current
  val navigator = LocalNavigator.current
  val language = digital.boll.rechner.feature.settings.display.rememberAppLanguage()
  var aboutOpen by rememberSaveable { mutableStateOf(false) }
  val diagnosis = rememberDiagnosis()
  val saving by viewModel.saving.collectAsStateWithLifecycle()
  val reading by viewModel.reading.collectAsStateWithLifecycle()
  val progress by viewModel.backupProgress.status.collectAsStateWithLifecycle()
  val cancelMessage = stringResource(Res.string.backup_cancelled)
  if (saving || reading) KeepSettingsOpen()
  var cancelling by rememberSaveable(reading) { mutableStateOf(false) }
  fun cancelRead() {
    cancelling = true
    viewModel.cancelRead()
  }
  BackHandler(enabled = saving || reading) { if (reading) cancelRead() }
  if (reading) ReadingBackup(!cancelling, ::cancelRead)
  var backupParts by rememberSaveable(stateSaver = PartsSaver) { mutableStateOf(emptySet<BackupPart>()) }
  val backupLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(BACKUP_MIME_TYPE)) {
      uri ->
      val parts = backupParts
      backupParts = emptySet()
      if (uri != null && parts.isNotEmpty()) {
        viewModel.backup(context, uri, parts, cancelMessage)
      }
    }
  val restoreLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) viewModel.read(context, uri)
    }

  SettingsPage(
    title = stringResource(Res.string.settings_page_app),
    navigationIcon = {
      NavigateUpButton {
        if (reading) cancelRead() else if (!saving) navigateUpAction()
      }
    },
    searchPage = SearchPage.APP,
    actions = { digital.boll.rechner.feature.settings.AppInfoButton() },
  ) {
    SettingsGroup {
      SettingsItem(
        Symbols.AppShortcut,
        stringResource(Res.string.launcher_shortcuts_title),
        stringResource(Res.string.launcher_shortcuts_summary),
        subpage = true,
        onClick = { navigator.goTo(LauncherShortcutsRoute) },
      )
    }
    SettingsGroup {
      SettingsItem(
        Symbols.Translate,
        stringResource(Res.string.settings_language),
        language.name,
        Summary.VALUE,
        systemPage = true,
        onClick = language.openLanguageSettings,
      )
    }
    SettingsGroup {
      SettingsExitDelayChoice(settings.settingsExitDelay, updateSettingsExitDelay)
      SettingsToggle(
        Symbols.KeyboardDoubleArrowLeft,
        stringResource(Res.string.double_back_to_exit),
        null,
        settings.doubleBackToExit,
        onChange = updateDoubleBack,
      )
    }
    SettingsGroup {
      SettingsToggle(
        Symbols.Lan,
        stringResource(Res.string.settings_public_ip_consent),
        stringResource(Res.string.settings_public_ip_consent_support),
        settings.publicIpConsent,
        onChange = updatePublicIpConsent,
      )
    }
    SettingsGroup {
      SettingsToggle(
        Symbols.CloudUpload,
        stringResource(Res.string.cloud_backup),
        stringResource(Res.string.cloud_backup_text),
        settings.cloudBackup,
        onChange = updateCloudBackup,
      )
    }
    SettingsGroup {
      SettingsItem(
        BackupIcon,
        stringResource(Res.string.backup_export),
        stringResource(Res.string.backup_export_text),
        enabled = !saving && !reading,
        onClick = { viewModel.checkBackup(context) },
      )
      SettingsItem(
        Symbols.FileOpen,
        stringResource(Res.string.backup_import),
        stringResource(Res.string.backup_import_text),
        enabled = !saving && !reading,
        onClick = {
          when (startExternal { restoreLauncher.launch(arrayOf(BACKUP_MIME_TYPE)) }) {
            ExternalStart.OPENED -> Unit
            ExternalStart.MISSING -> viewModel.pickerFailed(BackupError.NO_PICKER_RESTORE)
            ExternalStart.BLOCKED -> viewModel.pickerFailed(BackupError.PICKER_DENIED_RESTORE)
          }
        },
      )
    }
    SettingsGroup {
      SettingsItem(
        Symbols.CleaningServices,
        stringResource(Res.string.settings_clear_cache),
        null,
        enabled = settings.cacheSize > 0,
        onClick = clearCache,
      )
    }
    SettingsGroup {
      val crashes = crashCountText(diagnosis)
      SettingsItem(
        null,
        stringResource(Res.string.about_app),
        stringResource(Res.string.about_summary) + " · " + (if (crashes == null) stringResource(Res.string.diagnosis_short) else ""),
        summaryEnd = crashes,
        onClick = { aboutOpen = true },
      )
    }
  }

  progress?.let { status ->
    val fraction = if (status.total == 0) 0f else status.completed.toFloat() / status.total
    val wholePercent = if (status.total == 0) 0 else (status.completed * 100L / status.total).toInt()
    val count = if (status.total == 0) "" else stringResource(
      Res.string.backup_progress_bytes,
      Formatter.formatShortFileSize(context, status.completed.toLong()),
      Formatter.formatShortFileSize(context, status.total.toLong()),
    )
    val percent = if (status.total == 0) "" else
      NumberFormat.getPercentInstance(context.resources.configuration.locales[0]).format(wholePercent / 100.0)
    BackupProgressDialog(
      title = stringResource(Res.string.backup_export),
      message = stringResource(Res.string.backup_progress_message),
      count = count,
      percent = percent,
      progress = fraction,
      cancelLabel = stringResource(Res.string.common_cancel),
      onCancel = viewModel.backupProgress::cancel,
      cancelEnabled = status.canCancel,
    )
  }

  viewModel.backupChoice.collectAsStateWithLifecycle().value?.let { check ->
    BackupDialog(check, onDismiss = { viewModel.backupChoice.value = null }) { parts, file ->
      viewModel.backupChoice.value = null
      backupParts = parts
      when (startExternal { backupLauncher.launch(file) }) {
        ExternalStart.OPENED -> Unit
        ExternalStart.MISSING -> {
          backupParts = emptySet()
          viewModel.pickerFailed(BackupError.NO_PICKER_BACKUP)
        }
        ExternalStart.BLOCKED -> {
          backupParts = emptySet()
          viewModel.pickerFailed(BackupError.PICKER_DENIED_BACKUP)
        }
      }
    }
  }

  viewModel.restoreChoice.collectAsStateWithLifecycle().value?.let { contents ->
    RestoreDialog(contents, onDismiss = { viewModel.restoreChoice.value = null }) { parts ->
      viewModel.restore(context, contents, parts)
    }
  }

  if (aboutOpen) {
    AboutDialog(diagnosis, onDismiss = { aboutOpen = false })
  }
  diagnosis.messages()

  if (error != null) {
    val (title, text) =
      when (error) {
        BackupError.BACKUP -> Res.string.backup_export to Res.string.backup_failed
        BackupError.VERIFICATION -> Res.string.backup_export to Res.string.backup_verification_failed
        BackupError.INVALID -> Res.string.backup_import to Res.string.backup_read_error
        BackupError.NOTHING_TO_RESTORE -> Res.string.backup_import to Res.string.backup_nothing_to_restore
        BackupError.RESTORE -> Res.string.backup_import to Res.string.restore_failed
        BackupError.NO_PICKER_BACKUP -> Res.string.backup_export to Res.string.no_file_picker
        BackupError.NO_PICKER_RESTORE -> Res.string.backup_import to Res.string.no_file_picker
        BackupError.PICKER_DENIED_BACKUP -> Res.string.backup_export to Res.string.external_open_denied
        BackupError.PICKER_DENIED_RESTORE -> Res.string.backup_import to Res.string.external_open_denied
      }
    MessageDialog(stringResource(title), stringResource(text)) { viewModel.dismissError() }
  }
}

@Composable
private fun SettingsExitDelayChoice(current: SettingsExitDelay, onChange: (SettingsExitDelay) -> Unit) {
  val title = stringResource(Res.string.settings_exit_delay)
  val labels = mapOf(
    SettingsExitDelay.ALWAYS to stringResource(Res.string.home_always),
    SettingsExitDelay.FIVE to stringResource(Res.string.home_minutes, 5),
    SettingsExitDelay.FIFTEEN to stringResource(Res.string.home_minutes, 15),
    SettingsExitDelay.THIRTY to stringResource(Res.string.home_minutes, 30),
    SettingsExitDelay.HOUR to stringResource(Res.string.home_hour),
    SettingsExitDelay.NEVER to stringResource(Res.string.home_never),
  )
  var pending by rememberSaveable { mutableStateOf<String?>(null) }
  SettingsItem(Symbols.ExitToApp, title, labels.getValue(current), Summary.VALUE, onClick = { pending = current.code })
  SettingsExitDelay.entries.firstOrNull { it.code == pending }?.let { choice ->
    ChoiceFrame(
      title,
      onDismiss = { pending = null },
      confirm = {
        TextButton(onClick = { onChange(choice); pending = null }) {
          Text(stringResource(Res.string.common_ok))
        }
      },
    ) {
      ChoiceNote(stringResource(Res.string.home_note), top = 0.dp, bottom = 8.dp)
      labels.forEach { (delay, label) ->
        ChoiceOption(choice == delay, { pending = delay.code }) { Text(label) }
      }
    }
  }
}

private val PartsSaver =
  Saver<Set<BackupPart>, List<String>>(
    save = { parts -> parts.map { it.code } },
    restore = { codes -> BackupPart.entries.filterTo(LinkedHashSet()) { it.code in codes } },
  )

@Composable
private fun BackupDialog(
  check: BackupContents,
  onDismiss: () -> Unit,
  onContinue: (Set<BackupPart>, file: String) -> Unit,
) {
  var chosen by rememberSaveable(check, stateSaver = PartsSaver) { mutableStateOf(check.parts) }
  val suggested = rememberSaveable(check) { "Export_Rechner_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy.MM.dd-HH.mm.ss")) }
  var name by rememberSaveable(check) { mutableStateOf(suggested) }
  ChoiceFrame(
    stringResource(Res.string.backup_export),
    onDismiss,
    confirm = {
      TextButton(onClick = { onContinue(chosen, backupFileName(name, suggested, "json")) }, enabled = chosen.isNotEmpty()) {
        Text(stringResource(Res.string.common_next))
      }
    },
    footer = { FileNameField(name, { name = it }, suggested, Modifier.fillMaxWidth().padding(top = 12.dp)) },
  ) {
    BackupPartChoices(check, chosen) { chosen = it }
  }
}

@Composable
private fun RestoreDialog(contents: BackupContents, onDismiss: () -> Unit, onRestore: (Set<BackupPart>) -> Unit) {
  var chosen by rememberSaveable(contents, stateSaver = PartsSaver) { mutableStateOf(contents.parts) }
  val context = LocalContext.current
  val otherApp = contents.sourceApp != context.packageName
  ChoiceFrame(
    if (otherApp) context.getString(CommonR.string.backup_wrong_app) else stringResource(Res.string.backup_import),
    onDismiss,
    confirm = {
      TextButton(onClick = { onRestore(chosen) }, enabled = chosen.isNotEmpty()) {
        Text(if (otherApp) context.getString(CommonR.string.backup_wrong_app_import) else stringResource(Res.string.restore_confirm))
      }
    },
  ) {
    if (otherApp) {
      val side = if (LocalChoiceSheet.current) 16.dp else 0.dp
      Text(
        context.getString(CommonR.string.backup_wrong_app_message, contents.sourceApp, context.packageName),
        Modifier.padding(start = side, end = side, bottom = 8.dp),
      )
    }
    BackupPartChoices(contents, chosen, showMissing = true) { chosen = it }
    ChoiceNote(stringResource(Res.string.restore_text))
  }
}

@Composable
private fun BackupPartChoices(
  contents: BackupContents,
  chosen: Set<BackupPart>,
  showMissing: Boolean = false,
  onChosen: (Set<BackupPart>) -> Unit,
) {
  val grey = secondaryText()
  BackupPart.entries.filter { showMissing || it in contents.parts }.forEach { part ->
    val available = part in contents.parts
    ChoiceOption(part in chosen, { onChosen(if (part in chosen) chosen - part else chosen + part) }, multiple = true, enabled = available) {
      val name = stringResource(part.label)
      val count = if (available) contents.count(part) else null
      val countText = when {
        count == null -> null
        part == BackupPart.HISTORY -> NumberFormat.getIntegerInstance(LocalConfiguration.current.locales[0]).format(count)
        else -> count.toString()
      }
      Text(buildAnnotatedString {
        append(name)
        if (countText != null) withStyle(SpanStyle(color = grey)) { append("\u00A0($countText)") }
      })
    }
  }
}

private val BackupPart.label: StringResource
  get() = when (this) {
    BackupPart.SETTINGS -> Res.string.backup_part_settings
    BackupPart.HISTORY -> Res.string.backup_part_history
    BackupPart.UNITS -> Res.string.backup_part_units
    BackupPart.TIME_ZONES -> Res.string.backup_part_time_zones
    BackupPart.WIDGETS -> Res.string.backup_part_widgets
    BackupPart.RATES -> Res.string.backup_part_rates
  }

@Composable
private fun ReadingBackup(cancelEnabled: Boolean, onCancel: () -> Unit) {
  var visible by rememberSaveable { mutableStateOf(false) }
  LaunchedEffect(Unit) {
    delay(300)
    visible = true
  }
  if (visible) {
    CompositionLocalProvider(LocalChoiceSheet provides false) {
      ChoiceFrame(
        title = stringResource(Res.string.backup_import),
        onDismiss = onCancel,
        dismissEnabled = cancelEnabled,
      ) {
        LinearProgressIndicator(Modifier.fillMaxWidth())
      }
    }
  }
}

@Composable
private fun BackupScreenInProgress() {
  BackHandler {}
  Scaffold(contentColor = MaterialTheme.colorScheme.onSurface, containerColor = pageColor()) { padding ->
    Box(modifier = Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
      CircularWavyProgressIndicator()
    }
  }
}

private const val BACKUP_MIME_TYPE = "application/json"
