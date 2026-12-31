import com.mahdiwafy.keyvault.buildplugins.KeyVaultTaskNames
import com.mahdiwafy.keyvault.buildplugins.cargo.detectHostPlatform
import com.mahdiwafy.keyvault.buildplugins.cargo.dynamicLibraryName

plugins {
    id("keyvault.quality")
    id("keyvault.cargo-common")
}

val hostPlatform = detectHostPlatform()
val desktopLibBinaryName = if (hostPlatform.isWindows) "keyvault-lib.dll" else "keyvault-lib"
val cargoLibraryBinaryName = hostPlatform.dynamicLibraryName("keyvault")

keyvaultCargo {
    cargoBinaryName.set(cargoLibraryBinaryName)
    packagedBinaryName.set(desktopLibBinaryName)
    register(compileTaskName = KeyVaultTaskNames.compileNativeUniversal)
}
