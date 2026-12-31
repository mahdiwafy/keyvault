package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.android.downloader.journal.GeneratorHistoryRepository
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.usecase.RemoveGeneratorHistory

class RemoveGeneratorHistoryImpl(
    private val generatorHistoryRepository: GeneratorHistoryRepository,
) : RemoveGeneratorHistory {
    override fun invoke(): IO<Unit> = generatorHistoryRepository
        .removeAll()
}
