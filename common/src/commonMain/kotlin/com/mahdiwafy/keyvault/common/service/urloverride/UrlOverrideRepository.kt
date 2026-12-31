package com.mahdiwafy.keyvault.common.service.urloverride

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DGlobalUrlOverride
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BaseRepository

interface UrlOverrideRepository : BaseRepository<DGlobalUrlOverride> {
    fun removeAll(): IO<Unit>

    fun removeByIds(
        ids: Set<String>,
    ): IO<Unit>
}
