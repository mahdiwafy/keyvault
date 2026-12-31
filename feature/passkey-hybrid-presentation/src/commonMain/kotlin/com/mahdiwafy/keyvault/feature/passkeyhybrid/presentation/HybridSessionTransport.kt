package com.mahdiwafy.keyvault.feature.passkeyhybrid.presentation

import com.mahdiwafy.keyvault.util.fidohybrid.HybridAuthenticator
import com.mahdiwafy.keyvault.util.fidohybrid.HybridQr
import com.mahdiwafy.keyvault.util.fidohybrid.HybridRelay

fun interface HybridSessionTransport {
    /** The transport must invoke guard before every send and finish delivery before returning success. */
    suspend fun run(
        qr: HybridQr,
        relay: HybridRelay,
        guard: () -> Unit,
        onWaiting: () -> Unit,
        authenticator: HybridAuthenticator,
    ): Boolean
}
