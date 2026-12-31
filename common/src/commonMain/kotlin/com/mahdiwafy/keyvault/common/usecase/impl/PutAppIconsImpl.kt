package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutAppIcons

class PutAppIconsImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutAppIcons {
    override fun invoke(appIcons: Boolean): IO<Unit> = settingsReadWriteRepository
        .setAppIcons(appIcons)
}
