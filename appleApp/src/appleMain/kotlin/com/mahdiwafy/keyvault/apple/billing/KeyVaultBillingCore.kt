package com.mahdiwafy.keyvault.apple.billing

import com.mahdiwafy.keyvault.apple.KeyVaultCore
import com.mahdiwafy.keyvault.apple.core.CoreControllers
import com.mahdiwafy.keyvault.apple.core.KeyVaultCancellable

/**
 * Subscriptions, in-app purchases and the Apple license. Reached through [KeyVaultCore.billing].
 */
class KeyVaultBillingCore internal constructor(
    private val controllers: CoreControllers,
) {
    private val subscriptionsController get() = controllers.subscriptionsController

    // Subscriptions / in-app purchases

    fun observeSubscriptions(
        onChange: (SubscriptionsSnapshot) -> Unit,
    ): KeyVaultCancellable = subscriptionsController.observeSubscriptions(onChange)

    fun purchaseSubscription(id: String) = subscriptionsController.purchase(id)

    fun restorePurchases() = subscriptionsController.restorePurchases()

    fun manageSubscriptions() = subscriptionsController.manageSubscriptions()

    fun startBilling() = subscriptionsController.start()

    fun refreshBilling() = subscriptionsController.refresh()

    fun syncAppleLicense() = subscriptionsController.syncLicense()

    fun linkAppleLicense(value: String) = subscriptionsController.linkLicense(value)

    fun removeAppleLicense() = subscriptionsController.removeLicense()

    fun refreshAppleLicense() = subscriptionsController.refreshLicense()
}
