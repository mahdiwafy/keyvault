import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedAppleMain
import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedJvmMain
import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedJvmTest

plugins {
    id("keyvault.quality")
    id("keyvault.kotlin-multiplatform-library")
    id("keyvault.compose-free")
}

// rust/ holds the keyvault-ffi crate that the other native workspaces use by
// path. This project builds no native library, so no keyvault.rust-* plugin.

kotlin {
    sourceSets {
        commonMain.dependencies { implementation(libs.kotlinx.coroutines.core) }
        commonTest.dependencies { implementation(libs.kotlinx.coroutines.test) }
        sharedJvmMain()
        sharedJvmTest()
        // The cinterop helpers of the Apple bridges.
        sharedAppleMain()
    }
}
