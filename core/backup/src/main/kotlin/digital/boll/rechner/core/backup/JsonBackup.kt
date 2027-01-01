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

package digital.boll.rechner.core.backup

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.util.AtomicFile
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.room.withTransaction
import digital.boll.rechner.core.database.DATABASE_NAME
import digital.boll.rechner.core.database.RechnerDatabaseAndroid
import digital.boll.rechner.core.database.TRIM_CALCULATOR_HISTORY
import digital.boll.rechner.core.datastore.DatastorePrefKeys
import digital.boll.rechner.core.datastore.USER_PREFERENCES
import digital.boll.rechner.core.datastore.UserPreferencesRepository
import digital.boll.rechner.core.theme.OwnScheme
import digital.boll.rechner.core.theme.decode
import digital.boll.rechner.core.theme.isOpaque
import java.io.File
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.util.concurrent.Executors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

internal const val MAX_JSON_BYTES = 64 * 1024 * 1024
private const val MAX_ROWS = 100_000
private const val MAX_TEXT = 1024 * 1024
private const val JSON_VERSION = 1

private data class Column(
  val name: String,
  val kind: String,
  val nullable: Boolean = false,
  val required: Boolean = false,
  val jsonName: String = name,
) {
  val default: Any? get() = if (nullable) null else if (kind == "text") "" else 0L
}

private data class Table(
  val name: String,
  val jsonName: String,
  val primary: String,
  val part: BackupPart,
  val columns: List<Column>,
)

private val tables = listOf(
  Table("units", "units", "unitId", BackupPart.UNITS, listOf(
    Column("unitId", "text"),
    Column("isFavorite", "boolean"),
    Column("pairedUnitId", "text", nullable = true),
    Column("frequency", "int"),
  )),
  Table("calculator_history", "calculatorHistory", "entityId", BackupPart.HISTORY, listOf(
    Column("entityId", "int"),
    Column("timestampMs", "time", jsonName = "timestamp"),
    Column("expression", "text", required = true),
    Column("result", "text", required = true),
  )),
  Table("time_zones", "timeZones", "id", BackupPart.TIME_ZONES, listOf(
    Column("id", "text"),
    Column("position", "int"),
    Column("label", "text"),
  )),
  Table("currency_rates", "currencyRates", "entityId", BackupPart.RATES, listOf(
    Column("entityId", "int"),
    Column("baseUnitId", "text", required = true),
    Column("dateEpochDay", "date", jsonName = "date"),
    Column("pairUnitId", "text", required = true),
    Column("pairUnitValue", "text", nullable = true),
  )),
  Table("converter_widget_unit_pair", "converterWidgetUnitPair", "id", BackupPart.WIDGETS, listOf(
    Column("id", "int"),
    Column("appWidgetId", "int", required = true),
    Column("unitFromId", "text", required = true),
    Column("unitToId", "text", required = true),
    Column("position", "int"),
  )),
  Table("tax_rates", "taxRates", "country", BackupPart.RATES, listOf(
    Column("country", "text"),
    Column("rate", "text", required = true),
    Column("fetchedAtMs", "time", jsonName = "fetchedAt"),
  )),
)
private val widgetIdColumn = tables.single { it.part == BackupPart.WIDGETS }.columns.indexOfFirst { it.name == "appWidgetId" }

private class Setting<T : Any>(
  val key: Preferences.Key<T>,
  val jsonName: String,
  val type: String,
  val readValue: (Any?) -> T?,
) {
  fun encode(preferences: Preferences, settings: JSONObject) {
    val value = preferences[key] ?: return
    settings.put(jsonName, JSONObject().put("type", type).put("value", if (value is Set<*>) JSONArray(value) else value))
  }

  fun decode(settings: JSONObject, preferences: MutablePreferences) {
    val field = settings.optJSONObject(jsonName) ?: return
    if (field.opt("type") != type) return
    readValue(field.opt("value"))?.let { preferences[key] = it }
  }
}

