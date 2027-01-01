/*
 * Unitto is a calculator for Android
 * Copyright (c) 2023-2025 Elshan Agaev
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

package digital.boll.rechner.core.navigation

import android.app.PendingIntent
import android.app.PendingIntent.FLAG_IMMUTABLE
import android.content.Context
import android.content.Intent
import android.content.ComponentName
import android.content.pm.ShortcutManager
import android.os.PersistableBundle
import digital.boll.rechner.core.common.Config
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.core.net.toUri
import co.touchlab.kermit.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.jetbrains.compose.resources.getString
import digital.boll.rechner.core.common.ShortcutSelection
import rechner.core.common.generated.resources.Res
import rechner.core.common.generated.resources.body_mass_title
import rechner.core.common.generated.resources.calculator_title
import rechner.core.common.generated.resources.converter_title
import rechner.core.common.generated.resources.date_calculator_title
import rechner.core.common.generated.resources.geometry_title
import rechner.core.common.generated.resources.network_title
import rechner.core.common.generated.resources.percent_title
import rechner.core.common.generated.resources.time_zone_title

actual val mainDrawerItems: List<DrawerItem> by lazy {
  listOf(
    CalculatorDrawerItem,
    ConverterDrawerItem,
    PercentDrawerItem,
    DateCalculatorDrawerItem,
    TimeZonesDrawerItem,
    NetworkDrawerItem,
    GeometryDrawerItem,
    BodyMassDrawerItem,
  )
}

fun launcherShortcutLimit(context: Context): Int =
  minOf(4, context.getSystemService(ShortcutManager::class.java).maxShortcutCountPerActivity)

suspend fun publishLauncherShortcuts(context: Context, selection: ShortcutSelection, graphite: Boolean): Boolean = withContext(Dispatchers.IO) {
  launcherPublishMutex.withLock {
    val actions = launcherShortcutActions.associateBy { it.id }
    val shortcuts = selection.activeIds(launcherShortcutLimit(context)).mapIndexedNotNull { rank, id ->
      val action = actions[id] ?: return@mapIndexedNotNull null
      val shortcut = action.shortcut() ?: return@mapIndexedNotNull null
      shortcutInfoCompat(context, action.route, shortcut, rank, graphite)
    }
    runCatching {
      val current = ShortcutManagerCompat.getDynamicShortcuts(context).sortedBy { it.rank }
      val unchanged = current.size == shortcuts.size && current.zip(shortcuts).all { (old, fresh) -> old.sameAs(fresh) }
      val published = unchanged || ShortcutManagerCompat.setDynamicShortcuts(context, shortcuts)
      val actionsByAndroidId = launcherShortcutActions.associateBy { it.route.routeId }
      val pins = ShortcutManagerCompat.getShortcuts(context, ShortcutManagerCompat.FLAG_MATCH_PINNED)
        .filter { it.id in actionsByAndroidId && !it.isImmutable && (it.extras?.getBoolean(EXTRA_SHORTCUT_GRAPHITE) != graphite ||
          it.extras?.getLong(EXTRA_APP_BUILD) != Config.BUILD_TIME) }
        .mapNotNull { old ->
          val action = actionsByAndroidId.getValue(old.id)
          action.shortcut()?.let { shortcutInfoCompat(context, action.route, it, old.rank, graphite) }
        }
      if (pins.isNotEmpty()) ShortcutManagerCompat.updateShortcuts(context, pins)
      published
    }.getOrDefault(false)
  }
}

private fun LauncherShortcutAction.shortcut(): Shortcut? =
  if (route == SettingsStartRoute) Shortcut(label, label, R.mipmap.ic_shortcut_settings)
  else mainDrawerItems.firstOrNull { it.topLevelRoute.routeId == route.routeId }?.let(::generateShortcut)

private fun ShortcutInfoCompat.sameAs(fresh: ShortcutInfoCompat): Boolean =
  id == fresh.id && rank == fresh.rank && shortLabel.toString() == fresh.shortLabel.toString() &&
    longLabel?.toString() == fresh.longLabel?.toString() && activity == fresh.activity &&
    intent.filterEquals(fresh.intent) &&
    extras?.getLong(EXTRA_APP_BUILD) == fresh.extras?.getLong(EXTRA_APP_BUILD) &&
    extras?.getBoolean(EXTRA_SHORTCUT_GRAPHITE) == fresh.extras?.getBoolean(EXTRA_SHORTCUT_GRAPHITE) &&
    extras?.getInt(EXTRA_ICON_FOREGROUND) == fresh.extras?.getInt(EXTRA_ICON_FOREGROUND) &&
    extras?.getInt(EXTRA_ICON_BACKGROUND) == fresh.extras?.getInt(EXTRA_ICON_BACKGROUND) &&
    extras?.getInt(EXTRA_ICON_ACCENT) == fresh.extras?.getInt(EXTRA_ICON_ACCENT)

private val launcherPublishMutex = Mutex()

/** Tries to pin shortcut. Does nothing if [Shortcut] can't be generated. */
suspend fun DrawerItem.addShortcut(context: Context, graphite: Boolean) {
  val drawerItem = this@addShortcut
  val shortcut = generateShortcut(drawerItem) ?: return
  val shortcutCompat = shortcutInfoCompat(context, drawerItem.topLevelRoute, shortcut, graphite = graphite)
  val shortCutIntent = ShortcutManagerCompat.createShortcutResultIntent(context, shortcutCompat)

  try {
    ShortcutManagerCompat.requestPinShortcut(
      context,
      shortcutCompat,
      PendingIntent.getBroadcast(context, 0, shortCutIntent, FLAG_IMMUTABLE).intentSender,
    )
  } catch (e: Exception) {
    Logger.e(e, tag = TAG) { "addShortcut: Failed to pin shortcut" }
  }
}

