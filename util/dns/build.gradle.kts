import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedAppleMain
import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedAppleTest

plugins {
    id("keyvault.quality")
    id("keyvault.kotlin-multiplatform-library")
    id("keyvault.compose-free")
}

kotlin {
    sourceSets {
        getByName("commonMain").dependencies {
            api(libs.kotlinx.coroutines.core)
        }
        getByName("commonTest").dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
        getByName("androidMain").dependencies {
            implementation(libs.androidx.annotation)
        }
        sharedAppleMain()
        sharedAppleTest()
    }
}
