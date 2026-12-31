package com.mahdiwafy.keyvault.common.service.gpmprivapps

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DPrivilegedApp
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BaseRepository

interface UserPrivilegedAppRepository : BaseRepository<DPrivilegedApp> {
    fun removeAll(): IO<Unit>

    fun removeByIds(
        ids: Set<String>,
    ): IO<Unit>
}
