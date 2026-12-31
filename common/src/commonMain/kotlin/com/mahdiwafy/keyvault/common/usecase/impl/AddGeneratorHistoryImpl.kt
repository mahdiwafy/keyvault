package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.android.downloader.journal.GeneratorHistoryRepository
import com.mahdiwafy.keyvault.common.model.DGeneratorHistory
import com.mahdiwafy.keyvault.common.usecase.AddGeneratorHistory

class AddGeneratorHistoryImpl(
    private val generatorHistoryRepository: GeneratorHistoryRepository,
) : AddGeneratorHistory {
    override fun invoke(model: DGeneratorHistory) = generatorHistoryRepository
        .put(model)
}
