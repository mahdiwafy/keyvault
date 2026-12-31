package com.mahdiwafy.keyvault.apple.lists

import com.mahdiwafy.keyvault.apple.core.DetailSession
import com.mahdiwafy.keyvault.apple.core.KeyVaultCancellable

/** One presentation's filtered request log. Methods and callbacks are main-confined. */
class CliAgentHistorySession internal constructor(
    private val subscribe: (publish: (CliAgentHistorySnapshot) -> Unit) -> KeyVaultCancellable,
) {
    private val session = DetailSession<CliAgentHistorySnapshot, Unit>()

    fun observe(onChange: (CliAgentHistorySnapshot) -> Unit): KeyVaultCancellable =
        session.observe(onChange) { publish -> subscribe { publish(it, Unit) } }

    fun close() = session.close()
}
