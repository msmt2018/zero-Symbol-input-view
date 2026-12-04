/*******************************************************************************
 *    sora-editor - the awesome code editor for Android
 *    https://github.com/Rosemoe/sora-editor
 *    Copyright (C) 2020-2024  Rosemoe
 *
 *     This library is free software; you can redistribute it and/or
 *     modify it under the terms of the GNU Lesser General Public
 *     License as published by the Free Software Foundation; either
 *     version 2.1 of the License, or (at your option) any later version.
 *
 *     This library is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 *     Lesser General Public License for more details.
 *
 *     You should have received a copy of the GNU Lesser General Public
 *     License along with this library; if not, write to the Free Software
 *     Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301
 *     USA
 *
 *     Please contact Rosemoe by email 2073412493@qq.com if you need
 *     additional information or have any questions
 ******************************************************************************/

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.CommonExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidExtension

plugins {
    id("build-logic.root-project")
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
}

buildscript {
    dependencies {
        classpath(libs.kotlin.plugin)
    }
}

val highApiProjects = arrayOf("editor-lsp", "app")

fun Project.configureAndroidAndKotlin() {
    extensions.findByType<CommonExtension>()?.apply {
        compileSdk {
            version = release(Versions.compileSdkVersion) {
                // Compose BOM 2026.11.01 resolves Compose 1.13.0, which requires Android API 37.1.
                minorApiLevel = 1
            }
        }
        buildToolsVersion = Versions.buildToolsVersion

        defaultConfig.apply {
            minSdk = if (highApiProjects.contains(this@configureAndroidAndKotlin.name)) {
                Versions.minSdkVersionHighApi
            } else {
                Versions.minSdkVersion
            }
        }

        compileOptions.apply {
            sourceCompatibility = JavaVersion.VERSION_17
            targetCompatibility = JavaVersion.VERSION_17
        }
    }

    extensions.findByType<ApplicationExtension>()?.apply {
        defaultConfig {
            targetSdk = Versions.targetSdkVersion
            versionCode = Versions.versionCode
            versionName = Versions.appVersionName
        }
    }

    extensions.findByType<KotlinAndroidExtension>()?.apply {
        compilerOptions {
            languageVersion = org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_3
            jvmTarget = JvmTarget.JVM_17
        }
    }
}

subprojects {
    group = "io.github.rosemoe"
    version = Versions.artifactVersion

    // LSP4J 1.0.0 declares Gson as the dynamic range [2.9.1, 3.0).
    // Resolving that range forces Gradle to fetch Maven Central's version
    // metadata, which is frequently rate-limited (HTTP 429) on shared CI
    // runners. Pin the already catalogued Gson version before resolution so
    // builds use a deterministic artifact and do not enumerate remote versions.
    configurations.configureEach {
        resolutionStrategy.dependencySubstitution {
            substitute(module("com.google.code.gson:gson"))
                .using(module("com.google.code.gson:gson:2.15.0"))
                .because("Use the catalogued Gson version instead of LSP4J's dynamic version range")
        }
    }

    plugins.withId("com.android.application") {
        configureAndroidAndKotlin()
    }
    plugins.withId("com.android.library") {
        configureAndroidAndKotlin()
    }

}

tasks.register<Delete>("clean").configure {
    delete(rootProject.layout.buildDirectory)
}
