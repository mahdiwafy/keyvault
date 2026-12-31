package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.text.TextService
import com.mahdiwafy.keyvault.common.usecase.ReadWordlistFromFile
import com.mahdiwafy.keyvault.util.io.useLines

class ReadWordlistFromFileImpl(
    private val textService: TextService,
) : ReadWordlistFromFile {
    override fun invoke(
        uri: String,
    ): IO<List<String>> = ioEffect {
        textService.readFromFile(uri).useLines { lines ->
            with(ReadWordlistUtil) {
                lines.parseAsWordlist()
            }
        }
    }
}
