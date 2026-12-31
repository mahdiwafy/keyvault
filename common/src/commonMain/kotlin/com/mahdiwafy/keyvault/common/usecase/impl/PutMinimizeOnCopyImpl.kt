package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutMinimizeOnCopy

class PutMinimizeOnCopyImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutMinimizeOnCopy {
    override fun invoke(minimizeOnCopy: Boolean): IO<Unit> = settingsReadWriteRepository
        .setMinimizeOnCopy(minimizeOnCopy)
}
