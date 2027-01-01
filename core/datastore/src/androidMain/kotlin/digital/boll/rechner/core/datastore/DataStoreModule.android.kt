/*
 * Unitto is a calculator for Android
 * Copyright (c) 2022-2025 Elshan Agaev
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

package digital.boll.rechner.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.PreferencesFileSerializer
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import kotlinx.coroutines.runBlocking
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.lazyModule

const val USER_PREFERENCES = "settings"

val dataStoreModule = lazyModule {
  single<DataStore<Preferences>> {
    PreferenceDataStoreFactory.create(
      corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
      produceFile = { androidContext().preferencesDataStoreFile(USER_PREFERENCES) },
    )
  }

  factory<UserPreferencesRepository> { UserPreferencesRepositoryImpl(dataStore = get()) }
}

fun cloudBackupEnabled(context: Context): Boolean {
  val file = context.preferencesDataStoreFile(USER_PREFERENCES)
  if (!file.exists()) return UserPreferencesRepository.Defaults.DEFAULT_CLOUD_BACKUP
  val preferences = runCatching { file.inputStream().use { runBlocking { PreferencesFileSerializer.readFrom(it) } } }.getOrNull()
  return preferences?.get(DatastorePrefKeys.KEY_CLOUD_BACKUP) ?: UserPreferencesRepository.Defaults.DEFAULT_CLOUD_BACKUP
}
