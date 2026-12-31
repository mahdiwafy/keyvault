import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedAppleMain
import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedJvmMain

plugins {
    id("keyvault.quality")
    id("keyvault.kotlin-multiplatform-library")
    id("keyvault.compose-free")
    id("keyvault.crypto-dependency-check")
    id("keyvault.native-crypto-consumer")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":util:crypto"))
            api(project(":util:webauthn"))
            api(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
        sharedJvmMain(name = "jvmCommonMain").dependencies {
            // The connector takes the caller's OkHttp configuration.
            api(project.dependencies.platform(libs.squareup.okhttp.bom))
            api(libs.squareup.okhttp)
        }
        getByName("desktopTest").dependencies {
            implementation(libs.squareup.mockwebserver)
        }
        sharedAppleMain()
    }
}
