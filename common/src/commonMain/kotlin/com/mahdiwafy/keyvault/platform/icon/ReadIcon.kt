package com.mahdiwafy.keyvault.platform.icon

import com.mahdiwafy.keyvault.common.io.runCatchingNonFatal
import com.mahdiwafy.keyvault.common.service.file.FileAccessToken
import com.mahdiwafy.keyvault.common.service.file.FileService
import com.mahdiwafy.keyvault.common.service.file.useDroppedCopy
import com.mahdiwafy.keyvault.feature.filepicker.FilePickerResult
import com.mahdiwafy.keyvault.util.io.limitedTo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import kotlinx.io.readByteArray

internal suspend fun FileService.readIconPng(info: FilePickerResult): String? = useDroppedCopy(info.uri.toString()) {
    runCatchingNonFatal {
        val bytes = withContext(Dispatchers.IO) {
            require((info.size ?: 0L) <= MAX_ICON_INPUT)
            readFromFile(info.uri.toString(), info.accessToken?.let(::FileAccessToken)) { source ->
                source.limitedTo(MAX_ICON_INPUT.toLong()).readByteArray()
            }
        }
        withContext(Dispatchers.Default) {
            normalizeIcon(bytes)
        }
    }.getOrNull()
}
