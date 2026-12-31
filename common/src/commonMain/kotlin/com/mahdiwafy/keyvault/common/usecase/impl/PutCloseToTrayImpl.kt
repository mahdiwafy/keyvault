package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutCloseToTray

class PutCloseToTrayImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutCloseToTray {
    override fun invoke(closeToTray: Boolean): IO<Unit> = settingsReadWriteRepository
        .setCloseToTray(closeToTray)
}
