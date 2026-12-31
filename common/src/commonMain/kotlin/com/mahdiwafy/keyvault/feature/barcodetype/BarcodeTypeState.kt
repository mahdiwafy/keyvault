package com.mahdiwafy.keyvault.feature.barcodetype

import com.mahdiwafy.keyvault.common.model.BarcodeImageRequest
import com.mahdiwafy.keyvault.ui.FlatItemAction

data class BarcodeTypeState(
    val format: Format,
    val request: BarcodeImageRequest,
    val onClose: (() -> Unit)? = null,
) {
    data class Format(
        val format: String,
        val options: List<FlatItemAction>,
    )
}
