plugins {
    id("keyvault.quality")
    id("keyvault.kotlin-multiplatform-library")
    id("keyvault.compose-free")
    alias(libs.plugins.kotlin.plugin.serialization)
}

kotlin {
    sourceSets {
        getByName("commonTest") {
            dependencies {
                implementation(libs.kotlinx.coroutines.test)
            }
        }
        getByName("commonMain") {
            dependencies {
                implementation(project(":util:encoding"))
                api(libs.kotlinx.serialization.json)
                api(libs.kotlinx.coroutines.core)
            }
        }
    }
}
