package com.mahdiwafy.keyvault.apple.core

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioUnit
import com.mahdiwafy.keyvault.common.model.PersistedSession
import com.mahdiwafy.keyvault.common.service.vault.KeyReadWriteRepository
import kotlinx.coroutines.flow.flowOf

/** An extension must neither restore nor overwrite the containing app's saved key. */
internal class AutofillSessionRepository : KeyReadWriteRepository {
    override fun get() = flowOf<PersistedSession?>(null)

    override fun put(session: PersistedSession?): IO<Unit> = ioUnit()
}
