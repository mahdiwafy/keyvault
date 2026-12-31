package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutDebugPremium

class PutDebugPremiumImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutDebugPremium {
    override fun invoke(premium: Boolean): IO<Unit> = settingsReadWriteRepository
        .setDebugPremium(premium)
}
