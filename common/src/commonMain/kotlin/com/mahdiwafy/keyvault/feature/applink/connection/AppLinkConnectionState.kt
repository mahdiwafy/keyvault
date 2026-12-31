package com.mahdiwafy.keyvault.feature.applink.connection

import androidx.compose.runtime.Immutable
import com.mahdiwafy.keyvault.feature.auth.keyvault.KeyVaultNetworkState

/** How this device reaches its linked apps; the same for every link. */
@Immutable
data class AppLinkConnectionState(
    val network: KeyVaultNetworkState,
    /** Saves the settings and closes the screen; `null` while they are invalid, unchanged or being saved. */
    val onSave: (() -> Unit)?,
    val isSaving: Boolean,
)
