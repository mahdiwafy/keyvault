package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutCheckPwnedServices

class PutCheckPwnedServicesImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutCheckPwnedServices {
    override fun invoke(checkPwnedServices: Boolean): IO<Unit> = settingsReadWriteRepository
        .setCheckPwnedServices(checkPwnedServices)
}
