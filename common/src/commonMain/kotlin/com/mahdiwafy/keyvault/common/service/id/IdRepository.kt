package com.mahdiwafy.keyvault.common.service.id

import com.mahdiwafy.keyvault.common.io.IO

interface IdRepository {
    fun put(id: String): IO<Unit>

    fun get(): IO<String>
}
