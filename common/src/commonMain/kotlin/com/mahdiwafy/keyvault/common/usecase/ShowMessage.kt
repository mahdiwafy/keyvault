package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.ToastMessage

interface ShowMessage {
    fun copy(
        value: ToastMessage,
        target: String? = null,
    )
}