private fun generateShortcut(drawerItem: DrawerItem): Shortcut? {
  return when (drawerItem) {
    BodyMassDrawerItem ->
      Shortcut(
        Res.string.body_mass_title,
        Res.string.body_mass_title,
        R.drawable.ic_shortcut_body_mass,
      )
    CalculatorDrawerItem ->
      Shortcut(
        Res.string.calculator_title,
        Res.string.calculator_title,
        R.drawable.ic_shortcut_calculator,
      )
    ConverterDrawerItem ->
      Shortcut(
        Res.string.converter_title,
        Res.string.converter_title,
        R.drawable.ic_shortcut_unit_converter,
      )
    DateCalculatorDrawerItem ->
      Shortcut(
        Res.string.date_calculator_title,
        Res.string.date_calculator_title,
        R.drawable.ic_shortcut_date_calculator,
      )
    TimeZonesDrawerItem ->
      Shortcut(
        Res.string.time_zone_title,
        Res.string.time_zone_title,
        R.drawable.ic_shortcut_time_zone,
      )
    PercentDrawerItem ->
      Shortcut(Res.string.percent_title, Res.string.percent_title, R.drawable.ic_shortcut_percent)
    GeometryDrawerItem ->
      Shortcut(Res.string.geometry_title, Res.string.geometry_title, R.drawable.ic_shortcut_geometry)
    NetworkDrawerItem ->
      Shortcut(Res.string.network_title, Res.string.network_title, R.drawable.ic_shortcut_network)
    SettingsDrawerItem -> null
  }
}

private suspend fun shortcutInfoCompat(
  context: Context,
  graphRoute: TopLevelRoute,
  shortcut: Shortcut,
  rank: Int = 0,
  graphite: Boolean,
) =
  ShortcutInfoCompat.Builder(context, graphRoute.routeId)
    .setShortLabel(getString(shortcut.shortcutShortLabel))
    .setLongLabel(getString(shortcut.shortcutLongLabel))
    .setIcon(IconCompat.createWithResource(context, ShortcutIconStyle.resource(shortcut.shortcutDrawable, graphite)))
    .setActivity(ComponentName(context.packageName, "digital.boll.rechner.MainActivity"))
    .setRank(rank)
    .setExtras(PersistableBundle().apply {
      putLong(EXTRA_APP_BUILD, Config.BUILD_TIME)
      putBoolean(EXTRA_SHORTCUT_GRAPHITE, graphite)
      putInt(EXTRA_ICON_FOREGROUND, context.getColor(digital.boll.rechner.core.common.R.color.ic_shortcut_foreground))
      putInt(EXTRA_ICON_BACKGROUND, context.getColor(digital.boll.rechner.core.common.R.color.ic_shortcut_background))
      putInt(EXTRA_ICON_ACCENT, context.getColor(digital.boll.rechner.core.common.R.color.ic_shortcut_accent))
    })
    .setIntent(Intent(Intent.ACTION_VIEW, deepLink(graphRoute).toUri()).setComponent(ComponentName(context.packageName, "digital.boll.rechner.MainActivity")))
    .build()

private const val TAG = "DrawerItem"
private const val EXTRA_APP_BUILD = "digital.boll.rechner.extra.APP_BUILD"
private const val EXTRA_SHORTCUT_GRAPHITE = "digital.boll.rechner.extra.SHORTCUT_GRAPHITE"
private const val EXTRA_ICON_FOREGROUND = "digital.boll.rechner.extra.ICON_FOREGROUND"
private const val EXTRA_ICON_BACKGROUND = "digital.boll.rechner.extra.ICON_BACKGROUND"
private const val EXTRA_ICON_ACCENT = "digital.boll.rechner.extra.ICON_ACCENT"
