package com.mahdiwafy.keyvault.feature.auth.nativeaccount.sync

import androidx.compose.runtime.Immutable
import com.mahdiwafy.keyvault.feature.auth.keyvault.KeyVaultNetworkState

@Immutable
internal data class NativeAccountRelayState(
    val network: KeyVaultNetworkState,
    val onCopyRelay: (() -> Unit)?,
    val onSave: (() -> Unit)?,
)
