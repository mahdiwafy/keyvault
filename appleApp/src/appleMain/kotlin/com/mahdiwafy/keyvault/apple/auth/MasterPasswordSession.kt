package com.mahdiwafy.keyvault.apple.auth

import com.mahdiwafy.keyvault.apple.core.DetailSession
import com.mahdiwafy.keyvault.apple.core.KeyVaultCancellable

/** One unlock or setup form. Methods and callbacks are main-confined. */
class MasterPasswordSession internal constructor(
    private val subscribe: (publish: (MasterPasswordSnapshot, MasterPasswordActions) -> Unit) -> KeyVaultCancellable,
) {
    private val session = DetailSession<MasterPasswordSnapshot, MasterPasswordActions>()

    fun observe(onChange: (MasterPasswordSnapshot) -> Unit): KeyVaultCancellable = session.observe(onChange, subscribe)

    fun setPassword(text: String) = session.withActions { it.setPassword?.invoke(text) }

    fun setBiometric(enabled: Boolean) = session.withActions { it.setBiometric?.invoke(enabled) }

    fun setCrashlytics(enabled: Boolean) = session.withActions { it.setCrashlytics?.invoke(enabled) }

    /** The key derivation of a new vault. */
    val kdf: MasterKdfActions = MasterKdfActions { block -> session.withActions { block(it.kdf) } }

    fun setKdfExpanded(expanded: Boolean) = session.withActions { it.setKdfExpanded?.invoke(expanded) }

    fun submit() = session.withActions { it.submit?.invoke() }

    fun close() = session.close()
}

internal data class MasterPasswordActions(
    val setPassword: ((String) -> Unit)? = null,
    val setBiometric: ((Boolean) -> Unit)? = null,
    val setCrashlytics: ((Boolean) -> Unit)? = null,
    val kdf: MasterKdfHandlers = MasterKdfHandlers(),
    val setKdfExpanded: ((Boolean) -> Unit)? = null,
    val submit: (() -> Unit)? = null,
)
