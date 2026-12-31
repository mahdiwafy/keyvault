package com.mahdiwafy.keyvault.feature.biometric

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.PureBiometricAuthPrompt
import kotlinx.coroutines.flow.Flow

@Composable
expect fun BiometricPromptEffect(
    flow: Flow<PureBiometricAuthPrompt>,
)
