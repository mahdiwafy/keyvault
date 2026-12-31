package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.icon.IconResolver
import com.mahdiwafy.keyvault.common.service.icon.readIconResponse
import com.mahdiwafy.keyvault.common.usecase.GetIconImage
import com.mahdiwafy.keyvault.feature.favicon.IconRequest
import io.ktor.http.Url
import kotlinx.coroutines.Dispatchers

class GetIconImageImpl(
    private val iconResolver: IconResolver,
) : GetIconImage {
    override fun invoke(
        request: IconRequest,
    ): IO<ByteArray?> = ioEffect(Dispatchers.Default) {
        val icon = iconResolver.resolve(request)
            ?: return@ioEffect null
        icon
            .request { httpClient, url ->
                httpClient.readIconResponse(
                    url = Url(url),
                    maxBytes = MAX_ICON_BYTES,
                )
            }
            .bytes
    }

    companion object {
        const val MAX_ICON_BYTES = 1024L * 1024L
    }
}
