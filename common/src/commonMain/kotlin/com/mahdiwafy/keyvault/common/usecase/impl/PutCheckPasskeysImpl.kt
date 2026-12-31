package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutCheckPasskeys

class PutCheckPasskeysImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutCheckPasskeys {
    override fun invoke(checkPasskeys: Boolean): IO<Unit> = settingsReadWriteRepository
        .setCheckPasskeys(checkPasskeys)
}
