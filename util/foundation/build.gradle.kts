import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedAppleMain
import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedJvmMain
import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedJvmTest

plugins {
    id("keyvault.crypto-dependency-check")
    id("keyvault.quality")
    id("keyvault.kotlin-multiplatform-library")
    id("keyvault.native-crypto-consumer")
}

kotlin {
    sourceSets {
        getByName("commonMain") {
            dependencies {
                implementation(project(":util:crypto"))
                api(libs.kotlinx.io.core)
            }
        }

        sharedJvmTest().dependencies {
            implementation(libs.bouncycastle.bcprov)
        }
        sharedJvmMain(name = "jvmCommonMain")
        sharedAppleMain()
    }
}
