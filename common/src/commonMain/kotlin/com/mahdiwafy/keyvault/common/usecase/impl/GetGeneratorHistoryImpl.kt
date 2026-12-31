package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.android.downloader.journal.GeneratorHistoryRepository
import com.mahdiwafy.keyvault.common.usecase.GetGeneratorHistory

class GetGeneratorHistoryImpl(
    generatorHistoryRepository: GeneratorHistoryRepository,
) : GetGeneratorHistory {
    private val sharedFlow = generatorHistoryRepository.get()

    override fun invoke() = sharedFlow
}
