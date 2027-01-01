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

import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import digital.boll.rechner.core.ui.BackHandler
import digital.boll.rechner.core.ui.SyllableText
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.em
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import digital.boll.rechner.core.common.Config
import digital.boll.rechner.core.licenses.ThirdParty
import digital.boll.rechner.core.ui.rememberLinkOpener
import digital.boll.rechner.core.ui.secondaryText
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.about_author
import rechner.core.common.generated.resources.about_donate
import rechner.core.common.generated.resources.about_donate_url
import rechner.core.common.generated.resources.about_feedback
import rechner.core.common.generated.resources.about_release
import rechner.core.common.generated.resources.about_privacy
import rechner.core.common.generated.resources.app_name
import rechner.core.common.generated.resources.common_back
import rechner.core.common.generated.resources.common_close
import rechner.core.common.generated.resources.diagnosis_save
import rechner.core.common.generated.resources.licenses
import rechner.core.common.generated.resources.licenses_currency_api
import rechner.core.common.generated.resources.licenses_tedb
import rechner.core.common.generated.resources.settings_licenses_based_on
import rechner.core.common.generated.resources.settings_licenses_gpl_notice
import rechner.core.common.generated.resources.settings_licenses_libraries
import rechner.core.common.generated.resources.settings_licenses_source
import rechner.core.common.generated.resources.settings_licenses_texts
import rechner.core.common.generated.resources.settings_version_info

private const val SOURCE_URL = "https://github.com/Bolle1987/rechner"

private class License(
  val name: String,
  val author: String,
  val license: String,
  val url: String,
  val description: StringResource? = null,
)

/** The project this app is derived from. */
private val upstream = License("Unitto", "Elshan Agaev", "GPLv3", "https://github.com/sadellie/unitto")

private val dataUse =
  mapOf(
    "currency-api" to Res.string.licenses_currency_api,
    "Taxes in Europe Database (TEDB)" to Res.string.licenses_tedb,
  )

// Libraries and data from the licenses module, in its order.
private val libraries =
  ThirdParty.allThirdParty().map { License(it.name, it.author, it.license, it.website, dataUse[it.name]) }

@Composable
internal fun AboutDialog(diagnosis: DiagnosisState, onDismiss: () -> Unit) {
  var showLicenses by rememberSaveable { mutableStateOf(false) }
  BottomCardDialog(
    onDismiss = onDismiss,
    start =
      if (showLicenses) {
        stringResource(Res.string.common_back) to { showLicenses = false }
      } else {
        stringResource(Res.string.licenses) to { showLicenses = true }
      },
    end = stringResource(Res.string.common_close) to onDismiss,
    showLicenses = showLicenses,
  ) {
    BackHandler(enabled = showLicenses) { showLicenses = false }
    if (showLicenses) LicensesContent() else AboutContent(diagnosis)
  }
}

@Composable
private fun AboutContent(diagnosis: DiagnosisState) {
  val linkOpener = rememberLinkOpener()
  val linkStyle = TextLinkStyles(SpanStyle(color = MaterialTheme.colorScheme.primary))
  val authorLabel = stringResource(Res.string.about_author)
  val author = buildAnnotatedString {
    append("$authorLabel ")
    withLink(
      LinkAnnotation.Clickable(tag = "author", styles = linkStyle) { linkOpener.launch(Config.AUTHOR_LINK) }
    ) {
      append("Bolle")
    }
  }
  // The donation page has a German and an English anchor, picked by the app language.
  val donateUrl = stringResource(Res.string.about_donate_url)
  val donateLabel = stringResource(Res.string.about_donate)
  val privacyLabel = stringResource(Res.string.about_privacy)
  val sendFeedback = rememberFeedbackSender()
  val feedbackLabel = stringResource(Res.string.about_feedback)
  val crashes = crashCountText(diagnosis)
  val diagnosisLabel =
    stringResource(Res.string.diagnosis_save) + if (crashes == null) "" else " · $crashes"
  Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
    Row(
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      AboutIcon()
      Column {
        Text(
          stringResource(Res.string.app_name),
          style = AboutSizes.text.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
        )
        Text(
          author,
          style = AboutSizes.text.copy(fontSize = 13.sp),
          autoSize = TextAutoSize.StepBased(9.75.sp, 13.sp, 0.25.sp),
          maxLines = 1,
          color = secondaryText(),
        )
      }
    }
    AboutCard(12.dp) {
      val version = stringResource(Res.string.about_release, installedVersion())
      val build = stringResource(Res.string.settings_version_info, Config.VERSION_CODE)
      Text(
        buildAnnotatedString {
          append(version)
          withStyle(SpanStyle(fontSize = 0.85.em, fontWeight = FontWeight.Normal)) {
            append(" ($build)")
          }
        },
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp),
        style = AboutSizes.text.copy(fontWeight = FontWeight.SemiBold),
        autoSize = TextAutoSize.StepBased(8.sp, 16.sp, 0.25.sp),
        maxLines = 1,
      )
    }
    AboutCard(18.dp) {
      AboutLink(
        donateLabel,
        "M3 5h14v8a6 6 0 0 1-6 6H9a6 6 0 0 1-6-6z M17 6h2a3 3 0 0 1 0 6h-2 M3 22h15",
        first = true,
      ) { linkOpener.launch(donateUrl) }
      AboutLink(
        feedbackLabel.substringAfter(' '),
        "M3 5h18v14H3z M3 6l9 7 9-7",
      ) { sendFeedback() }
      AboutLink(
        diagnosisLabel,
        "M6 8h12v7a6 6 0 0 1-12 0z M9 8V7a3 3 0 0 1 6 0v1 M9 5L7 3M15 5l2-2 " +
          "M3 9h3 M3 14h3 M3 19l3-1 M18 9h3 M18 14h3 M18 18l3 1 M10 12h4 M10 16h4",
      ) { diagnosis.save() }
      AboutLink(
        privacyLabel,
        "M5 10h14v11H5z M8 10V7a4 4 0 0 1 8 0v3 M12 14v3",
      ) { linkOpener.launch(Config.PRIVACY_LINK) }
    }
  }
}

