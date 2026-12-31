package com.mahdiwafy.keyvault.apple.core

import com.mahdiwafy.keyvault.common.model.VaultState
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

enum class KeyVaultVaultStatus {
    LOADING,
    NEEDS_CREATE,
    LOCKED,
    UNLOCKED,
}
/** Mirror of the SwiftUI `ScenePhase` cases the Apple apps report via [KeyVaultAppCore.setScenePhase]. */
enum class KeyVaultScenePhase {
    ACTIVE,
    INACTIVE,
    BACKGROUND,
}

/**
 * A handle that lets Swift stop an ongoing [kotlinx.coroutines.flow.Flow]
 * subscription started by one of the `observe*` functions.
 */
class KeyVaultCancellable internal constructor(
    private val onCancel: () -> Unit,
) {
    internal constructor(job: Job) : this(onCancel = { job.cancel() })

    fun cancel() {
        onCancel()
    }
}

/** A packed ARGB color as a non-negative 32-bit value, the form Swift decodes. */
internal fun Int.toArgbLong(): Long = toUInt().toLong()

internal fun VaultState.toStatus(): KeyVaultVaultStatus = when (this) {
    is VaultState.Loading -> KeyVaultVaultStatus.LOADING
    is VaultState.Create -> KeyVaultVaultStatus.NEEDS_CREATE
    is VaultState.Unlock -> KeyVaultVaultStatus.LOCKED
    is VaultState.Main -> KeyVaultVaultStatus.UNLOCKED
}
