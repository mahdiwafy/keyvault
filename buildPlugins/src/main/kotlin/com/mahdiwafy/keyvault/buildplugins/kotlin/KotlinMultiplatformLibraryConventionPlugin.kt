package com.mahdiwafy.keyvault.buildplugins.kotlin

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import com.mahdiwafy.keyvault.buildplugins.libs
import com.mahdiwafy.keyvault.buildplugins.versionInt
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.ExtensionAware
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** The Android, desktop JVM and Apple targets shared by the utility libraries. */
class KotlinMultiplatformLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("keyvault.kotlin-multiplatform")
        pluginManager.apply("com.android.kotlin.multiplatform.library")

        // `:util:dns` gets `com.mahdiwafy.keyvault.util.dns`; a module may still assign its own.
        val defaultNamespace = "com.mahdiwafy.keyvault" + path.replace(':', '.').replace('-', '.')
        extensions.configure<KotlinMultiplatformExtension> {
            (this as ExtensionAware).extensions.configure<KotlinMultiplatformAndroidLibraryTarget>("android") {
                namespace = defaultNamespace
                compileSdk {
                    version = release(libs.versionInt("androidCompileSdk")) {
                        minorApiLevel = libs.versionInt("androidCompileSdkMinor")
                    }
                }
                minSdk = libs.versionInt("androidMinSdk")
                withHostTest {}
            }
            jvm("desktop")
            iosArm64()
            iosSimulatorArm64()
            macosArm64()
        }
    }
}
