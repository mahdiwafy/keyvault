package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.logging.inmemory.InMemoryLogRepository
import com.mahdiwafy.keyvault.common.usecase.PutInMemoryLogsEnabled

class PutInMemoryLogsEnabledImpl(
    private val inMemoryLogRepository: InMemoryLogRepository,
) : PutInMemoryLogsEnabled {
    override fun invoke(inMemoryLogsEnabled: Boolean): IO<Unit> = inMemoryLogRepository
        .setEnabled(inMemoryLogsEnabled)
}
