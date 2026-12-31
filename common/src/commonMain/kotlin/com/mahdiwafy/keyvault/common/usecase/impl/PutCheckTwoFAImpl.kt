package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutCheckTwoFA

class PutCheckTwoFAImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutCheckTwoFA {
    override fun invoke(checkTwoFA: Boolean): IO<Unit> = settingsReadWriteRepository
        .setCheckTwoFA(checkTwoFA)
}