private fun booleanSetting(key: Preferences.Key<Boolean>, name: String) =
  Setting(key, name, "boolean") { it as? Boolean }

private fun stringSetting(key: Preferences.Key<String>, name: String) =
  Setting(key, name, "string") { value -> (value as? String)?.takeIf { it.length <= MAX_TEXT } }

private fun intSetting(key: Preferences.Key<Int>, name: String) =
  Setting(key, name, "int") { value -> integerOrNull(value)?.takeIf { it in Int.MIN_VALUE..Int.MAX_VALUE }?.toInt() }

private fun colorSetting(key: Preferences.Key<Int>, name: String) =
  intSetting(key, name).let { int -> Setting(key, name, int.type) { value -> int.readValue(value)?.takeIf(::isOpaque) } }

private fun composeColorSetting(key: Preferences.Key<Long>, name: String) =
  Setting(key, name, "long") { value -> integerOrNull(value)?.takeIf(::isComposeColor) }

private fun isComposeColor(value: Long): Boolean =
  value == UserPreferencesRepository.DEFAULT_CUSTOM_COLOR || value.toInt() == 0 && isOpaque((value ushr 32).toInt())

private fun schemesSetting(key: Preferences.Key<Set<String>>, name: String) =
  Setting(key, name, "strings") { value ->
    (value as? JSONArray)?.let { array -> (0 until array.length()).mapNotNull { array.opt(it) as? String } }
      ?.filter { it.length <= MAX_TEXT && OwnScheme.decode(it) != null }?.toSet()
  }

