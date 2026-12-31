package com.mahdiwafy.keyvault.feature.qr

import com.mahdiwafy.keyvault.feature.navigation.RouteForResult

/** Bound by apps that include live camera scanning; absent on other platforms. */
interface ScanQrRouteFactory {
    fun create(): RouteForResult<String>

    fun createVault(passkeys: Boolean): RouteForResult<VaultQrScan>
}
