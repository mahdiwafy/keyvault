package com.mahdiwafy.keyvault.common.service.logging.inmemory

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.Log
import com.mahdiwafy.keyvault.common.service.logging.LogRepositoryChild
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.Flow

interface InMemoryLogRepository : LogRepositoryChild {
    val isEnabled: Boolean

    fun setEnabled(enabled: Boolean): IO<Unit>

    fun getEnabled(): Flow<Boolean>

    fun get(): Flow<ImmutableList<Log>>
}
