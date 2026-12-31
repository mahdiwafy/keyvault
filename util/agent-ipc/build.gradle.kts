plugins {
    id("keyvault.quality")
    id("keyvault.kotlin-multiplatform")
    id("keyvault.compose-free")
    id("keyvault.rust-desktop-library")
}

kotlin {
    jvm("desktop")
    macosArm64()
    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.atomicfu)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
        getByName("desktopMain").dependencies {
            implementation(project(":util:ffi"))
        }
        getByName("macosArm64Main").dependencies {
            implementation(project(":util:ffi"))
        }
    }
}
