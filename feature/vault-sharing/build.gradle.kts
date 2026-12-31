plugins {
    id("keyvault.quality")
    id("keyvault.kotlin-multiplatform-library")
    id("keyvault.compose-free")
    alias(libs.plugins.kotlin.plugin.serialization)
}

kotlin {
    sourceSets {
        getByName("commonMain").dependencies {
            implementation(libs.kotlinx.serialization.json)
        }
        getByName("desktopTest").resources.srcDir("protocol")
    }
}
