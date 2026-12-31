import com.mahdiwafy.keyvault.buildplugins.KeyVaultTaskNames
import com.mahdiwafy.keyvault.buildplugins.cargo.binaryName
import com.mahdiwafy.keyvault.buildplugins.cargo.detectHostPlatform

plugins {
    id("keyvault.quality")
    id("keyvault.cargo-common")
}

val hostPlatform = detectHostPlatform()

keyvaultCargo {
    cargoBinaryName.set(hostPlatform.binaryName("keyvault-browser-host"))
    cargoPackage.set("keyvault-browser-host")
    register(compileTaskName = KeyVaultTaskNames.compileBrowserHostUniversal)
}
