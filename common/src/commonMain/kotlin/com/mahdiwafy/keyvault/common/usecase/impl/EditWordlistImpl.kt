package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.EditWordlistRequest
import com.mahdiwafy.keyvault.common.service.wordlist.repo.GeneratorWordlistRepository
import com.mahdiwafy.keyvault.common.usecase.EditWordlist

class EditWordlistImpl(
    private val generatorWordlistRepository: GeneratorWordlistRepository,
) : EditWordlist {
    override fun invoke(
        model: EditWordlistRequest,
    ) = ioEffect {
        val name = model.name
        generatorWordlistRepository
            .patch(
                id = model.id,
                name = name,
            )
            .bind()
    }
}
