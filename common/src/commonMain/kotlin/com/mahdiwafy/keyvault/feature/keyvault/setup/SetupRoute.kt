package com.mahdiwafy.keyvault.feature.keyvault.setup

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.VaultState
import com.mahdiwafy.keyvault.feature.navigation.Route

data class SetupRoute(
    /**
     * Creates a vault with the key derived from a
     * given password.
     */
    val createVaultWithMasterPassword: VaultState.Create.WithPassword,
    val createVaultWithMasterPasswordAndBiometric: VaultState.Create.WithBiometric?,
) : Route {
    @Composable
    override fun Content() {
        SetupScreen(
            createVaultWithMasterPassword = createVaultWithMasterPassword,
            createVaultWithMasterPasswordAndBiometric = createVaultWithMasterPasswordAndBiometric,
        )
    }
}
