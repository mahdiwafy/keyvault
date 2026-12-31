package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetAttachmentsOfflineAll
import kotlinx.coroutines.flow.distinctUntilChanged

class GetAttachmentsOfflineAllImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetAttachmentsOfflineAll {
    private val sharedFlow = settingsReadRepository.getAttachmentsOfflineAll()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
