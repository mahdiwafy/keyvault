package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutAttachmentsOfflineAll

class PutAttachmentsOfflineAllImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutAttachmentsOfflineAll {
    override fun invoke(attachmentsOfflineAll: Boolean): IO<Unit> = settingsReadWriteRepository
        .setAttachmentsOfflineAll(attachmentsOfflineAll)
}
