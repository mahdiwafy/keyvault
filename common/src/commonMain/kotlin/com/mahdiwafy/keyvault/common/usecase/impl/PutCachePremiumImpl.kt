package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutCachePremium

class PutCachePremiumImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutCachePremium {
    override fun invoke(premium: Boolean): IO<Unit> = settingsReadWriteRepository
        .setCachePremium(premium)
}
