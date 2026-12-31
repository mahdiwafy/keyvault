package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetWebDavTransactions
import kotlinx.coroutines.flow.distinctUntilChanged

class GetWebDavTransactionsImpl(
    settingsReadRepository: SettingsReadRepository,
) : GetWebDavTransactions {
    private val sharedFlow = settingsReadRepository.getWebDavTransactions()
        .distinctUntilChanged()

    override fun invoke() = sharedFlow
}
