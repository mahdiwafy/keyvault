package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutAttachmentsOfflineMaxSize

class PutAttachmentsOfflineMaxSizeImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutAttachmentsOfflineMaxSize {
    override fun invoke(maxSize: Long): IO<Unit> = settingsReadWriteRepository
        .setAttachmentsOfflineMaxSize(maxSize)
}
