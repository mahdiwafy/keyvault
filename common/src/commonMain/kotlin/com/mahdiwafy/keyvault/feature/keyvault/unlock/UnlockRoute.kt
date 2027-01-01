package com.mahdiwafy.keyvault.feature.keyvault.unlock

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.VaultState
import com.mahdiwafy.keyvault.feature.navigation.Route

class UnlockRoute(
    /**
     * Unlocks a vault with the key derived from a
     * given password.
     */
    val unlockVaultByMasterPassword: VaultState.Unlock.WithPassword,
    val unlockVaultByBiometric: VaultState.Unlock.WithBiometric?,
    val unlockVaultByYubiKey: VaultState.Unlock.WithYubiKey?,
    val lockInfo: VaultState.Unlock.LockInfo?,
    val unlockVaultByFido2: VaultState.Unlock.WithFido2? = null,
    val autoPrompt: VaultState.Unlock.AutoPrompt = VaultState.Unlock.AutoPrompt.Biometric,
    val unlockVaultByPin: VaultState.Unlock.WithPin? = null,
) : Route {
    @Composable
    override fun Content() {
        UnlockScreen(
            unlockVaultByMasterPassword = unlockVaultByMasterPassword,
            unlockVaultByBiometric = unlockVaultByBiometric,
            unlockVaultByYubiKey = unlockVaultByYubiKey,
            lockInfo = lockInfo,
            unlockVaultByFido2 = unlockVaultByFido2,
            autoPrompt = autoPrompt,
            unlockVaultByPin = unlockVaultByPin,
        )
    }
}
