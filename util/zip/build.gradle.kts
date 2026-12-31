import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedAppleMain
import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedIosTest
import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedJvmMain

plugins {
    id("keyvault.quality")
    id("keyvault.kotlin-multiplatform-library")
    id("keyvault.rust-apple-library")
}

kotlin {
    sourceSets {
        getByName("commonMain") {
            dependencies {
                api(libs.kotlinx.io.core)
                implementation(project(":util:encoding"))
                implementation(project(":util:ffi"))
            }
        }
        getByName("commonTest") {
            dependencies {
                implementation(libs.kotlinx.coroutines.core)
                // `runBlocking` is not in the common surface; `runTest` is.
                implementation(libs.kotlinx.coroutines.test)
            }
        }

        sharedJvmMain().dependencies {
            implementation(libs.lingala.zip4j)
        }
        sharedAppleMain()
        named("appleMain").dependencies {
            implementation(libs.kotlinx.coroutines.core)
        }
        sharedIosTest()
    }
}

// Opt-in flag for `JvmCompatFixtureGenerator`; see its docs.
tasks.withType<Test>().configureEach {
    systemProperty(
        "keyvault.zip.writeFixtures",
        providers.gradleProperty("keyvault.zip.writeFixtures").getOrElse("false"),
    )
}
