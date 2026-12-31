plugins {
    `java-gradle-plugin`
    `kotlin-dsl`
}

group = "com.mahdiwafy.keyvault.buildplugins"

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(libs.versions.jdk.get().toInt()))
}

dependencies {
    implementation("com.android.tools.build:gradle:${libs.versions.androidPlugin.get()}")
    implementation("org.jetbrains.kotlin:kotlin-gradle-plugin:${libs.versions.kotlin.get()}")
    implementation("io.insert-koin:koin-compiler-gradle-plugin:${libs.versions.koinCompiler.get()}")
    compileOnly("dev.detekt:detekt-gradle-plugin:${libs.versions.detekt.get()}")
    compileOnly("org.jlleitschuh.gradle:ktlint-gradle:${libs.versions.ktlintPlugin.get()}")
    compileOnly("app.cash.licensee:licensee-gradle-plugin:${libs.versions.licenseCheckPlugin.get()}")
    testImplementation(gradleTestKit())
    testImplementation("junit:junit:${libs.versions.junit.get()}")
}

tasks.withType<Test>().configureEach {
    systemProperty("keyvault.test.gradleUserHome", gradle.gradleUserHomeDir.absolutePath)
    systemProperty("keyvault.test.offline", gradle.startParameter.isOffline.toString())
    systemProperty("keyvault.test.koinVersion", libs.versions.koin.get())
}

gradlePlugin {
    plugins {
        register("koin") {
            id = "keyvault.koin"
            implementationClass = "com.mahdiwafy.keyvault.buildplugins.di.KoinConventionPlugin"
        }
        register("jvmE2e") {
            id = "keyvault.jvm-e2e"
            implementationClass = "com.mahdiwafy.keyvault.buildplugins.testing.JvmE2eConventionPlugin"
        }
        register("kotlinMultiplatform") {
            id = "keyvault.kotlin-multiplatform"
            implementationClass = "com.mahdiwafy.keyvault.buildplugins.kotlin.KotlinMultiplatformConventionPlugin"
        }
        register("kotlinMultiplatformLibrary") {
            id = "keyvault.kotlin-multiplatform-library"
            implementationClass = "com.mahdiwafy.keyvault.buildplugins.kotlin.KotlinMultiplatformLibraryConventionPlugin"
        }
        register("applicationRoot") {
            id = "keyvault.application-root"
            implementationClass =
                "com.mahdiwafy.keyvault.buildplugins.application.ApplicationRootConventionPlugin"
        }
        register("androidApplication") {
            id = "keyvault.android-application"
            implementationClass = "com.mahdiwafy.keyvault.buildplugins.android.AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "keyvault.android-library"
            implementationClass = "com.mahdiwafy.keyvault.buildplugins.android.AndroidLibraryConventionPlugin"
        }
        register("androidTest") {
            id = "keyvault.android-test"
            implementationClass = "com.mahdiwafy.keyvault.buildplugins.android.AndroidTestConventionPlugin"
        }
        register("ktlintConvention") {
            id = "keyvault.ktlint"
            implementationClass = "com.mahdiwafy.keyvault.buildplugins.quality.KtlintConventionPlugin"
        }
        register("qualityConvention") {
            id = "keyvault.quality"
            implementationClass = "com.mahdiwafy.keyvault.buildplugins.quality.QualityConventionPlugin"
        }
        register("cryptoDependencyCheck") {
            id = "keyvault.crypto-dependency-check"
            implementationClass = "com.mahdiwafy.keyvault.buildplugins.nativecrypto.CryptoDependencyCheckPlugin"
        }
        register("resourcesCommon") {
            id = "keyvault.resources-common"
            implementationClass = "com.mahdiwafy.keyvault.buildplugins.resources.ResourcesCommonPlugin"
        }
        register("cargoCommon") {
            id = "keyvault.cargo-common"
            implementationClass = "com.mahdiwafy.keyvault.buildplugins.cargo.CargoCommonPlugin"
        }
        register("rustMultiplatformLibrary") {
            id = "keyvault.rust-multiplatform-library"
            implementationClass =
                "com.mahdiwafy.keyvault.buildplugins.cargo.RustMultiplatformLibraryPlugin"
        }
        register("rustDesktopLibrary") {
            id = "keyvault.rust-desktop-library"
            implementationClass =
                "com.mahdiwafy.keyvault.buildplugins.cargo.RustDesktopLibraryPlugin"
        }
        register("rustJniLibrary") {
            id = "keyvault.rust-jni-library"
            implementationClass =
                "com.mahdiwafy.keyvault.buildplugins.cargo.RustJniLibraryPlugin"
        }
        register("rustAppleLibrary") {
            id = "keyvault.rust-apple-library"
            implementationClass =
                "com.mahdiwafy.keyvault.buildplugins.cargo.RustAppleLibraryPlugin"
        }
        register("rustWasmLibrary") {
            id = "keyvault.rust-wasm-library"
            implementationClass = "com.mahdiwafy.keyvault.buildplugins.cargo.RustWasmLibraryPlugin"
        }
        register("androidSshAgent") {
            id = "keyvault.android-ssh-agent"
            implementationClass = "com.mahdiwafy.keyvault.buildplugins.androidagent.AndroidSshAgentPlugin"
        }
        register("androidGpgAgent") {
            id = "keyvault.android-gpg-agent"
            implementationClass = "com.mahdiwafy.keyvault.buildplugins.androidagent.AndroidGpgAgentPlugin"
        }
        register("nativeCryptoConsumer") {
            id = "keyvault.native-crypto-consumer"
            implementationClass = "com.mahdiwafy.keyvault.buildplugins.cargo.NativeCryptoConsumerPlugin"
        }
        register("nativeIoConsumer") {
            id = "keyvault.native-io-consumer"
            implementationClass = "com.mahdiwafy.keyvault.buildplugins.cargo.NativeIoConsumerPlugin"
        }
        register("nativeAgeConsumer") {
            id = "keyvault.native-age-consumer"
            implementationClass = "com.mahdiwafy.keyvault.buildplugins.cargo.NativeAgeConsumerPlugin"
        }
        register("nativeZxcvbnConsumer") {
            id = "keyvault.native-zxcvbn-consumer"
            implementationClass =
                "com.mahdiwafy.keyvault.buildplugins.cargo.NativeZxcvbnConsumerPlugin"
        }
        register("cryptoDependencyPolicy") {
            id = "keyvault.crypto-dependency-policy"
            implementationClass = "com.mahdiwafy.keyvault.buildplugins.nativecrypto.CryptoDependencyPolicyPlugin"
        }
        register("composeFree") {
            id = "keyvault.compose-free"
            implementationClass = "com.mahdiwafy.keyvault.buildplugins.architecture.ComposeFreePlugin"
        }
        register("wearDependencyCheck") {
            id = "keyvault.wear-dependency-check"
            implementationClass =
                "com.mahdiwafy.keyvault.buildplugins.optionalfeatures.WearDependencyCheckPlugin"
        }
        register("detektCustomRules") {
            id = "keyvault.detekt-custom-rules"
            implementationClass = "com.mahdiwafy.keyvault.buildplugins.detekt.DetektCustomRulesPlugin"
        }
    }
}