@Composable
private fun aboutCardColor() =
  if (MaterialTheme.colorScheme.surface.luminance() > MaterialTheme.colorScheme.onSurface.luminance()) Color(0xFFFBFBFB) else Color(0xFF191A20)

@Composable
private fun AboutIcon() {
  val tile = aboutCardColor()
  val symbols = if (tile.luminance() > 0.5f) tile else Color(0xFFE3E2E8)
  val accent = launcherAccent()
  Canvas(Modifier.size(AppIconSize).clip(RoundedCornerShape(12.dp)).background(tile)) {
    val unit = size.width / 72f
    val origin = (9.576f - 18f) * unit
    translate(origin, origin) {
      scale(0.925f * unit, pivot = Offset.Zero) {
        val key = Size(26f, 26f)
        val corner = CornerRadius(6f)
        val gray = Color(0xFF4A4956)
        drawRoundRect(accent, Offset(21f, 21f), key, corner)
        drawRoundRect(gray, Offset(49f, 21f), key, corner)
        drawRoundRect(gray, Offset(21f, 49f), key, corner)
        drawRoundRect(gray, Offset(49f, 49f), key, corner)
        drawLine(tile, Offset(28f, 34f), Offset(40f, 34f), 3.5f, StrokeCap.Round)
        drawLine(tile, Offset(34f, 28f), Offset(34f, 40f), 3.5f, StrokeCap.Round)
        drawLine(symbols, Offset(56f, 34f), Offset(68f, 34f), 3.5f, StrokeCap.Round)
        drawLine(symbols, Offset(29.5f, 57.5f), Offset(38.5f, 66.5f), 3.5f, StrokeCap.Round)
        drawLine(symbols, Offset(29.5f, 66.5f), Offset(38.5f, 57.5f), 3.5f, StrokeCap.Round)
        drawLine(symbols, Offset(56f, 62f), Offset(68f, 62f), 3.5f, StrokeCap.Round)
        drawCircle(symbols, 2.2f, Offset(62f, 56.5f))
        drawCircle(symbols, 2.2f, Offset(62f, 67.5f))
      }
    }
  }
}

@Composable
private fun AboutCard(radius: Dp, content: @Composable ColumnScope.() -> Unit) {
  Column(
    Modifier.fillMaxWidth().clip(RoundedCornerShape(radius)).background(aboutCardColor()),
    content = content,
  )
}

