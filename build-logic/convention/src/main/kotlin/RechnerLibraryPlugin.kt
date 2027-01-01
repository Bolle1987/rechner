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

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import com.android.build.api.dsl.LibraryExtension
import kotlin.jvm.optionals.getOrNull
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.assign
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.findByType
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinBaseExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

@Suppress("UNUSED")
class RechnerMultiplatformLibraryPlugin : Plugin<Project> {
  override fun apply(target: Project) {
    with(target) {
      apply(plugin = libs.getPlugin("multiplatform"))
      apply(plugin = libs.getPlugin("android.multiplatform.library"))
      extensions.configure<KotlinMultiplatformExtension> {
        configure<KotlinMultiplatformAndroidLibraryTarget> {
          compileSdk { version = release(37) { minorApiLevel = 1 } }
          minSdk = 33
          @OptIn(ExperimentalKotlinGradlePluginApi::class)
          compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
          }
          androidResources { enable = true }
        }
        targets.configureEach {
          compilations.configureEach {
            compileTaskProvider.get().compilerOptions {
              freeCompilerArgs.add("-Xexpect-actual-classes")
            }
          }
        }
      }
    }
  }
}

@Suppress("UNUSED")
class RechnerLibraryPlugin : Plugin<Project> {
  override fun apply(target: Project) {
    with(target) {
      apply(plugin = libs.getPlugin("android.library"))

      extensions.configure<LibraryExtension> {
        compileSdk = 37
        compileSdkMinor = 1
        defaultConfig.minSdk = 33

        buildFeatures {
          compose = false
          aidl = false
          shaders = false
          buildConfig = false
          resValues = false
        }

        packaging.resources.excludes.add("/META-INF/{AL2.0,LGPL2.1}")

        compileOptions {
          sourceCompatibility = JavaVersion.VERSION_21
          targetCompatibility = JavaVersion.VERSION_21
        }

        configureKotlin<KotlinAndroidProjectExtension>()

        defaultConfig.consumerProguardFiles("consumer-rules.pro")
      }

      dependencies {
        "implementation"(libs.findLibrary("androidx.core.core.ktx").get())
      }
    }
  }
}

object OptIns {
  val coroutines = listOf("kotlinx.coroutines.ExperimentalCoroutinesApi")
  val composeUnit = listOf("androidx.compose.ui.unit.ExperimentalUnitApi")
  val compose =
    composeUnit +
      listOf(
        "androidx.compose.animation.ExperimentalAnimationApi",
        "androidx.compose.foundation.ExperimentalFoundationApi",
        "androidx.compose.foundation.layout.ExperimentalLayoutApi",
      )
  val material3 =
    listOf(
      "androidx.compose.material3.ExperimentalMaterial3Api",
      "androidx.compose.material3.ExperimentalMaterial3ExpressiveApi",
    )
  val windowSize = listOf("androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi")
}

fun Project.optIn(vararg groups: List<String>) {
  val markers = groups.flatMap { it }
  val multiplatform = extensions.findByType<KotlinMultiplatformExtension>()
  if (multiplatform != null) multiplatform.compilerOptions.optIn.addAll(markers)
  else extensions.getByType<KotlinAndroidProjectExtension>().compilerOptions.optIn.addAll(markers)
}

private val Project.libs
  get(): VersionCatalog = extensions.getByType<VersionCatalogsExtension>().named("libs")

private fun VersionCatalog.getPlugin(name: String) =
  findPlugin(name).getOrNull()?.get()?.pluginId ?: error("$name not found")

private inline fun <reified T : KotlinBaseExtension> Project.configureKotlin() =
  configure<T> {
    // Treat all Kotlin warnings as errors (disabled by default)
    // Override by setting warningsAsErrors=true in your ~/.gradle/gradle.properties
    val warningsAsErrors = project.findProperty("warningsAsErrors") as String?
    val compilerOptions =
      when (this) {
        is KotlinAndroidProjectExtension -> compilerOptions
        else -> error("Unsupported project extension $this ${T::class}")
      }

    compilerOptions.jvmTarget = JvmTarget.JVM_21
    compilerOptions.allWarningsAsErrors = warningsAsErrors.toBoolean()
  }
