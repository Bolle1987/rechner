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

plugins { id("rechner.multiplatform.library") }

optIn(OptIns.coroutines)

kotlin {
  android { namespace = "digital.boll.rechner.core.datastore" }
  sourceSets.commonMain.dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":core:theme"))
    implementation(project(":core:data"))
    implementation(project(":core:navigation"))
    implementation(project.dependencies.platform(libs.io.insert.koin.koin.bom))
    implementation(libs.org.jetbrains.kotlinx.kotlinx.coroutines)
    implementation(libs.androidx.navigation3.navigation3.runtime)
  }
  sourceSets.androidMain.dependencies {
    implementation(libs.io.insert.koin.koin.android)
    implementation(libs.io.insert.koin.koin.core.coroutines)
    implementation(libs.androidx.datastore.datastore.preferences)
  }
}
