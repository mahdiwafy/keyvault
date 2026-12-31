package com.mahdiwafy.keyvault.apple.watchtower

import com.mahdiwafy.keyvault.apple.core.DetailSession
import com.mahdiwafy.keyvault.apple.core.KeyVaultCancellable
import com.mahdiwafy.keyvault.apple.model.invokeAction

/** A dashboard's filters and actions, independent of shared Watchtower preferences. Main-confined. */
class WatchtowerSession internal constructor(
    private val subscribe: (publish: (WatchtowerSnapshot, WatchtowerSessionActions) -> Unit) -> KeyVaultCancellable,
) {
    private val session = DetailSession<WatchtowerSnapshot, WatchtowerSessionActions>()

    fun observe(onChange: (WatchtowerSnapshot) -> Unit): KeyVaultCancellable = session.observe(onChange, subscribe)
    fun invokeWatchtowerAction(id: String) = session.withActions { it.actions.invokeAction(id) }
    fun invokeWatchtowerFilter(id: String) = session.withActions { it.filters[id]?.invoke() }
    fun clearWatchtowerFilters() = session.withActions { it.clearFilters?.invoke() }
    fun close() = session.close()
}

internal data class WatchtowerSessionActions(
    val actions: Map<String, () -> Unit> = emptyMap(),
    val filters: Map<String, () -> Unit> = emptyMap(),
    val clearFilters: (() -> Unit)? = null,
)
