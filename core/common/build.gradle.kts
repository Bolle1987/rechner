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

import com.codingfeline.buildkonfig.compiler.FieldSpec

plugins {
  id("rechner.multiplatform.library")
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.com.codingfeline.buildkonfig)
}

optIn(OptIns.coroutines)

buildkonfig {
  packageName = "digital.boll.rechner.core.common"
  defaultConfigs {
    buildConfigField(FieldSpec.Type.STRING, "VERSION_CODE", libs.versions.versionCode.get())
  }
}

kotlin {
  android { namespace = "digital.boll.rechner.core.common" }
  sourceSets.commonMain.dependencies {
    implementation(libs.org.jetbrains.compose.runtime.runtime)
    implementation(libs.androidx.lifecycle.lifecycle.runtime.compose)
    implementation(libs.org.jetbrains.compose.components.components.resources)
  }
  sourceSets.androidMain.dependencies { implementation(libs.big.math) }
}

compose.resources { publicResClass = true }
