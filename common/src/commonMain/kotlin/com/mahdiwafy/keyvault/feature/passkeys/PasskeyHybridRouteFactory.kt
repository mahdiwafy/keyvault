package com.mahdiwafy.keyvault.feature.passkeys

import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.qr.VaultQrScan

/** Bound by apps that handle cross-device passkey QR codes in the app; absent on other platforms. */
interface PasskeyHybridRouteFactory {
    fun create(scan: VaultQrScan? = null): Route
}
