package com.mahdiwafy.keyvault.apple.applink

import com.mahdiwafy.keyvault.apple.KeyVaultCore
import com.mahdiwafy.keyvault.apple.auth.KeyVaultPairingSession
import com.mahdiwafy.keyvault.apple.core.CoreControllers
import com.mahdiwafy.keyvault.apple.keyvaultsync.KeyVaultDevicesSession

/**
 * Linking this app with the apps of other devices. Reached through [KeyVaultCore.appLink].
 */
class KeyVaultAppLinkCore internal constructor(
    private val controllers: CoreControllers,
) {
    private val context get() = controllers.context
    private val navigationStackController get() = controllers.navigationStackController

    /**
     * Pairs this app with the app of another device; this device [scan]s the code of the
     * other one, or shows its own.
     */
    fun makeAppLinkPairingSession(scan: Boolean): KeyVaultPairingSession =
        KeyVaultPairingSession(context, scan).apply {
            navigationInterceptorProvider = { navigationStackController.interceptor(it) }
        }

    /** The devices of the link of this app. */
    fun makeAppLinkDevicesSession(): KeyVaultDevicesSession =
        KeyVaultDevicesSession(context, KeyVaultDevicesSession.Target.AppLink).apply {
            navigationInterceptorProvider = { navigationStackController.interceptor(it) }
        }

    fun makeWebShareSession(itemId: String?): WebShareSession =
        WebShareSession(context, itemId, navigationStackController::interceptor)

    fun makeVaultAuthenticatorSession(result: VaultQrResult, fallback: String): VaultAuthenticatorSession =
        VaultAuthenticatorSession(context, result, fallback)

    fun makePhoneShareSession(): PhoneShareSession =
        PhoneShareSession(context, navigationStackController::interceptor)

    fun makeAppLinkSession(): AppLinkSession = AppLinkSession(context).apply {
        navigationInterceptorProvider = { navigationStackController.interceptor(it) }
    }

    /** How this device reaches its linked apps. */
    fun makeAppLinkConnectionSession(): AppLinkConnectionSession = AppLinkConnectionSession(context).apply {
        navigationInterceptorProvider = { navigationStackController.interceptor(it) }
    }
}
