package com.mahdiwafy.keyvault.feature.auth.keyvault

import com.mahdiwafy.keyvault.core.store.bitwarden.P2pNetwork

/** Who a joining device pairs as: its name, and how it reaches the other devices. */
data class KeyVaultPairingIdentity(
    val label: String,
    val network: P2pNetwork,
)
