plugins {
    id("keyvault.quality")
    id("keyvault.kotlin-multiplatform-library")
    id("keyvault.compose-free")
    id("keyvault.native-crypto-consumer")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":util:fido-hybrid"))
            api(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.atomicfu)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
