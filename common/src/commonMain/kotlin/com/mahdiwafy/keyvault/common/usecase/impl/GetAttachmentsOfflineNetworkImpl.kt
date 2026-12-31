package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetAttachmentsOfflineNetwork
import kotlinx.coroutines.flow.distinctUntilChanged

class GetAttachmentsOfflineNetworkImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetAttachmentsOfflineNetwork {
    private val sharedFlow = settingsReadRepository.getAttachmentsOfflineNetwork()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
