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

package digital.boll.rechner.core.database

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.lazyModule

const val DATABASE_NAME = "rechner.db"

val rechnerDatabaseModule = lazyModule {
  single<RechnerDatabaseAndroid> {
    val appContext = androidContext()
    Room.databaseBuilder(
        appContext.applicationContext,
        RechnerDatabaseAndroid::class.java,
        DATABASE_NAME,
      )
      .addCallback(object : RoomDatabase.Callback() {
        override fun onOpen(db: SupportSQLiteDatabase) {
          db.execSQL(TRIM_CALCULATOR_HISTORY)
        }
      })
      .build()
  }
  factory<UnitsDao> { get<RechnerDatabaseAndroid>().unitsDao() }
  factory<CalculatorHistoryDao> { get<RechnerDatabaseAndroid>().calculatorHistoryDao() }
  factory<TimeZoneDao> { get<RechnerDatabaseAndroid>().timeZoneDao() }
  factory<CurrencyRatesDao> { get<RechnerDatabaseAndroid>().currencyRatesDao() }
  factory<ConverterWidgetUnitPairDao> { get<RechnerDatabaseAndroid>().converterWidgetUnitsPairDao() }
  factory<TaxRatesDao> { get<RechnerDatabaseAndroid>().taxRatesDao() }
}
