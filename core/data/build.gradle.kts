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

plugins {
  id("rechner.multiplatform.library")
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
}

optIn(OptIns.coroutines)

kotlin {
  android { namespace = "digital.boll.rechner.core.data" }
  sourceSets.commonMain.dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:common"))
    implementation(project(":core:expression"))
    implementation(project(":core:database"))
    implementation(project(":core:remote"))
    implementation(libs.org.jetbrains.compose.runtime.runtime)
    implementation(libs.org.jetbrains.compose.components.components.resources)
    implementation(project.dependencies.platform(libs.io.insert.koin.koin.bom))
    implementation(libs.io.insert.koin.koin.core)
    implementation(libs.org.jetbrains.kotlinx.kotlinx.coroutines)
    implementation(libs.org.jetbrains.kotlinx.kotlinx.datetime)
    implementation(libs.co.touchlab.kermit)
  }
  sourceSets.androidMain.dependencies { implementation(libs.io.insert.koin.koin.core.coroutines) }
}

compose.resources.generateResClass = compose.resources.never
