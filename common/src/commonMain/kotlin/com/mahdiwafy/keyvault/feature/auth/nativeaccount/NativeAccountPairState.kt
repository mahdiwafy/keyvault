package com.mahdiwafy.keyvault.feature.auth.nativeaccount

import androidx.compose.runtime.Immutable
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.PairingStep
import com.mahdiwafy.keyvault.provider.keyvault.enroll.KeyVaultPairingError

@Immutable
data class NativeAccountPairState(
    /** The pairing in progress, or `null` until it starts. */
    val step: PairingStep? = null,
    val onGiveAccess: (() -> Unit)? = null,
) {
    val pairingRequiresPremium: Boolean
        get() = when (step) {
            is PairingStep.Failed -> step.error
            is PairingStep.ShowCode -> step.error
            else -> null
        } == KeyVaultPairingError.RELAY_PREMIUM_REQUIRED
}
