package com.mahdiwafy.keyvault.apple.send

import com.mahdiwafy.keyvault.apple.core.DetailSession
import com.mahdiwafy.keyvault.apple.core.KeyVaultCancellable
import com.mahdiwafy.keyvault.apple.model.invokeAction

/** One presentation's Send producer and actions. Methods and callbacks are main-confined. */
class SendDetailSession internal constructor(
    private val subscribe: (
        publish: (SendDetailSnapshot, SendDetailActions) -> Unit,
        publishTotp: (SendDetailTotpSnapshot?) -> Unit,
    ) -> KeyVaultCancellable,
) {
    private val session = DetailSession<SendDetailSnapshot, SendDetailActions>()

    fun observe(
        onChange: (SendDetailSnapshot) -> Unit,
        onTotpChange: (SendDetailTotpSnapshot?) -> Unit,
    ): KeyVaultCancellable = session.observe(onChange) { publish ->
        subscribe(publish, session.gated(onTotpChange))
    }

    fun invokeAction(id: String) = session.withActions { it.items.invokeAction(id) }

    fun sendCopy() = session.withActions { it.copy?.invoke() }

    fun sendShare() = session.withActions { it.share?.invoke() }

    fun sendEdit() = session.withActions { it.edit?.invoke() }

    fun close() = session.close()
}

internal data class SendDetailActions(
    val items: Map<String, () -> Unit> = emptyMap(),
    val copy: (() -> Unit)? = null,
    val share: (() -> Unit)? = null,
    val edit: (() -> Unit)? = null,
)
