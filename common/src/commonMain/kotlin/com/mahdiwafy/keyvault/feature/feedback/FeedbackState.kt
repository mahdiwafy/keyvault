package com.mahdiwafy.keyvault.feature.feedback

import com.mahdiwafy.keyvault.feature.auth.common.TextFieldModel

data class FeedbackState(
    val message: TextFieldModel,
    val onClear: (() -> Unit)? = null,
    val onSendClick: (() -> Unit)? = null,
)
