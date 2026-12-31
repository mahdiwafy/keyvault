import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedAppleMain
import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedIosTest
import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedJvmMain

plugins {
    id("keyvault.quality")
    id("keyvault.kotlin-multiplatform-library")
    id("keyvault.rust-multiplatform-library")
}

kotlin {
    android {
        packaging {
            jniLibs.useLegacyPackaging = false
        }
    }

    sourceSets {
        getByName("commonMain") {
            dependencies {
                api(libs.kotlinx.io.core)
                implementation(project(":util:ffi"))
            }
        }
        getByName("commonTest") {
            dependencies {
                implementation(libs.kotlinx.coroutines.core)
            }
        }

        sharedJvmMain()
        sharedAppleMain()
        sharedIosTest()
    }
}
