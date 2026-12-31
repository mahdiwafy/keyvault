package com.mahdiwafy.keyvault.common.service.clipboard

interface ClipboardService {
    fun setPrimaryClip(
        value: String,
        concealed: Boolean,
    )

    fun clearPrimaryClip()

    fun hasCopyNotification(): Boolean
}
