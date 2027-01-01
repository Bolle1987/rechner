/*
 * Unitto is a calculator for Android
 * Copyright (c) 2026 Elshan Agaev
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

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
}

kotlin {
  target { compilerOptions { jvmTarget.set(JvmTarget.JVM_21) } }
  dependencies {
    implementation(project(":sharedApp"))
    implementation(project(":core:backup"))
    implementation(project(":core:common"))
    implementation(project(":core:theme"))
    implementation(project(":core:datastore"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:navigation"))
    implementation(project(":feature:glance"))
    implementation(libs.androidx.appcompat.appcompat)
    implementation(libs.com.eygraber.uri.kmp)
    implementation(libs.org.jetbrains.compose.material3.material3)
    implementation(libs.org.jetbrains.compose.components.components.resources)
    implementation(libs.org.jetbrains.compose.material3.material3.window.size)
    implementation(libs.androidx.lifecycle.lifecycle.runtime.compose)
    implementation(libs.org.jetbrains.androidx.navigation3.navigation3.ui)
    implementation(libs.androidx.navigationevent.compose)
    implementation(libs.androidx.versionedparcelable)
    implementation(project.dependencies.platform(libs.io.insert.koin.koin.bom))
    implementation(libs.io.insert.koin.koin.core)
    implementation(libs.io.insert.koin.koin.androidx.startup)
  }
}

val buildTime = providers.gradleProperty("buildTime").orNull?.toLong() ?: System.currentTimeMillis()
val buildDate: String = DateTimeFormatter.ofPattern("yyyy.MM.dd").withZone(ZoneId.of("Europe/Berlin")).format(Instant.ofEpochMilli(buildTime))

android {
  namespace = "digital.boll.rechner"
  compileSdk = 37
  compileSdkMinor = 1

  defaultConfig {
    applicationId = "digital.boll.rechner"
    ndk { abiFilters += listOf("arm64-v8a", "x86_64") }
    minSdk = 33
    targetSdk = 37
    versionCode = libs.versions.versionCode.get().toInt()
    versionName = buildDate
    buildConfigField("long", "BUILD_TIME", "${buildTime}L")
    androidResources.localeFilters +=
      setOf(
        "en",
        "en-rGB",
        "de",
        "es",
        "fr",
        "hu",
        "it",
        "nl",
        "pl",
        "pt",
        "ru",
        "tr",
        "zh-rCN",
      )
  }

  buildTypes {
    debug {
      isDebuggable = true
      isMinifyEnabled = false
      isShrinkResources = false
      applicationIdSuffix = ".debug"
    }
    release {
      initWith(getByName("debug"))
      isDebuggable = false
      isMinifyEnabled = true
      isShrinkResources = true
      applicationIdSuffix = ""
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
  }

  buildFeatures {
    compose = true
    aidl = false
    shaders = false
    buildConfig = true
    resValues = false
  }

  androidResources { generateLocaleConfig = true }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
  }
  packaging.resources.excludes.add("/META-INF/{AL2.0,LGPL2.1}")
  dependenciesInfo {
    includeInApk = false
    includeInBundle = false
  }
}
