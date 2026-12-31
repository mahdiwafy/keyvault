import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedAppleMain
import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedJvmMain

plugins {
    id("keyvault.kotlin-multiplatform-library")
    id("keyvault.native-crypto-consumer")
    id("keyvault.detekt-custom-rules")
}

detektCustomRules {
    kmpCompilation(targetName = "android", compilationName = "main")
}

kotlin {
    sourceSets {
        sharedJvmMain(name = "jvmCommonMain").dependencies {
            implementation(project.dependencies.platform(libs.squareup.okhttp.bom))
            implementation(libs.squareup.okhttp)
        }
        sharedAppleMain()
        getByName("commonMain") {
            dependencies {
                implementation(project(":util:xml"))
                implementation(project(":util:foundation"))
                api(libs.ktor.ktor.client.core)
                implementation(libs.ktor.ktor.client.encoding)
                api(libs.kotlinx.coroutines.core)
                api(libs.kotlinx.io.core)
            }
        }
        getByName("commonTest") {
            dependencies {
                implementation(libs.ktor.ktor.client.mock)
                implementation(libs.kotlinx.coroutines.test)
            }
        }
    }
}
