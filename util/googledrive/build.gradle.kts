plugins {
    id("keyvault.kotlin-multiplatform-library")
    id("keyvault.compose-free")
    id("keyvault.detekt-custom-rules")
    alias(libs.plugins.kotlin.plugin.serialization)
}

detektCustomRules {
    kmpCompilation(targetName = "android", compilationName = "main")
}

kotlin {
    sourceSets {
        getByName("commonMain") {
            dependencies {
                api(libs.ktor.ktor.client.core)
                implementation(libs.ktor.ktor.client.encoding)
                api(libs.kotlinx.coroutines.core)
                api(libs.kotlinx.io.core)
                implementation(libs.kotlinx.serialization.json)
            }
        }
        getByName("commonTest") {
            dependencies {
                implementation(libs.ktor.ktor.client.mock)
                implementation(libs.kotlinx.coroutines.test)
            }
        }
    }
}
