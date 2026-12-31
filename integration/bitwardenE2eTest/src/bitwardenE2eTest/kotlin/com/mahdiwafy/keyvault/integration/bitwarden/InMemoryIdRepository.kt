package com.mahdiwafy.keyvault.integration.bitwarden

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.id.IdRepository

internal class InMemoryIdRepository : IdRepository {
    @Volatile
    private var id = ""

    override fun put(id: String): IO<Unit> = ioEffect {
        this.id = id
    }

    override fun get(): IO<String> = ioEffect {
        id
    }
}
