package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.logging.inmemory.InMemoryLogRepository
import com.mahdiwafy.keyvault.common.usecase.GetInMemoryLogsEnabled
import kotlinx.coroutines.flow.Flow

class GetInMemoryLogsEnabledImpl(
    private val inMemoryLogRepository: InMemoryLogRepository,
) : GetInMemoryLogsEnabled {
    override val value: Boolean
        get() = inMemoryLogRepository.isEnabled

    override fun invoke(): Flow<Boolean> = inMemoryLogRepository
        .getEnabled()
}
