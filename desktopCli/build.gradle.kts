import com.mahdiwafy.keyvault.buildplugins.KeyVaultTaskNames
import com.mahdiwafy.keyvault.buildplugins.cargo.binaryName
import com.mahdiwafy.keyvault.buildplugins.cargo.detectHostPlatform

plugins {
    id("keyvault.quality")
    id("keyvault.cargo-common")
}

val hostPlatform = detectHostPlatform()

keyvaultCargo {
    cargoBinaryName.set(hostPlatform.binaryName("keyvault"))
    cargoPackage.set("keyvault-cli")
    register(compileTaskName = KeyVaultTaskNames.compileCliUniversal)
}
