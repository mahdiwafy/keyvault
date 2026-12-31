import com.mahdiwafy.keyvault.buildplugins.cargo.configureNativeLibraryTests
import com.mahdiwafy.keyvault.buildplugins.testing.E2eToolchain
import com.mahdiwafy.keyvault.buildplugins.testing.forwardSystemProperties

plugins {
    id("keyvault.quality")
    id("keyvault.jvm-e2e")
    id("keyvault.native-crypto-consumer")
}

keyvaultE2e {
    toolchain = E2eToolchain.SSH
}

// The Kotlin side of the private channel runs over util/agent-ipc.
configureNativeLibraryTests(":util:agent-ipc")

dependencies {
    sshE2eTestImplementation(project(":integration:testProcess"))
    sshE2eTestImplementation(project(":common"))
    sshE2eTestImplementation(project(":util:crypto"))
    sshE2eTestImplementation(libs.kotlinx.coroutines.core)
    sshE2eTestImplementation(libs.kotlinx.coroutines.test)
}

tasks.named<Test>("sshE2eTest") {
    description = "Drives real OpenSSH clients against the real KeyVault SSH agent (Rust binary + " +
        "Kotlin IPC server), validating key listing and signing end to end."
    forwardSystemProperties(listOf("keyvault.sshE2e.verbose"))
}
