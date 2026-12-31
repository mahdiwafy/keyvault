package com.mahdiwafy.keyvault.copy

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.BarcodeImageRequest
import com.mahdiwafy.keyvault.feature.barcodetype.GetBarcodeImage
import com.mahdiwafy.keyvault.util.encode
import com.google.zxing.client.j2se.MatrixToImageConfig
import com.google.zxing.client.j2se.MatrixToImageWriter
import com.google.zxing.common.BitMatrix
import java.io.ByteArrayOutputStream
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.Dispatchers
import org.jetbrains.skia.Image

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
        val bitmap = bitMatrix.streamAsPng()
            .toByteArray()
            .let(Image::makeFromEncoded)
            .toComposeImageBitmap()
        bitmap
    }

    /**
     * returns a [ByteArrayOutputStream] representation of the QR code
     * @return qrcode as stream
     */
    private fun BitMatrix.streamAsPng(): ByteArrayOutputStream {
        val stream = ByteArrayOutputStream()
        MatrixToImageWriter.writeToStream(
            this,
            "png",
            stream,
            MatrixToImageConfig(),
        )
        return stream
    }
}
