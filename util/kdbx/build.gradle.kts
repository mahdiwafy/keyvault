import com.mahdiwafy.keyvault.buildplugins.testing.registerJvmBenchmark
import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedAppleMain
import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedJvmMain
import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedJvmTest

plugins {
    id("keyvault.crypto-dependency-check")
    id("keyvault.kotlin-multiplatform-library")
    id("keyvault.native-crypto-consumer")
    id("keyvault.detekt-custom-rules")
}

detektCustomRules {
    kmpCompilation(targetName = "android", compilationName = "main")
    // Host-only tests do not become part of an Android artifact.
    excludeSourcePathFromCoverage("src/jvmCommonTest")
}

kotlin {
    sourceSets {
        getByName("commonMain") {
            dependencies {
                api(libs.kotlinx.io.core)
                api(libs.squareup.okio)
                implementation(libs.xmlutil.core)
                implementation(project(":util:crypto"))
                implementation(project(":util:foundation"))
                implementation(project(":util:gzip"))
            }
        }

        sharedJvmTest().dependencies {
            implementation(libs.bouncycastle.bcprov)
        }
        sharedJvmMain(name = "jvmCommonMain")
        sharedAppleMain(includeAppleMain = false)
    }
}

val kdbxJfrRecording = providers.gradleProperty("kdbxJfr").orNull

fun registerKdbxBenchmark(
    name: String,
    taskDescription: String,
    testPattern: String,
) {
    registerJvmBenchmark(name, taskDescription, testPattern, includeSkipped = false, useEnglishLocale = false) {
        kdbxJfrRecording?.let { recording ->
            jvmArgs(
                "-XX:StartFlightRecording=" +
                    "filename=$recording,settings=profile,dumponexit=true",
            )
        }
    }
}

registerKdbxBenchmark(
    name = "kdbxXmlBenchmark",
    taskDescription = "Runs streaming KDBX XML benchmarks for realistic vault sizes.",
    testPattern = "app.keemobile.kotpass.xml.benchmark.*",
)

registerKdbxBenchmark(
    name = "kdbxDecodeBenchmark",
    taskDescription = "Runs the end-to-end streaming KDBX decode benchmark.",
    testPattern = "app.keemobile.kotpass.database.benchmark.*",
)
