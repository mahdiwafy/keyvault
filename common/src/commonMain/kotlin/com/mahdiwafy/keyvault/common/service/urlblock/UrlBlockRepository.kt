package com.mahdiwafy.keyvault.common.service.urlblock

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DGlobalUrlBlock
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BaseRepository

interface UrlBlockRepository : BaseRepository<DGlobalUrlBlock> {
    fun removeAll(): IO<Unit>

    fun removeByIds(
        ids: Set<String>,
    ): IO<Unit>
}