private val settingFields: List<Setting<*>> = listOf(
  booleanSetting(DatastorePrefKeys.KEY_SHORTCUT_GRAPHITE, "shortcutGraphite"),
  stringSetting(DatastorePrefKeys.KEY_SHORTCUT_ORDER, "shortcutOrder"),
  stringSetting(DatastorePrefKeys.KEY_ENABLED_SHORTCUTS, "enabledShortcuts"),
  stringSetting(DatastorePrefKeys.KEY_THEME, "theme"),
  booleanSetting(DatastorePrefKeys.KEY_DYNAMIC_THEME_ENABLED, "dynamicThemeEnabled"),
  stringSetting(DatastorePrefKeys.KEY_BACKGROUND, "background"),
  colorSetting(DatastorePrefKeys.KEY_OWN_BACKGROUND, "ownBackground"),
  stringSetting(DatastorePrefKeys.KEY_OWN_TEXT_SOURCE, "ownTextSource"),
  colorSetting(DatastorePrefKeys.KEY_OWN_TEXT, "ownText"),
  stringSetting(DatastorePrefKeys.KEY_OWN_PRIMARY_SOURCE, "ownPrimarySource"),
  colorSetting(DatastorePrefKeys.KEY_OWN_PRIMARY, "ownPrimary"),
  stringSetting(DatastorePrefKeys.KEY_OWN_SUBTITLE_SOURCE, "ownSubtitleSource"),
  colorSetting(DatastorePrefKeys.KEY_OWN_SUBTITLE, "ownSubtitle"),
  booleanSetting(DatastorePrefKeys.KEY_OWN_TITLES, "ownTitles"),
  booleanSetting(DatastorePrefKeys.KEY_OWN_PAGE_TITLES, "ownPageTitles"),
  booleanSetting(DatastorePrefKeys.KEY_PAGE_TITLES, "pageTitles"),
  schemesSetting(DatastorePrefKeys.KEY_OWN_SCHEMES, "ownSchemes"),
  booleanSetting(DatastorePrefKeys.KEY_OWN_COLORS_CONFIRMED, "ownColorsConfirmed"),
  stringSetting(DatastorePrefKeys.KEY_RECENT_COLORS, "recentColors"),
  booleanSetting(DatastorePrefKeys.KEY_COLOR_PALETTE, "colorPalette"),
  booleanSetting(DatastorePrefKeys.KEY_SETTINGS_LIST, "settingsList"),
  booleanSetting(DatastorePrefKeys.KEY_SETTINGS_ICONS, "settingsIcons"),
  booleanSetting(DatastorePrefKeys.KEY_MENU_ICONS, "menuIcons"),
  booleanSetting(DatastorePrefKeys.KEY_TITLE_DIVIDER, "titleDivider"),
  booleanSetting(DatastorePrefKeys.KEY_CHOICE_SHEET, "choiceSheet"),
  booleanSetting(DatastorePrefKeys.KEY_PORTRAIT_ONLY, "portraitOnly"),
  stringSetting(DatastorePrefKeys.KEY_REDUCE_MOTION, "reduceMotion"),
  composeColorSetting(DatastorePrefKeys.KEY_CUSTOM_COLOR, "customColor"),
  stringSetting(DatastorePrefKeys.KEY_STARTING_SCREEN, "startingScreen"),
  stringSetting(DatastorePrefKeys.KEY_MENU_TOOLS, "menuTools"),
  stringSetting(DatastorePrefKeys.KEY_HIDDEN_TOOLS, "hiddenTools"),
  booleanSetting(DatastorePrefKeys.KEY_VIBRATIONS_ENABLED, "vibrationsEnabled"),
  booleanSetting(DatastorePrefKeys.KEY_KEEP_SCREEN_ON, "keepScreenOn"),
  stringSetting(DatastorePrefKeys.KEY_SETTINGS_EXIT_DELAY, "settingsExitDelay"),
  booleanSetting(DatastorePrefKeys.KEY_DOUBLE_BACK_TO_EXIT, "doubleBackToExit"),
  booleanSetting(DatastorePrefKeys.KEY_PUBLIC_IP_CONSENT, "publicIpConsent"),
  booleanSetting(DatastorePrefKeys.KEY_CLOUD_BACKUP, "cloudBackup"),
  stringSetting(DatastorePrefKeys.KEY_KEYPAD_LAYOUT, "keypadLayout"),
  booleanSetting(DatastorePrefKeys.KEY_SQUARE_KEYS, "squareKeys"),
  stringSetting(DatastorePrefKeys.KEY_CLEAR_KEY_LABEL, "clearKeyLabel"),
  intSetting(DatastorePrefKeys.KEY_DIGITS_PRECISION, "digitsPrecision"),
  stringSetting(DatastorePrefKeys.KEY_GROUPING_SEPARATOR, "groupingSeparator"),
  stringSetting(DatastorePrefKeys.KEY_DECIMAL_SEPARATOR, "decimalSeparator"),
  booleanSetting(DatastorePrefKeys.KEY_INDIAN_GROUPING, "indianGrouping"),
  booleanSetting(DatastorePrefKeys.KEY_RADIAN_MODE, "radianMode"),
  booleanSetting(DatastorePrefKeys.KEY_PARTIAL_HISTORY_VIEW, "partialHistoryView"),
  booleanSetting(DatastorePrefKeys.KEY_STEPPED_PARTIAL_HISTORY_VIEW, "steppedPartialHistoryView"),
  booleanSetting(DatastorePrefKeys.KEY_OPEN_HISTORY_VIEW_BUTTON, "openHistoryViewButton"),
  booleanSetting(DatastorePrefKeys.KEY_INITIAL_PARTIAL_HISTORY_VIEW, "initialPartialHistoryView"),
  booleanSetting(DatastorePrefKeys.KEY_FRACTIONAL_OUTPUT, "fractionalOutput"),
  booleanSetting(DatastorePrefKeys.KEY_ADDITIONAL_BUTTONS, "additionalButtons"),
  booleanSetting(DatastorePrefKeys.KEY_INVERSE_MODE, "inverseMode"),
  stringSetting(DatastorePrefKeys.KEY_LATEST_LEFT_SIDE, "latestLeftSide"),
  stringSetting(DatastorePrefKeys.KEY_LATEST_RIGHT_SIDE, "latestRightSide"),
  stringSetting(DatastorePrefKeys.KEY_SHOWN_UNIT_GROUPS, "shownUnitGroups"),
  stringSetting(DatastorePrefKeys.KEY_UNIT_GROUP_ORDER, "unitGroupOrder"),
  booleanSetting(DatastorePrefKeys.KEY_UNIT_CONVERTER_FAVORITES_ONLY, "unitConverterFavoritesOnly"),
  booleanSetting(DatastorePrefKeys.KEY_UNIT_CONVERTER_FORMAT_TIME, "unitConverterFormatTime"),
  stringSetting(DatastorePrefKeys.KEY_UNIT_CONVERTER_SORTING, "unitConverterSorting"),
  stringSetting(DatastorePrefKeys.KEY_REGION_CURRENCY, "regionCurrency"),
  stringSetting(DatastorePrefKeys.KEY_REGION_TAX_RATE, "regionTaxRate"),
  stringSetting(DatastorePrefKeys.KEY_PERCENT_TAX_RATE, "percentTaxRate"),
).sortedBy { it.jsonName }

