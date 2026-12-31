package com.mahdiwafy.keyvault.apple.applink

import com.mahdiwafy.keyvault.apple.auth.KeyVaultNetworkSnapshot

/** How this device reaches its linked apps; the same for every link. */
data class AppLinkConnectionSnapshot(
    /** `false` until the producer emits. */
    val loaded: Boolean,
    val network: KeyVaultNetworkSnapshot,
    /** `false` while the settings are invalid, unchanged or being saved. */
    val canSave: Boolean,
    val isSaving: Boolean,
) {
    companion object {
        val empty = AppLinkConnectionSnapshot(
            loaded = false,
            network = KeyVaultNetworkSnapshot.empty,
            canSave = false,
            isSaving = false,
        )
    }
}
