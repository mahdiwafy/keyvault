import com.mahdiwafy.keyvault.buildplugins.KeyVaultTaskNames
import com.mahdiwafy.keyvault.buildplugins.cargo.binaryName
import com.mahdiwafy.keyvault.buildplugins.cargo.detectHostPlatform

plugins {
    id("keyvault.quality")
    id("keyvault.cargo-common")
}

val hostPlatform = detectHostPlatform()

keyvaultCargo {
    cargoBinaryName.set(hostPlatform.binaryName("keyvault-cli-agent"))
    cargoPackage.set("keyvault-cli-agent")
    register(compileTaskName = KeyVaultTaskNames.compileCliAgentUniversal)
}
