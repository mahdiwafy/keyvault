package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutCheckPwnedPasswords

class PutCheckPwnedPasswordsImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutCheckPwnedPasswords {
    override fun invoke(checkPwnedPasswords: Boolean): IO<Unit> = settingsReadWriteRepository
        .setCheckPwnedPasswords(checkPwnedPasswords)
}
