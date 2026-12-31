package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutCheckPinPasswords

class PutCheckPinPasswordsImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutCheckPinPasswords {
    override fun invoke(checkPinPasswords: Boolean): IO<Unit> = settingsReadWriteRepository
        .setCheckPinPasswords(checkPinPasswords)
}
