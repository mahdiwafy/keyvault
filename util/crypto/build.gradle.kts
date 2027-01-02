import com.mahdiwafy.keyvault.buildplugins.kotlin.sharedJvmMain
import com.mahdiwafy.keyvault.buildplugins.testing.registerJvmBenchmark
import com.mahdiwafy.keyvault.buildplugins.cargo.RustWasmLibraryExtension
import com.mahdiwafy.keyvault.buildplugins.cargo.StageWasmBrowserProbeTask
import com.mahdiwafy.keyvault.buildplugins.cargo.refreshGeneratedNpmPackage
import org.jetbrains.kotlin.gradle.targets.js.dsl.KotlinJsBinaryMode
import org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsEnvSpec
import org.jetbrains.kotlin.gradle.targets.js.yarn.YarnRootEnvSpec
import org.jetbrains.kotlin.gradle.targets.js.yarn.YarnRootExtension
import org.jetbrains.kotlin.gradle.targets.wasm.nodejs.WasmNodeJsEnvSpec
import org.jetbrains.kotlin.gradle.targets.wasm.yarn.WasmYarnRootEnvSpec
import org.jetbrains.kotlin.gradle.targets.wasm.yarn.WasmYarnRootExtension

plugins {
    id("keyvault.quality")
    id("keyvault.kotlin-multiplatform-library")
    alias(libs.plugins.kotlin.plugin.serialization)
    id("keyvault.rust-multiplatform-library")
    id("keyvault.rust-wasm-library")
}

// Enable web targets explicitly; native builds do not require Emscripten or npm dependencies.
val cryptoWasm = providers.gradleProperty("keyvault.crypto.wasm").map(String::toBoolean).getOrElse(false)
val cryptoWasmGc = providers.gradleProperty("keyvault.crypto.wasmGc").map(String::toBoolean).getOrElse(false)
val cryptoWasmNpmDirectory = layout.buildDirectory.dir("wasm/npm")
if (cryptoWasm || cryptoWasmGc) {
    // Kotlin's local npm DSL validates the directory during configuration.
    // Only create the directory here; the dependent Rust task supplies its files.
    cryptoWasmNpmDirectory.get().asFile.mkdirs()
}
extensions.configure<RustWasmLibraryExtension> {
    factoryName.set("createKeyVaultCrypto")
    packageFiles.from(
        layout.projectDirectory.file("wasm/index.mjs"),
        layout.projectDirectory.file("wasm/index.d.mts"),
        layout.projectDirectory.file("wasm/package.json"),
    )
    environmentVariables.put("AWS_LC_SYS_CMAKE_BUILDER_wasm32_unknown_emscripten", "0")
    clippyPackages.addAll("keyvault-crypto-core", "keyvault-crypto-sensitive")
    exportedFunctions.set(listOf(
        "malloc", "free", "keyvault_crypto_abi_version", "keyvault_crypto_capabilities", "keyvault_crypto_random_int",
        "keyvault_crypto_call", "keyvault_crypto_stream_open", "keyvault_crypto_stream_update",
        "keyvault_crypto_stream_finish", "keyvault_crypto_stream_close", "keyvault_crypto_buffer_free",
        "keyvault_crypto_aes_cbc_pkcs7_hmac_sha256_encrypt", "keyvault_crypto_aes_cbc_pkcs7_hmac_sha256_decrypt",
    ))
    // The extension uses Noise, browser identity proofs and signed Bitwarden
    // account-state verification. Keep the exports that wasm/index.mjs calls.
    // Excluded operations return UNSUPPORTED_OPERATION.
    variants.register("noise") {
        cargoArguments.addAll("--no-default-features", "--features", "bitwarden-account-state")
    }
}
val buildNativeCryptoWasm = tasks.named("buildNativeCryptoWasm")

keyvaultRust {
    androidCmakeToolchainFile.set(layout.projectDirectory.file("cmake/android.toolchain.cmake"))
    appleInterop(
        packageName = "com.mahdiwafy.keyvault.nativecrypto.ffi",
        requireTargetMapping = true,
    )
}

