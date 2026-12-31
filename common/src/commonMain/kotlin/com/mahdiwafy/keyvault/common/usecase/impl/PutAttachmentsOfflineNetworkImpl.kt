package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AttachmentsOfflineNetwork
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutAttachmentsOfflineNetwork

class PutAttachmentsOfflineNetworkImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutAttachmentsOfflineNetwork {
    override fun invoke(network: AttachmentsOfflineNetwork): IO<Unit> = settingsReadWriteRepository
        .setAttachmentsOfflineNetwork(network)
}
