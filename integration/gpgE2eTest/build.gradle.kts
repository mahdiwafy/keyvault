import com.mahdiwafy.keyvault.buildplugins.cargo.configureNativeLibraryTests
import com.mahdiwafy.keyvault.buildplugins.testing.E2eToolchain
import com.mahdiwafy.keyvault.buildplugins.testing.forwardSystemProperties

plugins {
    id("keyvault.quality")
    id("keyvault.jvm-e2e")
    id("keyvault.native-crypto-consumer")
}

keyvaultE2e {
    toolchain = E2eToolchain.GPG
}

// The Kotlin side of the private channel runs over util/agent-ipc.
configureNativeLibraryTests(":util:agent-ipc")

dependencies {
    gpgE2eTestImplementation(project(":integration:testProcess"))
    gpgE2eTestImplementation(project(":common"))
    gpgE2eTestImplementation(libs.kotlinx.coroutines.core)
    gpgE2eTestImplementation(libs.kotlinx.coroutines.test)
}

tasks.named<Test>("gpgE2eTest") {
    description = "Drives a real gpg client against the real KeyVault GPG agent (Rust binary + " +
        "Kotlin IPC server), validating signing and decryption end to end."
    forwardSystemProperties(listOf("keyvault.gpgE2e.verbose", "keyvault.gpg.binDir"))
}
