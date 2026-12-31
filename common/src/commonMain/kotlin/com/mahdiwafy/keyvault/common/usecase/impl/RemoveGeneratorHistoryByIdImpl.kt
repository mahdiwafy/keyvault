package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.android.downloader.journal.GeneratorHistoryRepository
import com.mahdiwafy.keyvault.common.usecase.RemoveGeneratorHistoryById

class RemoveGeneratorHistoryByIdImpl(
    private val generatorHistoryRepository: GeneratorHistoryRepository,
) : RemoveGeneratorHistoryById {
    override fun invoke(ids: Set<String>) = generatorHistoryRepository
        .removeByIds(ids)
}
