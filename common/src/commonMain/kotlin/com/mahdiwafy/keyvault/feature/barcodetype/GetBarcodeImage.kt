package com.mahdiwafy.keyvault.feature.barcodetype

import androidx.compose.ui.graphics.ImageBitmap
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.BarcodeImageRequest

interface GetBarcodeImage : (BarcodeImageRequest) -> IO<ImageBitmap>
