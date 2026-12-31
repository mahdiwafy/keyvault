package com.mahdiwafy.keyvault.util.launchatlogin

internal expect object NativeLaunchAtLogin {
    fun execute(operation: Int, configuration: String): Int

    fun lastError(): String?
}
