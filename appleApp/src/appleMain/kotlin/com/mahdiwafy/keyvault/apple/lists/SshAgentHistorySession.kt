package com.mahdiwafy.keyvault.apple.lists

import com.mahdiwafy.keyvault.apple.core.DetailSession
import com.mahdiwafy.keyvault.apple.core.KeyVaultCancellable

/** One presentation's filtered history. Methods and callbacks are main-confined. */
class SshAgentHistorySession internal constructor(
    private val subscribe: (publish: (SshAgentHistorySnapshot) -> Unit) -> KeyVaultCancellable,
) {
    private val session = DetailSession<SshAgentHistorySnapshot, Unit>()

    fun observe(onChange: (SshAgentHistorySnapshot) -> Unit): KeyVaultCancellable =
        session.observe(onChange) { publish -> subscribe { publish(it, Unit) } }

    fun close() = session.close()
}
