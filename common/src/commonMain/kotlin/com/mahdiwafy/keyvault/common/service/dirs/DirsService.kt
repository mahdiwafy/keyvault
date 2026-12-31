package com.mahdiwafy.keyvault.common.service.dirs

import com.mahdiwafy.keyvault.common.io.IO
import kotlinx.io.Sink

interface DirsService {
    fun saveToDownloads(
        fileName: String,
        write: suspend (Sink) -> Unit,
    ): IO<String?>
}
