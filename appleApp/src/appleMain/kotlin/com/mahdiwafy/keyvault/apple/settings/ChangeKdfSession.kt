package com.mahdiwafy.keyvault.apple.settings

import com.mahdiwafy.keyvault.apple.auth.MasterKdfActions
import com.mahdiwafy.keyvault.apple.auth.MasterKdfHandlers
import com.mahdiwafy.keyvault.apple.core.DetailSession
import com.mahdiwafy.keyvault.apple.core.KeyVaultCancellable

/** One key derivation editor's fields and completion. Methods and callbacks are main-confined. */
class ChangeKdfSession internal constructor(
    private val subscribe: (
        publish: (ChangeKdfSnapshot, ChangeKdfActions) -> Unit,
        complete: () -> Unit,
    ) -> KeyVaultCancellable,
) {
    private val session = DetailSession<ChangeKdfSnapshot, ChangeKdfActions>()

    fun observe(onChange: (ChangeKdfSnapshot) -> Unit, onClose: () -> Unit): KeyVaultCancellable =
        session.observe(onChange, onClose, subscribe)

    fun setPassword(text: String) = session.withActions { it.setPassword?.invoke(text) }

    val kdf: MasterKdfActions = MasterKdfActions { block -> session.withActions { block(it.kdf) } }

    fun submit() = session.withActions { it.submit?.invoke() }

    fun close() = session.close()
}

internal data class ChangeKdfActions(
    val setPassword: ((String) -> Unit)? = null,
    val kdf: MasterKdfHandlers = MasterKdfHandlers(),
    val submit: (() -> Unit)? = null,
)
