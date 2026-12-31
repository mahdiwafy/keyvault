package com.mahdiwafy.keyvault.feature.home.vault.screen

internal enum class VaultListWriteActionPolicy {
    Hide,
    Allow,
}

internal fun vaultListWriteActionPolicy(
    capability: WriteCapability,
    selectionActive: Boolean,
): VaultListWriteActionPolicy = when {
    selectionActive -> VaultListWriteActionPolicy.Hide
    capability == WriteCapability.Allowed -> VaultListWriteActionPolicy.Allow
    else -> VaultListWriteActionPolicy.Hide
}
