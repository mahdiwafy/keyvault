package com.mahdiwafy.keyvault.apple.authrequest

import com.mahdiwafy.keyvault.apple.core.DetailSession
import com.mahdiwafy.keyvault.apple.core.KeyVaultCancellable
import com.mahdiwafy.keyvault.apple.model.invokeAction

/**
 * One presentation of the access request screens: the pending requests of an account, or one
 * request to confirm or deny. Methods and callbacks are main-confined.
 */
class AuthRequestSession internal constructor(
    private val subscribe: (
        publish: (AuthRequestScreenSnapshot, Map<String, () -> Unit>) -> Unit,
        finish: () -> Unit,
    ) -> KeyVaultCancellable,
) {
    private val session = DetailSession<AuthRequestScreenSnapshot, Map<String, () -> Unit>>()

    /** [onClose] runs once, after an answer or when the vault locks; the list never closes itself. */
    fun observe(onChange: (AuthRequestScreenSnapshot) -> Unit, onClose: () -> Unit): KeyVaultCancellable =
        session.observe(onChange, onClose, subscribe)

    fun invokeAction(id: String) = session.withActions { it.invokeAction(id) }

    fun close() = session.close()
}