@Composable
private fun AboutLink(label: String, pathData: String, first: Boolean = false, onClick: () -> Unit) {
  Column {
    if (!first) {
      HorizontalDivider(
        Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant,
      )
    }
    Row(
      Modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = 54.dp)
        .padding(horizontal = 15.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      val path = remember(pathData) { PathParser().parsePathString(pathData).toPath() }
      val accent = MaterialTheme.colorScheme.primary
      Canvas(Modifier.size(22.dp)) {
        scale(size.width / 24f, pivot = Offset.Zero) {
          drawPath(path, accent, style = Stroke(1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
      }
      SyllableText(label, AboutSizes.text.copy(fontSize = 14.sp))
    }
  }
}

@Suppress("MagicNumber")
private object AboutSizes {
  val text: TextStyle
    @Composable
    get() =
      TextStyle(
        fontSize = 16.sp,
        fontFamily = MaterialTheme.typography.bodyLarge.fontFamily,
      )

  val button: TextStyle
    @Composable
    get() =
      TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
        fontWeight = FontWeight.Medium,
        fontFamily = MaterialTheme.typography.labelLarge.fontFamily,
      )
  val buttonHeight = 48.dp
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BottomCardDialog(
  onDismiss: () -> Unit,
  start: Pair<String, () -> Unit>,
  end: Pair<String, () -> Unit>,
  showLicenses: Boolean,
  content: @Composable ColumnScope.() -> Unit,
) {
  BasicAlertDialog(onDismissRequest = onDismiss) {
    DialogAtBottom()
    val colors = MaterialTheme.colorScheme
    Surface(
      shape = AlertDialogDefaults.shape,
      border = BorderStroke(1.dp, lerp(colors.surfaceContainerHigh, colors.outline, 0.5f)),
      color = colors.surfaceContainerHigh,
      contentColor = colors.onSurface,
      tonalElevation = 0.dp,
    ) {
      val aboutScroll = rememberScrollState()
      Column(Modifier.padding(top = if (showLicenses) 24.dp else 20.dp)) {
        Column(
          Modifier.weight(1f, fill = false)
            .fillMaxWidth()
            .verticalScroll(if (showLicenses) rememberScrollState() else aboutScroll)
            .padding(horizontal = if (showLicenses) 24.dp else 14.dp),
          content = content,
        )
        val buttons = ButtonDefaults.textButtonColors(contentColor = colors.onSurface)
        Row(
          Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val half = Modifier.weight(1f).heightIn(min = AboutSizes.buttonHeight)
          TextButton(onClick = start.second, modifier = half, colors = buttons) {
            Text(start.first, style = AboutSizes.button)
          }
          VerticalDivider(Modifier.height(20.dp), color = colors.outlineVariant)
          TextButton(onClick = end.second, modifier = half, colors = buttons) {
            Text(end.first, style = AboutSizes.button)
          }
        }
      }
    }
  }
}

@Composable
private fun ColumnScope.LicensesContent() {
  Text(
    stringResource(Res.string.licenses),
    style = MaterialTheme.typography.titleLarge,
    modifier = Modifier.padding(start = 12.dp, bottom = 4.dp),
  )
  Column {
    LicenseHeader(stringResource(Res.string.settings_licenses_based_on))
    LicenseGroup {
      LicenseItem(upstream, first = true)
      LicenseRow(first = false, onClick = null) { GplNotice() }
    }
    LicenseHeader(stringResource(Res.string.settings_licenses_texts))
    LicenseGroup {
      val line = lerp(licenseGroupColor(), MaterialTheme.colorScheme.outline, 0.4f)
      LicenseText("GNU GPLv3", "gpl_3_0.txt")
      HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = line)
      LicenseText("Apache License 2.0", "apache_2_0.txt")
      HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = line)
      LicenseText("MPL 2.0 · Public Suffix List", "mpl_2_0.txt")
      HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = line)
      LicenseText("BSD-3-Clause · Protocol Buffers", "protobuf_bsd.txt")
      HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = line)
      LicenseText("MIT · ipify, big-math, MaterialKolor, SLF4J", "mit.txt")
      HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = line)
      LicenseText("CC0 1.0 · currency-api", "cc0.txt")
      HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = line)
      LicenseText("CC BY 4.0 · TEDB", "ccby.txt")
    }
    LicenseHeader(stringResource(Res.string.settings_licenses_libraries))
    LicenseGroup {
      libraries.forEachIndexed { index, license -> LicenseItem(license, first = index == 0) }
    }
  }
}

@Composable
private fun GplNotice() {
  val linkOpener = rememberLinkOpener()
  val linkColor = MaterialTheme.colorScheme.primary
  val text = stringResource(Res.string.settings_licenses_gpl_notice)
  val source = stringResource(Res.string.settings_licenses_source)
  val notice =
    remember(text, source, linkColor, linkOpener) {
      val styles = TextLinkStyles(SpanStyle(color = linkColor))
      buildAnnotatedString {
        append(text)
        append(" ")
        withLink(LinkAnnotation.Clickable(tag = "source", styles = styles) { linkOpener.launch(SOURCE_URL) }) {
          append(source)
        }
      }
    }
  Text(notice, style = MaterialTheme.typography.bodyMedium)
}

