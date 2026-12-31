import com.mahdiwafy.keyvault.buildplugins.KeyVaultTaskNames
import com.mahdiwafy.keyvault.buildplugins.cargo.binaryName
import com.mahdiwafy.keyvault.buildplugins.cargo.detectHostPlatform

plugins {
    id("keyvault.quality")
    id("keyvault.cargo-common")
}

val hostPlatform = detectHostPlatform()
val gpgAgentBinaryName = hostPlatform.binaryName("keyvault-gpg-agent")

keyvaultCargo {
    cargoBinaryName.set(gpgAgentBinaryName)
    register(compileTaskName = KeyVaultTaskNames.compileGpgAgentUniversal)
}
