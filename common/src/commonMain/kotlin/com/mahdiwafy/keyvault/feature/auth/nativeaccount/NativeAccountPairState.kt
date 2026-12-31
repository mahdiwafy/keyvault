package com.mahdiwafy.keyvault.feature.auth.nativeaccount

import androidx.compose.runtime.Immutable
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.PairingStep

@Immutable
data class NativeAccountPairState(
    /** The pairing in progress, or `null` until it starts. */
    val step: PairingStep? = null,
    val onGiveAccess: (() -> Unit)? = null,
)
