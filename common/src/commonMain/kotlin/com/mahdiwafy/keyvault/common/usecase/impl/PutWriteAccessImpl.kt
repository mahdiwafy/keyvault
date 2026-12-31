package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutWriteAccess

class PutWriteAccessImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutWriteAccess {
    override fun invoke(writeAccess: Boolean): IO<Unit> = settingsReadWriteRepository
        .setWriteAccess(writeAccess)
}
