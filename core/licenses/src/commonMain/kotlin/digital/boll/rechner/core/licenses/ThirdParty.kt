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

package digital.boll.rechner.core.licenses

data class ThirdParty(
  val name: String,
  val author: String,
  val website: String,
  val license: String,
) {
  companion object {
    fun allThirdParty(): List<ThirdParty> =
      listOf(
        ThirdParty(
          name = "currency-api",
          author = "Fawaz Ahmed (fawazahmed0)",
          website = "https://github.com/fawazahmed0/exchange-api",
          license = "CC0 1.0 Universal",
        ),
        ThirdParty(
          name = "Taxes in Europe Database (TEDB)",
          author = "European Commission",
          website = "https://ec.europa.eu/taxation_customs/tedb/",
          license = "CC BY 4.0 (Commission Decision 2011/833/EU)",
        ),
        ThirdParty(
          name = "ipify",
          author = "Randall Degges",
          website = "https://www.ipify.org/",
          license = "MIT",
        ),
        ThirdParty(
          name = "Core Kotlin Extensions",
          author = "The Android Open Source Project",
          website = "https://developer.android.com/jetpack/androidx/releases/core",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "AppCompat",
          author = "The Android Open Source Project",
          website = "https://developer.android.com/jetpack/androidx/releases/appcompat",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "Activity",
          author = "The Android Open Source Project",
          website = "https://developer.android.com/jetpack/androidx/releases/activity",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "Lifecycle",
          author = "The Android Open Source Project",
          website = "https://developer.android.com/jetpack/androidx/releases/lifecycle",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "Browser",
          author = "The Android Open Source Project",
          website = "https://developer.android.com/jetpack/androidx/releases/browser",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "Annotation",
          author = "The Android Open Source Project",
          website = "https://developer.android.com/jetpack/androidx/releases/annotation",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "Compose UI primitives",
          author = "The Android Open Source Project",
          website = "https://developer.android.com/jetpack/androidx/releases/compose-ui",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "Navigation 3",
          author = "The Android Open Source Project",
          website = "https://developer.android.com/jetpack/androidx/releases/navigation3",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "Compose Material3 Components",
          author = "The Android Open Source Project",
          website = "https://developer.android.com/jetpack/androidx/releases/compose-material3",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "Material Icons",
          author = "Google",
          website = "https://github.com/google/material-design-icons",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "Android Preferences DataStore",
          author = "The Android Open Source Project",
          website = "https://developer.android.com/jetpack/androidx/releases/datastore",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "Compose Tooling API",
          author = "The Android Open Source Project",
          website = "https://developer.android.com/jetpack/androidx/releases/compose-ui",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "MaterialKolor",
          author = "Jordon de Hoog",
          website = "https://github.com/jordond/MaterialKolor",
          license = "MIT",
        ),
        ThirdParty(
          name = "Material Color Utilities",
          author = "Copyright 2025–2026 Google LLC",
          website = "https://github.com/material-foundation/material-color-utilities",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "Compose Multiplatform",
          author = "JetBrains",
          website = "https://github.com/JetBrains/compose-multiplatform",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "Ktor",
          author = "JetBrains",
          website = "https://ktor.io/",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "OkHttp",
          author = "Square, Inc.",
          website = "https://square.github.io/okhttp/",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "Okio",
          author = "Square, Inc.",
          website = "https://square.github.io/okio/",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "Public Suffix List",
          author = "Mozilla and contributors",
          website = "https://publicsuffix.org/list/",
          license = "MPL-2.0",
        ),
        ThirdParty(
          name = "Koin",
          author = "Arnaud Giuliani (Kotzilla)",
          website = "https://insert-koin.io/",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "Room",
          author = "The Android Open Source Project",
          website = "https://developer.android.com/jetpack/androidx/releases/room",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "Kermit",
          author = "Touchlab",
          website = "https://github.com/touchlab/Kermit",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "kotlinx.coroutines",
          author = "JetBrains",
          website = "https://github.com/Kotlin/kotlinx.coroutines",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "kotlinx.serialization",
          author = "JetBrains",
          website = "https://github.com/Kotlin/kotlinx.serialization",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "kotlinx-datetime",
          author = "JetBrains",
          website = "https://github.com/Kotlin/kotlinx-datetime",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "uri-kmp",
          author = "Eli Graber (eygraber)",
          website = "https://github.com/eygraber/uri-kmp",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "Glance",
          author = "The Android Open Source Project",
          website = "https://developer.android.com/jetpack/androidx/releases/glance",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "WorkManager",
          author = "The Android Open Source Project",
          website = "https://developer.android.com/jetpack/androidx/releases/work",
          license = "Apache-2.0",
        ),
        ThirdParty(
          name = "SLF4J API",
          author = "QOS.ch",
          website = "https://www.slf4j.org/",
          license = "MIT",
        ),
        ThirdParty(
          name = "big-math",
          author = "eobermuhlner (Eric Obermühlner)",
          website = "https://github.com/eobermuhlner/big-math",
          license = "MIT",
        ),
      )
  }
}
