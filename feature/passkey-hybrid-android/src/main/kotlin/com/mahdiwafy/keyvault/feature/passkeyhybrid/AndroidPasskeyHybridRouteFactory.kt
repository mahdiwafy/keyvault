package com.mahdiwafy.keyvault.feature.passkeyhybrid

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.passkeys.PasskeyHybridRouteFactory
import com.mahdiwafy.keyvault.feature.qr.VaultQrScan

object AndroidPasskeyHybridRouteFactory : PasskeyHybridRouteFactory {
    override fun create(scan: VaultQrScan?): Route = HybridSignInRoute(scan)
}

internal class HybridSignInRoute(private val scan: VaultQrScan? = null) : Route {
    @Composable
    override fun Content() {
        HybridSignInScreen(produceHybridSignInState(), scan)
    }
}
