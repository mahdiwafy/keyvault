package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.state.StateRepository
import com.mahdiwafy.keyvault.common.service.state.impl.toSchema
import com.mahdiwafy.keyvault.common.usecase.PutScreenState
import com.mahdiwafy.keyvault.feature.crashlytics.crashlyticsTap
import kotlinx.io.IOException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class PutScreenStateImpl(
    private val stateRepository: StateRepository,
) : PutScreenState {
    private class FailedToSaveScreenStateException(
        message: String,
        e: Throwable,
    ) : IOException(message, e)

    override fun invoke(key: String, state: Map<String, Any?>): IO<Unit> = stateRepository
        .put(key, state)
        // We have tried to save something that is not
        // serializable. Notify the developer so he has
        // a chance to fix it.
        .crashlyticsTap { e ->
            val schema = Json.encodeToString(state.toSchema())
            FailedToSaveScreenStateException(
                message = schema,
                e = e,
            )
        }
}