private const val MIN_WRAPPED_LINE_LENGTH = 48

private fun licenseDisplayText(source: String): String {
  val item = Regex("""^(?:[*•-] |(?:[a-z]|[ivx]+|[0-9]+)[.)] |Copyright |https?://|Version |[~*=-]{2})""")
  val spaces = Regex("""[ \t]+""")
  return buildString {
    var wrap = false
    for (raw in source.trim().lineSequence()) {
      val line = raw.trim().replace(spaces, " ")
      if (isNotEmpty()) {
        append(if (wrap && line.isNotEmpty() && !item.containsMatchIn(line)) ' ' else '\n')
      }
      append(line)
      wrap = line.length >= MIN_WRAPPED_LINE_LENGTH && !line.startsWith("Copyright ") &&
        line.any { it.isLetter() }
    }
  }
}

@Composable
private fun LicenseText(name: String, file: String) {
  var expanded by rememberSaveable { mutableStateOf(false) }
  val accent = MaterialTheme.colorScheme.primary
  Row(
    Modifier.fillMaxWidth().clickable { expanded = !expanded }
      .heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = accent)
    val arrow = remember {
      PathParser().parsePathString("M10 6 8.59 7.41 13.17 12l-4.58 4.59L10 18l6-6z").toPath()
    }
    Canvas(Modifier.size(24.dp)) {
      val unit = size.width / 24f
      scale(if (expanded) -1f else 1f, 1f) {
        scale(unit, pivot = Offset.Zero) { drawPath(arrow, accent) }
      }
    }
  }
  if (expanded) {
    val text by produceState("", file) {
      value = licenseDisplayText(Res.readBytes("files/licenses/$file").decodeToString())
    }
    Text(
      text,
      Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
      style = MaterialTheme.typography.bodyMedium,
    )
  }
}

@Composable
private fun LicenseHeader(text: String) {
  Text(
    text,
    style = MaterialTheme.typography.titleSmall,
    color = MaterialTheme.colorScheme.onSurface,
    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
  )
}

@Composable
private fun LicenseGroup(content: @Composable ColumnScope.() -> Unit) {
  Column(
    Modifier.fillMaxWidth()
      .clip(RoundedCornerShape(24.dp))
      .background(licenseGroupColor()),
    content = content,
  )
}

@Composable
private fun licenseGroupColor(): Color {
  val colors = MaterialTheme.colorScheme
  return if (colors.surface.luminance() > colors.onSurface.luminance()) colors.surfaceContainerLowest else colors.surfaceContainerHighest
}

@Composable
private fun LicenseRow(first: Boolean, onClick: (() -> Unit)?, content: @Composable ColumnScope.() -> Unit) {
  val line = lerp(licenseGroupColor(), MaterialTheme.colorScheme.outline, 0.4f)
  Column(
    Modifier.fillMaxWidth()
      .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
      .drawWithContent {
        drawContent()
        if (!first) drawLine(line, Offset(16.dp.toPx(), 0f), Offset(size.width - 16.dp.toPx(), 0f), 1.dp.toPx())
      }
      .heightIn(min = 72.dp)
      .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.Center,
    content = content,
  )
}

@Composable
private fun LicenseItem(license: License, first: Boolean) {
  val linkOpener = rememberLinkOpener()
  LicenseRow(first = first, onClick = { linkOpener.launch(license.url) }) {
    Text("${license.name} (${license.license})", style = MaterialTheme.typography.bodyLarge)
    Text(
      license.author,
      style = MaterialTheme.typography.bodyMedium,
      color = secondaryText(),
    )
    license.description?.let {
      Text(stringResource(it), style = MaterialTheme.typography.bodyMedium, color = secondaryText())
    }
  }
}

/** Moves the window of the surrounding dialog to the bottom of the screen. */
@Composable internal expect fun DialogAtBottom()

@Composable internal expect fun rememberFeedbackSender(): () -> Unit

@Composable
internal fun buildTimeText(): String = remember { formatBuildTime(Config.BUILD_TIME) }

internal expect fun formatBuildTime(epochMillis: Long): String

private val AppIconSize = 56.dp

@Composable internal expect fun launcherAccent(): Color

@Composable
internal expect fun installedVersion(): String
