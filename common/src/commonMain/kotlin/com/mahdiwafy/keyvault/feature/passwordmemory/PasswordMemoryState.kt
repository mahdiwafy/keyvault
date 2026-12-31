package com.mahdiwafy.keyvault.feature.passwordmemory

import androidx.compose.runtime.Immutable
import com.mahdiwafy.keyvault.feature.auth.common.TextFieldModel

@Immutable
data class PasswordMemoryState(
    val password: TextFieldModel = TextFieldModel.empty,
    val onVerify: (() -> Unit)? = null,
    val onClose: (() -> Unit)? = null,
)
