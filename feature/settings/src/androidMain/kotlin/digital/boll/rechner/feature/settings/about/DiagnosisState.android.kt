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

package digital.boll.rechner.feature.settings.about

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import digital.boll.rechner.core.backup.withFreshDocument
import digital.boll.rechner.core.common.Config
import digital.boll.rechner.core.common.Diagnosis
import digital.boll.rechner.core.ui.MessageDialog
import digital.boll.rechner.feature.settings.ExternalStart
import digital.boll.rechner.feature.settings.startExternal
import java.io.IOException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.diagnosis_error
import rechner.core.common.generated.resources.diagnosis_save
import rechner.core.common.generated.resources.diagnosis_saved
import rechner.core.common.generated.resources.external_open_denied
import rechner.core.common.generated.resources.no_file_picker

private enum class DiagnosisError(val text: StringResource) {
  SAVE(Res.string.diagnosis_error),
  NO_PICKER(Res.string.no_file_picker),
  DENIED(Res.string.external_open_denied),
}

@Composable
internal actual fun rememberDiagnosis(): DiagnosisState {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val version = "Build ${Config.VERSION_CODE} · " + buildTimeText()
  val savedText = stringResource(Res.string.diagnosis_saved)
  var error by rememberSaveable { mutableStateOf<DiagnosisError?>(null) }
  var unsaved by remember { mutableStateOf<Int?>(null) }
  LaunchedEffect(Unit) {
    val count = withContext(Dispatchers.IO) { Diagnosis.unsaved(context) }
    if (unsaved == null) unsaved = count
  }
  val launcher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
      if (uri == null) return@rememberLauncherForActivityResult
      scope.launch {
        val saved =
          withContext(Dispatchers.IO) {
            var newestCrash = 0L
            runCatching {
              val resolver = context.contentResolver
              resolver.withFreshDocument(uri) { target ->
                val report = Diagnosis.collect(context) { Diagnosis.header(context, "Rechner diagnosis", version) }
                resolver.openOutputStream(target, "wt")?.use { it.write(report.bytes) }
                  ?: throw IOException("Document unavailable")
                newestCrash = report.newest
              }
            }.isSuccess.also { if (it) Diagnosis.markSaved(context, newestCrash) }
          }
        if (saved) {
          unsaved = 0
          Toast.makeText(context, savedText, Toast.LENGTH_SHORT).show()
        } else {
          error = DiagnosisError.SAVE
        }
      }
    }
  return DiagnosisState(
    unsaved ?: 0,
    save = {
      val name = "Diagnose_Rechner_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy.MM.dd-HH.mm.ss")) + ".txt"
      when (startExternal { launcher.launch(name) }) {
        ExternalStart.OPENED -> Unit
        ExternalStart.MISSING -> error = DiagnosisError.NO_PICKER
        ExternalStart.BLOCKED -> error = DiagnosisError.DENIED
      }
    },
    messages = {
      error?.let {
        MessageDialog(stringResource(Res.string.diagnosis_save), stringResource(it.text)) { error = null }
      }
    },
  )
}
