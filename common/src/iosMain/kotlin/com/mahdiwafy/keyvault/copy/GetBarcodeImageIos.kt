package com.mahdiwafy.keyvault.copy

import androidx.compose.ui.graphics.ImageBitmap
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.BarcodeImageRequest
import com.mahdiwafy.keyvault.feature.barcodetype.GetBarcodeImage

object GetBarcodeImageIos : GetBarcodeImage {
    override fun invoke(request: BarcodeImageRequest): IO<ImageBitmap> = ioEffect {
        val width = request.size?.width ?: 1
        val height = request.size?.height ?: 1
        ImageBitmap(width, height)
    }
}
