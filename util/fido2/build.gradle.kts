import com.mahdiwafy.keyvault.buildplugins.cargo.CargoBuildTask
import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedAppleMain
import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedJvmMain
import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedNativeClient

plugins {
    id("keyvault.quality")
    id("keyvault.kotlin-multiplatform-library")
    id("keyvault.compose-free")
    id("keyvault.rust-desktop-library")
}

// Keep the Rust runtime in separate objects when linking several static Rust libraries.
tasks.withType<CargoBuildTask>().configureEach {
    environmentVariables.put("CARGO_PROFILE_RELEASE_LTO", "false")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
        }
        sharedJvmMain()
        sharedAppleMain()
        sharedNativeClient()
    }
}