internal data class JsonContents(
  val sourceApp: String,
  val settings: Preferences?,
  val rows: Map<String, List<List<Any?>>>,
) {
  val parts: Set<BackupPart>
    get() = BackupPart.entries.filter { part ->
      if (part == BackupPart.SETTINGS) settings != null && settingFields.any { settings[it.key] != null }
      else tables.any { it.part == part && rows[it.name].orEmpty().isNotEmpty() }
    }.toSet()

  fun count(part: BackupPart): Int? = when (part) {
    BackupPart.HISTORY, BackupPart.UNITS, BackupPart.TIME_ZONES -> tables.filter { it.part == part }.sumOf { rows[it.name].orEmpty().size }
    BackupPart.WIDGETS -> rows["converter_widget_unit_pair"].orEmpty().map { it[widgetIdColumn] }.toSet().size
    BackupPart.SETTINGS, BackupPart.RATES -> null
  }

  fun only(parts: Set<BackupPart>) = JsonContents(
    sourceApp,
    settings.takeIf { BackupPart.SETTINGS in parts },
    rows.filterKeys { name -> tables.first { it.name == name }.part in parts },
  )
}

internal object JsonBackupFormat {
  fun encode(contents: JsonContents, check: () -> Unit = {}): ByteArray {
    val settings = JSONObject()
    contents.settings?.let { preferences -> settingFields.forEach { it.encode(preferences, settings) } }
    val database = JSONObject()
    tables.filter { it.name in contents.rows }.forEach { table ->
      val rows = JSONArray()
      contents.rows.getValue(table.name).forEach { values ->
        check()
        val row = JSONObject()
        table.columns.zip(values).forEach { (column, value) ->
          row.put(column.jsonName, when {
            value == null -> JSONObject.NULL
            column.kind == "boolean" -> (value as Number).toLong() != 0L
            column.kind == "time" -> Instant.ofEpochMilli((value as Number).toLong()).toString()
            column.kind == "date" -> LocalDate.ofEpochDay((value as Number).toLong()).toString()
            else -> value
          })
        }
        rows.put(row)
      }
      database.put(table.jsonName, rows)
    }
    val root = JSONObject().put("app", contents.sourceApp).put("version", JSON_VERSION)
      .put("backuptime", java.time.OffsetDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ssXXX")))
    if (contents.settings != null) root.put("settings", settings)
    check()
    val bytes = root.put("database", database).toString(2).toByteArray(Charsets.UTF_8)
    require(bytes.size <= MAX_JSON_BYTES) { "Backup too large" }
    return bytes
  }

  fun decode(bytes: ByteArray, check: () -> Unit = {}): JsonContents {
    require(bytes.size <= MAX_JSON_BYTES)
    val text = bytes.toString(Charsets.UTF_8)
    requireNestingLimit(text)
    val root = JSONObject(text)
    check()
    require(root.get("version") == JSON_VERSION)
    val app = root.get("app").also { require(it is String && it.isNotBlank() && it.length <= 255) } as String
    val prefs = root.optJSONObject("settings")?.let { settings ->
      mutablePreferencesOf().also { preferences ->
        settingFields.forEach { it.decode(settings, preferences) }
      }
    }
    val database = root.optJSONObject("database")
    val rows = tables.mapNotNull { table ->
      val array = database?.optJSONArray(table.jsonName) ?: return@mapNotNull null
      require(array.length() <= MAX_ROWS)
      val primary = table.columns.indexOfFirst { it.name == table.primary }
      val ids = HashSet<Any?>()
      val valuesByRow = (0 until array.length()).mapNotNull { index ->
        check()
        val row = array.opt(index) as? JSONObject ?: return@mapNotNull null
        val values = table.columns.mapIndexed { position, column ->
          runCatching { columnValue(column, row.opt(column.jsonName)) }.getOrElse {
            if (position == primary || column.required) return@mapNotNull null else column.default
          }
        }
        values.takeIf { ids.add(it[primary]) }
      }
      valuesByRow.takeIf { it.isNotEmpty() || array.length() == 0 }?.let { table.name to it }
    }.toMap()
    return JsonContents(app, prefs, rows)
  }
}

private fun requireNestingLimit(text: String) {
  var depth = 0; var quoted = false; var escaped = false
  text.forEach { char ->
    if (quoted) {
      if (escaped) escaped = false else if (char == '\\') escaped = true else if (char == '"') quoted = false
    } else when (char) {
      '"' -> quoted = true
      '{', '[' -> { depth++; require(depth <= 32) }
      '}', ']' -> depth--
    }
  }
}

private fun columnValue(column: Column, value: Any?): Any? =
  if (value == JSONObject.NULL) { require(column.nullable); null }
  else when (column.kind) {
    "boolean" -> { require(value is Boolean); if (value) 1L else 0L }
    "int" -> requireNotNull(integerOrNull(value)).also { require(it in Int.MIN_VALUE..Int.MAX_VALUE) }
    "time" -> { require(value is String); Instant.parse(value).toEpochMilli() }
    "date" -> { require(value is String); LocalDate.parse(value).toEpochDay() }
    else -> {
      require(value is String && value.length <= MAX_TEXT)
      if (column.name in listOf("pairUnitValue", "rate")) require(value.toBigDecimalOrNull() != null)
      value
    }
  }

private fun integerOrNull(value: Any?): Long? = when (value) {
  is Int -> value.toLong()
  is Long -> value
  else -> null
}

internal class JsonBackup(
  private val context: Context,
  private val preferences: DataStore<Preferences>,
  private val database: RechnerDatabaseAndroid,
) {
  private suspend fun snapshot(parts: Set<BackupPart> = BackupPart.entries.toSet(), check: () -> Unit = {}): JsonContents {
    val sql = database.openHelper.writableDatabase
    val rows = tables.filter { it.part in parts }.associate { table ->
      val values = mutableListOf<List<Any?>>()
      sql.query("SELECT ${table.columns.joinToString { "`${it.name}`" }} FROM `${table.name}` ORDER BY `${table.primary}`").use { cursor ->
        require(cursor.count <= MAX_ROWS)
        while (cursor.moveToNext()) {
          check()
          values += table.columns.mapIndexed { index, column ->
            if (cursor.isNull(index)) null else if (column.kind == "text") cursor.getString(index) else cursor.getLong(index)
          }
        }
      }
      table.name to values
    }
    val settings = if (BackupPart.SETTINGS in parts) preferences.data.first() else null
    return JsonContents(context.packageName, settings, rows)
  }

  suspend fun current(): JsonContents = database.withTransaction { snapshot() }

  suspend fun export(parts: Set<BackupPart> = BackupPart.entries.toSet(), check: () -> Unit = {}): ByteArray =
    database.withTransaction { JsonBackupFormat.encode(snapshot(parts, check), check) }

  suspend fun restore(backup: JsonContents, parts: Set<BackupPart>, approvedApp: String?) {
    if (backup.sourceApp != context.packageName && backup.sourceApp != approvedApp) throw BackupAppMismatch()
    val contents = backup.only(parts intersect backup.parts)
    withContext(NonCancellable + Dispatchers.IO) {
      val journal = recoveryFile(context)
      check(!journal.baseFile.exists()) { "An interrupted restore must be recovered first" }
      var previous: JsonContents? = null
      try {
        database.withTransaction {
          val original = snapshot()
          previous = original
          val output = journal.startWrite()
          try {
            val bytes = JsonBackupFormat.encode(original)
            JsonBackupFormat.decode(bytes)
            output.write(bytes)
            journal.finishWrite(output)
          } catch (error: Exception) { journal.failWrite(output); throw error }
          writeTables(contents) { query, args -> database.openHelper.writableDatabase.execSQL(query, args) }
          contents.settings?.let { settings -> preferences.updateData { settings } }
        }
        journal.delete()
        if (journal.baseFile.exists()) throw IOException("Could not commit restore")
      } catch (error: Exception) {
        try {
          previous?.let { old -> database.withTransaction {
            writeTables(old) { query, args -> database.openHelper.writableDatabase.execSQL(query, args) }
            old.settings?.let { settings -> preferences.updateData { settings } }
          } }
          journal.delete()
        }
        catch (rollback: Exception) { error.addSuppressed(rollback) }
        throw error
      }
    }
  }
}

private fun writeTables(contents: JsonContents, execute: (String, Array<Any?>) -> Unit) {
  tables.filter { it.name in contents.rows }.forEach { table ->
    execute("DELETE FROM `${table.name}`", emptyArray())
    val insert = "INSERT INTO `${table.name}` (${table.columns.joinToString { "`${it.name}`" }}) VALUES (${table.columns.joinToString { "?" }})"
    contents.rows.getValue(table.name).forEach { execute(insert, it.toTypedArray()) }
    if (table.part == BackupPart.HISTORY) execute(TRIM_CALCULATOR_HISTORY, emptyArray())
  }
}

private fun recoveryFile(context: Context) = AtomicFile(File(context.noBackupFilesDir, "restore.json"))

/** Must run before Koin creates either store. */
internal fun recoverJsonRestore(context: Context) {
  val journal = recoveryFile(context)
  if (!journal.baseFile.exists()) return
  val previous = journal.openRead().use { JsonBackupFormat.decode(it.readNBytes(MAX_JSON_BYTES + 1)) }
  val job = SupervisorJob()
  // An SQLite transaction belongs to its thread, so the code around updateData must resume on the same one.
  Executors.newSingleThreadExecutor().asCoroutineDispatcher().use { thread ->
    runBlocking(thread) {
      try {
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job),
          produceFile = { File(context.filesDir, "datastore/$USER_PREFERENCES.preferences_pb") })
        SQLiteDatabase.openDatabase(context.getDatabasePath(DATABASE_NAME).path, null, SQLiteDatabase.OPEN_READWRITE).use { sql ->
          sql.beginTransaction()
          try {
            writeTables(previous) { query, args -> sql.execSQL(query, args) }
            previous.settings?.let { settings -> store.updateData { settings } }
            sql.setTransactionSuccessful()
          } finally { sql.endTransaction() }
        }
        journal.delete()
      } finally { job.cancelAndJoin() }
    }
  }
}
