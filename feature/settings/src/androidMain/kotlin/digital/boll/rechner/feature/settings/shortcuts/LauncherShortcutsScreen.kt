/*
 * Copyright (c) 2027 Bolle - https://github.com/Bolle1987
 * This program is free software: you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation, version 3 of the License.
 * This program is distributed WITHOUT ANY WARRANTY. See <https://www.gnu.org/licenses/>.
 */
package digital.boll.rechner.feature.settings.shortcuts

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource as androidPainterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import digital.boll.rechner.core.common.ShortcutSelection
import digital.boll.rechner.core.datastore.UserPreferencesRepository
import digital.boll.rechner.core.navigation.addShortcut
import digital.boll.rechner.core.navigation.launcherShortcutActions
import digital.boll.rechner.core.navigation.launcherShortcutLimit
import digital.boll.rechner.core.navigation.mainDrawerItems
import digital.boll.rechner.core.navigation.publishLauncherShortcuts
import digital.boll.rechner.core.ui.EmptyScreen
import digital.boll.rechner.core.ui.LabelledIconButton
import digital.boll.rechner.core.ui.NavigateUpButton
import digital.boll.rechner.core.ui.SyllableText
import digital.boll.rechner.feature.settings.R
import digital.boll.rechner.feature.settings.components.LocalRowStyle
import digital.boll.rechner.feature.settings.components.SettingsGroup
import digital.boll.rechner.feature.settings.components.SettingsHint
import digital.boll.rechner.feature.settings.components.SettingsPage
import digital.boll.rechner.feature.settings.components.ToggleOrderList
import digital.boll.rechner.feature.settings.components.ToggleOrderPageRow
import digital.boll.rechner.feature.settings.components.cardLine
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.launcher_shortcuts_hint
import rechner.core.common.generated.resources.launcher_shortcuts_pin_hint
import rechner.core.common.generated.resources.launcher_shortcuts_title

@Composable
internal fun LauncherShortcutsRoute(navigateUp: () -> Unit) {
  val repository: UserPreferencesRepository = koinInject()
  val saved = repository.launcherShortcutsPrefs.collectAsStateWithLifecycle(null).value
  if (saved == null) return EmptyScreen()
  val context = LocalContext.current
  val graphite = repository.shortcutGraphitePrefs.collectAsStateWithLifecycle(null).value ?: return EmptyScreen()
  val maximum = launcherShortcutLimit(context)
  val available = launcherShortcutActions.map { it.id }
  var draft by remember { mutableStateOf(saved.normalized(available, maximum)) }
  var dragging by remember { mutableStateOf(false) }
  LaunchedEffect(saved, maximum) {
    if (!dragging) draft = saved.normalized(available, maximum)
  }
  val scope = rememberCoroutineScope()
  fun save(next: ShortcutSelection) {
    draft = next
    dragging = false
    scope.launch { repository.updateLauncherShortcuts(next) }
  }
  val pinnable =
    context.getSystemService(android.content.pm.ShortcutManager::class.java).isRequestPinShortcutSupported
  val pinLabel = context.getString(R.string.pin_to_home)
  val labels = launcherShortcutActions.associate { it.id to stringResource(it.label) }
  SettingsPage(
    title = stringResource(Res.string.launcher_shortcuts_title),
    navigationIcon = { NavigateUpButton(navigateUp) },
  ) {
    val cards = LocalRowStyle.current.cards
    SettingsGroup {
      ShortcutStyleOptions(graphite) { next ->
        scope.launch { repository.updateShortcutGraphite(next); publishLauncherShortcuts(context, draft, next) }
      }
    }
    SettingsGroup {
      Column {
        SyllableText(
          androidx.compose.ui.res.stringResource(R.string.shortcut_section_entries),
          MaterialTheme.typography.bodyLarge,
          Modifier.padding(horizontal = if (cards) 16.dp else 20.dp, vertical = 8.dp),
          MaterialTheme.colorScheme.onSurface,
        )
        ToggleOrderList(
          draft.order,
          modifier = Modifier.padding(bottom = if (cards) 6.dp else 0.dp),
          label = { labels.getValue(it) },
          checked = { it in draft.enabled },
          onCheckedChange = { id, checked -> save(draft.toggle(id, checked, maximum)) },
          onMove = { id, to ->
            dragging = true
            draft = draft.move(id, to)
          },
          selectable = { it in draft.enabled || draft.enabled.size < maximum },
          onMoveEnd = { save(draft) },
          minHeight = ToggleOrderPageRow,
          start = if (cards) 16.dp else 20.dp,
          row = { Modifier.cardLine(it > 0) },
          extra = { id ->
            val tool = mainDrawerItems.firstOrNull { it.topLevelRoute.routeId == id }
            if (tool != null && pinnable) {
              val pin = "$pinLabel: ${labels.getValue(id)}"
              LabelledIconButton(pin, { scope.launch { tool.addShortcut(context, graphite) } }) {
                Icon(androidPainterResource(R.drawable.ic_pin_to_home), pin)
              }
            }
          },
        )
      }
    }
    if (draft.order.size > maximum) {
      SettingsHint(androidx.compose.ui.res.stringResource(R.string.shortcut_maximum_hint, maximum))
    }
    if (pinnable) SettingsHint(stringResource(Res.string.launcher_shortcuts_pin_hint))
    SettingsHint(stringResource(Res.string.launcher_shortcuts_hint))
  }
}
