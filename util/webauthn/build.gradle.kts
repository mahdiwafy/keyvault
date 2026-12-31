import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedAppleMain

plugins {
    id("keyvault.quality")
    id("keyvault.kotlin-multiplatform-library")
    id("keyvault.compose-free")
    id("keyvault.crypto-dependency-check")
    id("keyvault.native-crypto-consumer")
    alias(libs.plugins.kotlin.plugin.serialization)
}

kotlin {
    sourceSets {
        getByName("commonMain").dependencies {
            implementation(project(":util:crypto"))
            api(libs.ktor.ktor.client.core)
            api(libs.kotlinx.serialization.json)
        }
        getByName("commonTest").dependencies {
            implementation(libs.ktor.ktor.client.mock)
            implementation(libs.kotlinx.coroutines.test)
        }
        getByName("desktopMain").dependencies {
            implementation(libs.icu4j)
        }
        getByName("desktopTest").dependencies {
            implementation(libs.bouncycastle.bcprov)
        }
        sharedAppleMain()
    }
}