kotlin {
    if (cryptoWasmGc) {
        wasmJs {
            compilerOptions.freeCompilerArgs.add("-Xwasm-enable-array-range-checks")
            browser {
                testTask {
                    inputs.dir(layout.projectDirectory.dir("wasm/karma.config.d"))
                    inputs.file(layout.projectDirectory.file("wasm/browser-test-setup.mjs"))
                    environment("KEYVAULT_CRYPTO_TEST_SETUP", layout.projectDirectory.file("wasm/browser-test-setup.mjs").asFile.absolutePath)
                    useKarma {
                        useChromeHeadless()
                        useConfigDirectory(layout.projectDirectory.dir("wasm/karma.config.d").asFile)
                    }
                }
            }
            nodejs {
                testTask {
                    nodeJsArgs.add("--import=" + layout.projectDirectory.file("wasm/node-test-setup.mjs").asFile.absolutePath)
                }
            }
            val mainCompilation = compilations.getByName("main")
            val browserProbe = compilations.create("browserProbe") {
                associateWith(mainCompilation)
            }
            val probeBinary = binaries.executable(browserProbe).single { it.mode == KotlinJsBinaryMode.DEVELOPMENT }
            tasks.register<StageWasmBrowserProbeTask>("stageWasmGcBrowserProbe") {
                group = "verification"
                description = "Stages a browser worker that calls the public Kotlin/Wasm crypto API."
                dependsOn(probeBinary.linkSyncTask, buildNativeCryptoWasm)
                entryFile.set(probeBinary.mainFileSyncPath)
                compilerOutput.set(layout.dir(probeBinary.mainFileSyncPath.map { it.asFile.parentFile }))
                runtimePackage.set(cryptoWasmNpmDirectory)
                moduleSpecifier.set("keyvault-crypto-wasm")
                outputDirectory.set(layout.buildDirectory.dir("wasm/browser-probe"))
            }
        }
    }
    if (cryptoWasm) {
        js {
            useEsModules()
            browser {
                testTask {
                    inputs.dir(layout.projectDirectory.dir("wasm/karma.config.d"))
                    inputs.file(layout.projectDirectory.file("wasm/browser-test-setup.mjs"))
                    environment("KEYVAULT_CRYPTO_TEST_SETUP", layout.projectDirectory.file("wasm/browser-test-setup.mjs").asFile.absolutePath)
                    useKarma {
                        useChromeHeadless()
                        useConfigDirectory(layout.projectDirectory.dir("wasm/karma.config.d").asFile)
                    }
                }
            }
            nodejs {
                testTask {
                    useMocha { timeout = "180s" }
                    nodeJsArgs.add("--import=" + layout.projectDirectory.file("wasm/node-test-setup.mjs").asFile.absolutePath)
                }
            }
        }
    }
    android {
        namespace = "com.mahdiwafy.keyvault.nativecrypto"

        packaging {
            jniLibs.useLegacyPackaging = false
        }
    }

    sourceSets {
        if (cryptoWasmGc) {
            getByName("wasmJsMain").dependencies {
                implementation(npm("keyvault-crypto-wasm", cryptoWasmNpmDirectory.get().asFile))
            }
            getByName("wasmJsTest") {
                kotlin.srcDir("src/jsTest/kotlin")
                dependencies { implementation(libs.kotlinx.coroutines.test) }
            }
        }
        if (cryptoWasm) {
            getByName("jsMain").dependencies {
                implementation(npm("keyvault-crypto-wasm", cryptoWasmNpmDirectory.get().asFile))
            }
            getByName("jsTest").dependencies {
                implementation(libs.kotlinx.coroutines.test)
            }
        }
        val commonMain = getByName("commonMain") {
            dependencies {
                implementation(libs.kotlinx.serialization.protobuf)
            }
        }

        sharedJvmMain(name = "jvmCommonMain").dependencies {
            implementation(project(":util:ffi"))
        }

        getByName("iosArm64Main") {
            dependsOn(commonMain)
        }
        getByName("iosSimulatorArm64Main") {
            dependsOn(commonMain)
        }
        getByName("macosArm64Main") {
            dependsOn(commonMain)
        }
    }

    // These parity tests exercise thread-backed Rust OpenPGP sessions. Keep
    // them on every native test compilation; web has explicit contract tests.
    targets.matching { it.name != "js" && it.name != "wasmJs" }.configureEach {
        compilations.matching { it.name.endsWith("test", ignoreCase = true) }.configureEach {
            defaultSourceSet.kotlin.srcDir("src/threadedTest/kotlin")
        }
    }
}

if (cryptoWasmGc) {
    rootProject.extensions.configure<WasmNodeJsEnvSpec> { download.set(false) }
    extensions.configure<WasmNodeJsEnvSpec> { download.set(false) }
    rootProject.extensions.configure<WasmYarnRootEnvSpec> { download.set(false) }
    rootProject.extensions.configure<WasmYarnRootExtension> {
        lockFileDirectoryProperty.set(layout.projectDirectory.dir("wasm"))
        lockFileNameProperty.set("wasm-yarn.lock")
    }
    tasks.matching { it.name.startsWith("wasmJs") && it.name.endsWith("PackageJson") }.configureEach {
        dependsOn(buildNativeCryptoWasm)
    }
    refreshGeneratedNpmPackage(
        installTaskName = "kotlinWasmNpmInstall",
        packageName = "keyvault-crypto-wasm",
        producer = buildNativeCryptoWasm,
        packageDirectory = cryptoWasmNpmDirectory,
        nodeModulesDirectory = rootProject.layout.buildDirectory.dir("wasm/node_modules"),
    )
}

if (cryptoWasm) {
    // Use the activated SDK's Node and the installed Yarn. Tool downloads add
    // project repositories, which this repository intentionally prohibits.
    rootProject.extensions.configure<NodeJsEnvSpec> {
        download.set(false)
    }
    extensions.configure<NodeJsEnvSpec> {
        download.set(false)
    }
    rootProject.extensions.configure<YarnRootEnvSpec> {
        download.set(false)
    }
    rootProject.extensions.configure<YarnRootExtension> {
        lockFileDirectoryProperty.set(layout.projectDirectory.dir("wasm"))
    }
    tasks.matching { it.name == "jsPackageJson" || it.name == "jsTestPackageJson" }.configureEach {
        dependsOn(buildNativeCryptoWasm)
    }
    refreshGeneratedNpmPackage(
        installTaskName = "kotlinNpmInstall",
        packageName = "keyvault-crypto-wasm",
        producer = buildNativeCryptoWasm,
        packageDirectory = cryptoWasmNpmDirectory,
        nodeModulesDirectory = rootProject.layout.buildDirectory.dir("js/node_modules"),
    )
}

registerJvmBenchmark(
    name = "nativeCryptoLayerBenchmark",
    description = "Runs the layered Native Crypto JVM overhead benchmark suite from desktopTest.",
    testPattern = "com.mahdiwafy.keyvault.nativecrypto.benchmark.*",
)
