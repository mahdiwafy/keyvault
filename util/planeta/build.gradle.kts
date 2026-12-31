import com.mahdiwafy.keyvault.buildplugins.kotlin.configureComposeIosSwiftRuntime

plugins {
    id("keyvault.quality")
    id("keyvault.kotlin-multiplatform-library")
    alias(libs.plugins.compose)
    alias(libs.plugins.kotlin.plugin.compose)
}

kotlin {
    sourceSets {
        getByName("commonMain") {
            dependencies {
                implementation(libs.jetbrains.compose.runtime)
                implementation(libs.jetbrains.compose.foundation)
            }
        }
    }
}

configureComposeIosSwiftRuntime()
