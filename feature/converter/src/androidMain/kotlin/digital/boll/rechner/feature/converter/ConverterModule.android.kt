/*
 * Unitto is a calculator for Android
 * Copyright (c) 2025 Elshan Agaev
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

package digital.boll.rechner.feature.converter

import digital.boll.rechner.core.data.converterDataModule
import digital.boll.rechner.feature.converter.navigation.converterNavigation
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.module.includes
import org.koin.dsl.lazyModule

@OptIn(KoinExperimentalAPI::class)
val converterModule = lazyModule {
  includes(converterDataModule)
  converterNavigation()
  viewModelOf(::ConverterViewModel)
  viewModelOf(::UnitFromSelectorViewModel)
  viewModelOf(::UnitToSelectorViewModel)
}
