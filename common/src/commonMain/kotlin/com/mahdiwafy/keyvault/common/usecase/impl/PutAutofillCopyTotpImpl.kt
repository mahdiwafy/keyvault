package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutAutofillCopyTotp

class PutAutofillCopyTotpImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutAutofillCopyTotp {
    override fun invoke(copyTotp: Boolean): IO<Unit> = settingsReadWriteRepository
        .setAutofillCopyTotp(copyTotp)
}
