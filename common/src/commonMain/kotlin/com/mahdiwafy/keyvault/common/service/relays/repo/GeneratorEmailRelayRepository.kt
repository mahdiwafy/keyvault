package com.mahdiwafy.keyvault.common.service.relays.repo

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DGeneratorEmailRelay
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BaseRepository

interface GeneratorEmailRelayRepository : BaseRepository<DGeneratorEmailRelay> {
    fun removeAll(): IO<Unit>

    fun removeByIds(
        ids: Set<String>,
    ): IO<Unit>
}
