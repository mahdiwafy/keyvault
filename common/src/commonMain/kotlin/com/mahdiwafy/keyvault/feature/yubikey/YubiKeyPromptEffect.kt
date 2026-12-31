package com.mahdiwafy.keyvault.feature.yubikey

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.PureYubiKeyAuthPrompt
import kotlinx.coroutines.flow.Flow

@Composable
expect fun YubiKeyPromptEffect(
    flow: Flow<PureYubiKeyAuthPrompt>,
)
