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

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import digital.boll.rechner.core.database.converters.Converters

@Database(
  version = 1,
  exportSchema = true,
  entities =
    [
      UnitsEntity::class,
      CalculatorHistoryEntity::class,
      TimeZoneEntity::class,
      CurrencyRatesEntity::class,
      ConverterWidgetUnitPairEntity::class,
      TaxRatesEntity::class,
    ],
)
@TypeConverters(Converters::class)
abstract class RechnerDatabaseAndroid : RoomDatabase() {
  abstract fun unitsDao(): UnitsDao

  abstract fun calculatorHistoryDao(): CalculatorHistoryDao

  abstract fun timeZoneDao(): TimeZoneDao

  abstract fun currencyRatesDao(): CurrencyRatesDao

  abstract fun converterWidgetUnitsPairDao(): ConverterWidgetUnitPairDao

  abstract fun taxRatesDao(): TaxRatesDao
}
