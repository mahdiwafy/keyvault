package com.mahdiwafy.keyvault.apple.vault

import com.mahdiwafy.keyvault.apple.core.DetailSession
import com.mahdiwafy.keyvault.apple.core.KeyVaultCancellable
import com.mahdiwafy.keyvault.apple.model.TotpFieldSnapshot

/** One Recents sheet's producer, tab selection, and observation lifetime. */
class RecentsSession internal constructor(
    private val subscribe: (
        onListDelta: (VaultListDelta) -> Unit,
        publishTabs: (RecentsTabsSnapshot, ((String) -> Unit)?) -> Unit,
        publishTotp: (Map<String, TotpFieldSnapshot>) -> Unit,
    ) -> KeyVaultCancellable,
) {
    private val session = DetailSession<RecentsTabsSnapshot, ((String) -> Unit)?>()

    /**
     * Starts once, on Main. Tabs and TOTP are delivered on Main; list deltas arrive off-main
     * for conversion by the shared Swift delta pump. Its generation rejects in-flight deltas on close.
     * Cancelling the returned observation closes all three channels and this session's producer.
     */
    fun observe(
        onListDelta: (VaultListDelta) -> Unit,
        onTabs: (RecentsTabsSnapshot) -> Unit,
        onTotp: (Map<String, TotpFieldSnapshot>) -> Unit,
    ): KeyVaultCancellable = session.observe(onTabs) { publish ->
        subscribe(onListDelta, publish, session.gated(onTotp))
    }

    fun setTab(key: String) = session.withActions { it?.invoke(key) }

    fun close() = session.close()
}
