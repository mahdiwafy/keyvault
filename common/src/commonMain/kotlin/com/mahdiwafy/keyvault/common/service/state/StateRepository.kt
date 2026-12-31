package com.mahdiwafy.keyvault.common.service.state

import com.mahdiwafy.keyvault.common.io.IO
import kotlinx.coroutines.flow.Flow

interface StateRepository {
    fun put(
        key: String,
        model: Map<String, Any?>,
    ): IO<Unit>

    fun get(key: String): Flow<Map<String, Any?>>
}
