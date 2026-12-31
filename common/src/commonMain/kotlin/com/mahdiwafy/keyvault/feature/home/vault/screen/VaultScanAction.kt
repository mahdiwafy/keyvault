package com.mahdiwafy.keyvault.feature.home.vault.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.mahdiwafy.keyvault.feature.applink.AppLinkPairScreen
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.feature.passkeys.PasskeyHybridRouteFactory
import com.mahdiwafy.keyvault.feature.qr.ScanQrRouteFactory
import com.mahdiwafy.keyvault.feature.qr.VaultQrAction
import com.mahdiwafy.keyvault.feature.qr.VaultQrScan
import com.mahdiwafy.keyvault.feature.sharing.ShareProfile
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.scanqr_title
import com.mahdiwafy.keyvault.res.scanqr_unsupported_error
import org.koin.compose.currentKoinScope

internal data class VaultScanAction(val onClick: () -> Unit)

/** Returns `null` on platforms without a camera scanner, such as desktop. */
@Composable
internal fun vaultScanAction(): VaultScanAction? {
    val controller = LocalNavigationController.current
    val koin = currentKoinScope()
    val camera = remember(koin) { koin.getOrNull<ScanQrRouteFactory>() } ?: return null
    val passkeys = remember(koin) { koin.getOrNull<PasskeyHybridRouteFactory>() }

    fun open(scan: VaultQrScan) {
        val route = when (scan.action) {
            VaultQrAction.PASSKEY -> passkeys?.create(scan)
            VaultQrAction.BROWSER -> VaultShareRoute(camera, ShareProfile.Fill, initial = scan)
            VaultQrAction.WEB -> VaultShareRoute(camera, ShareProfile.Web, initial = scan)
            else -> ScannedRoute(scan)
        }
        controller.queue(NavigationIntent.NavigateToRoute(route ?: UnsupportedScan))
    }

    return VaultScanAction {
        val route = registerRouteResultReceiver(camera.createVault(passkeys = passkeys != null)) { scan ->
            controller.queue(NavigationIntent.Pop)
            open(scan)
        }
        controller.queue(NavigationIntent.NavigateToRoute(route))
    }
}

private class ScannedRoute(private val scan: VaultQrScan) : Route {
    @Composable
    override fun Content() {
        when (scan.action) {
            VaultQrAction.PAIR -> AppLinkPairScreen(scan = true, initial = scan)
            VaultQrAction.MIGRATION -> ScannedMigrationScreen(scan)
            VaultQrAction.AUTHENTICATOR -> ScannedAuthenticatorScreen(scan)
            else -> UnsupportedScan.Content()
        }
    }
}

private object UnsupportedScan : Route {
    @Composable
    override fun Content() {
        ShareResult(Res.string.scanqr_title, Res.string.scanqr_unsupported_error)
    }
}
