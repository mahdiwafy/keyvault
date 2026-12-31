plugins {
    id("keyvault.quality")
    id("keyvault.kotlin-multiplatform")
    id("keyvault.compose-free")
    id("keyvault.rust-desktop-library")
}

kotlin {
    jvm("desktop")
    macosArm64()
    sourceSets.getByName("desktopMain").dependencies {
        implementation(project(":util:ffi"))
    }
    sourceSets.getByName("macosArm64Main").dependencies {
        implementation(project(":util:ffi"))
    }
}
