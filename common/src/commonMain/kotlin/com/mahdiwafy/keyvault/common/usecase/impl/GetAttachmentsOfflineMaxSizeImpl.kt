package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetAttachmentsOfflineMaxSize
import kotlinx.coroutines.flow.distinctUntilChanged

class GetAttachmentsOfflineMaxSizeImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetAttachmentsOfflineMaxSize {
    private val sharedFlow = settingsReadRepository.getAttachmentsOfflineMaxSize()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
