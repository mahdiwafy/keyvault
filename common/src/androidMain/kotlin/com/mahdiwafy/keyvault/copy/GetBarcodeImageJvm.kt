package com.mahdiwafy.keyvault.copy

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.createBitmap
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.BarcodeImageRequest
import com.mahdiwafy.keyvault.feature.barcodetype.GetBarcodeImage
import com.mahdiwafy.keyvault.util.encode
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.Dispatchers

/**
 * @author Wafy
 */
class GetBarcodeImageJvm(
    private val dispatcher: CoroutineContext = Dispatchers.Default,
) : GetBarcodeImage {

    override fun invoke(
        request: BarcodeImageRequest,
    ): IO<ImageBitmap> = ioEffect(dispatcher) {
        val bitMatrix = request.encode()
        val width = bitMatrix.width
        val height = bitMatrix.height
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            for (x in 0 until width) {
                val color = if (bitMatrix.get(x, y)) {
                    -0x1000000
                } else {
                    -0x1
                }
                pixels[y * width + x] = color
            }
        }
        val bitmap = createBitmap(width, height)
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
        bitmap.asImageBitmap()
    }
}
