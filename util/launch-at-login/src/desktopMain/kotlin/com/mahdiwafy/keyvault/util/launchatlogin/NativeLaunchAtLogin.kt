package com.mahdiwafy.keyvault.util.launchatlogin

import com.mahdiwafy.keyvault.util.ffi.JniLibrary

internal actual object NativeLaunchAtLogin {
    private val library = JniLibrary(
        name = "keyvault_launch_at_login_jni",
        pathProperty = "keyvault.nativeLaunchAtLogin.libraryPath",
        unavailable = { cause ->
            LaunchAtLoginException(LaunchAtLoginError.UNAVAILABLE, "Native library unavailable", cause)
        },
        verify = {
            if (NativeLaunchAtLoginJni.abiVersion() != 1) {
                throw LaunchAtLoginException(LaunchAtLoginError.UNAVAILABLE, "Unsupported launch-at-login ABI")
            }
        },
    )

    actual fun execute(operation: Int, configuration: String): Int {
        library.ensureLoaded()
        return NativeLaunchAtLoginJni.execute(operation, configuration)
    }

    actual fun lastError(): String? = NativeLaunchAtLoginJni.lastError()
}
