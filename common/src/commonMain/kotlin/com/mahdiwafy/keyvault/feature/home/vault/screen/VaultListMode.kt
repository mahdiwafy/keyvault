package com.mahdiwafy.keyvault.feature.home.vault.screen

sealed interface VaultListMode {
    data object Normal : VaultListMode

    data object Find : VaultListMode
}
