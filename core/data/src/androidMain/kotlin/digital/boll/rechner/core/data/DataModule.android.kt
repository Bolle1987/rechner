/*
 * Unitto is a calculator for Android
 * Copyright (c) 2023-2026 Elshan Agaev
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

package digital.boll.rechner.core.data

import digital.boll.rechner.core.data.calculator.CalculatorHistoryRepository
import digital.boll.rechner.core.data.calculator.CalculatorHistoryRepositoryImpl
import digital.boll.rechner.core.data.converter.UnitConverterRepository
import digital.boll.rechner.core.data.converter.UnitConverterRepositoryImpl
import digital.boll.rechner.core.data.converter.UnitsRepository
import digital.boll.rechner.core.data.region.RegionRepository
import digital.boll.rechner.core.data.timezone.TimeZonesRepository
import digital.boll.rechner.core.data.timezone.TimeZonesRepositoryImpl
import digital.boll.rechner.core.remote.currencyApiModule
import org.koin.core.module.includes
import org.koin.dsl.lazyModule

val converterDataModule = lazyModule {
  includes(currencyApiModule)
  factory<UnitsRepository> { UnitsRepository(unitsDao = get()) }

  factory<UnitConverterRepository> {
    UnitConverterRepositoryImpl(
      unitsRepo = get(),
      currencyRatesDao = get(),
      currencyApiService = get(),
    )
  }
}

val regionDataModule = lazyModule {
  includes(currencyApiModule)
  single<RegionRepository> { RegionRepository(taxRatesDao = get(), taxRateService = get()) }
}

val calculatorDataModule = lazyModule {
  factory<CalculatorHistoryRepository> {
    CalculatorHistoryRepositoryImpl(calculatorHistoryDao = get())
  }
}

val timeZonesDataModule = lazyModule {
  single<TimeZonesRepository> { TimeZonesRepositoryImpl(dao = get()) }
}
