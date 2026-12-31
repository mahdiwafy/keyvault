plugins {
    id("keyvault.quality")
    id("keyvault.kotlin-multiplatform-library")
    alias(libs.plugins.kotlin.plugin.serialization)
}

kotlin {
    sourceSets {
        getByName("commonMain") {
            dependencies {
                api(libs.kotlinx.serialization.json)
                api(libs.kotlinx.serialization.msgpack)
            }
        }
    }
}
