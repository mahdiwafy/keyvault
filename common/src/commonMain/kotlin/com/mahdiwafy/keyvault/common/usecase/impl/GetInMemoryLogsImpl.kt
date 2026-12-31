package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.logging.inmemory.InMemoryLogRepository
import com.mahdiwafy.keyvault.common.usecase.GetInMemoryLogs

class GetInMemoryLogsImpl(
    private val inMemoryLogRepository: InMemoryLogRepository,
) : GetInMemoryLogs {
    override fun invoke() = inMemoryLogRepository
        .get()
}
