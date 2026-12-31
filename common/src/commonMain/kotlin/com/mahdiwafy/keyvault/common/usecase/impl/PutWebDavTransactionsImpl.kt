package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutWebDavTransactions

class PutWebDavTransactionsImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutWebDavTransactions {
    override fun invoke(webDavTransactions: Boolean): IO<Unit> = settingsReadWriteRepository
        .setWebDavTransactions(webDavTransactions)
}
