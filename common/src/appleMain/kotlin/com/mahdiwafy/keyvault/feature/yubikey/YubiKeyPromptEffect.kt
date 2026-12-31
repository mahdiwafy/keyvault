package com.mahdiwafy.keyvault.feature.yubikey

import androidx.compose.runtime.Composable
import arrow.core.left
import com.mahdiwafy.keyvault.common.model.PureYubiKeyAuthPrompt
import com.mahdiwafy.keyvault.common.model.YubiKeyAuthPrompt
import com.mahdiwafy.keyvault.ui.CollectedEffect
import kotlinx.coroutines.flow.Flow

@Composable
actual fun YubiKeyPromptEffect(
    flow: Flow<PureYubiKeyAuthPrompt>,
) {
    CollectedEffect(flow) { event ->
        when (event) {
            is YubiKeyAuthPrompt -> event.onComplete(
                UnsupportedOperationException("YubiKey is not supported on iOS yet.").left(),
            )
        }
    }
}
