package com.mahdiwafy.keyvault.apple.send

import com.mahdiwafy.keyvault.apple.KeyVaultCore
import com.mahdiwafy.keyvault.apple.core.CoreControllers

/**
 * The Send list and Send details. Reached through [KeyVaultCore.send].
 */
class KeyVaultSendCore internal constructor(
    private val controllers: CoreControllers,
) {
    private val sendListController get() = controllers.sendListController
    private val sendDetailController get() = controllers.sendDetailController
    private val navigationStackController get() = controllers.navigationStackController

    // Send list / detail

    fun makeSendListSession(): SendListSession = sendListController.makeSession()

    /** A session for a filtered Send list pushed onto a navigation stack, such as an account's Sends. */
    fun makeEntrySendListSession(instanceId: Long): SendListSession =
        navigationStackController.makeEntrySendListSession(instanceId)

    fun makeSendDetailSession(itemId: String, accountId: String): SendDetailSession =
        sendDetailController.makeSession(itemId, accountId)
}
