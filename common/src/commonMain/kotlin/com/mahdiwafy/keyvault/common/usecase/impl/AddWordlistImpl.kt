package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.AddWordlistRequest
import com.mahdiwafy.keyvault.common.service.file.FileService
import com.mahdiwafy.keyvault.common.service.file.deleteDroppedCopy
import com.mahdiwafy.keyvault.common.service.wordlist.repo.GeneratorWordlistRepository
import com.mahdiwafy.keyvault.common.usecase.AddWordlist
import com.mahdiwafy.keyvault.common.usecase.ReadWordlistFromFile
import com.mahdiwafy.keyvault.common.usecase.ReadWordlistFromUrl

class AddWordlistImpl(
    private val generatorWordlistRepository: GeneratorWordlistRepository,
    private val readWordlistFromFile: ReadWordlistFromFile,
    private val readWordlistFromUrl: ReadWordlistFromUrl,
    private val fileService: FileService,
) : AddWordlist {
    override fun invoke(
        model: AddWordlistRequest,
    ) = ioEffect {
        val name = model.name
        val wordlist = when (model.wordlist) {
            is AddWordlistRequest.Wordlist.FromFile -> {
                val uri = model.wordlist.uri
                readWordlistFromFile(uri)
                    .bind()
            }

            is AddWordlistRequest.Wordlist.FromUrl -> {
                val uri = model.wordlist.url
                readWordlistFromUrl(uri)
                    .bind()
            }

            is AddWordlistRequest.Wordlist.FromList -> model.wordlist.list
        }
        val invalidWordlist = wordlist.any { ReadWordlistUtil.wordErrorOrNull(it) != null }
        if (invalidWordlist) {
            throw IllegalStateException("Failed to parse the wordlist!")
        }
        generatorWordlistRepository
            .post(
                name = name,
                wordlist = wordlist,
            )
            .bind()
        // A dropped file may arrive as a managed copy that only this
        // import needs. A failed import keeps it, so it can be retried.
        if (model.wordlist is AddWordlistRequest.Wordlist.FromFile) {
            fileService.deleteDroppedCopy(model.wordlist.uri)
        }
    }
}
