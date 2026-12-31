import com.mahdiwafy.keyvault.buildplugins.KeyVaultTaskNames
import com.mahdiwafy.keyvault.buildplugins.cargo.binaryName
import com.mahdiwafy.keyvault.buildplugins.cargo.detectHostPlatform

plugins {
    id("keyvault.quality")
    id("keyvault.cargo-common")
}

val hostPlatform = detectHostPlatform()
val sshAgentBinaryName = hostPlatform.binaryName("keyvault-ssh-agent")

keyvaultCargo {
    cargoBinaryName.set(sshAgentBinaryName)
    register(compileTaskName = KeyVaultTaskNames.compileSshAgentUniversal)
}
