package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutConcealFields

class PutConcealFieldsImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutConcealFields {
    override fun invoke(concealFields: Boolean): IO<Unit> = settingsReadWriteRepository
        .setConcealFields(concealFields)
}
