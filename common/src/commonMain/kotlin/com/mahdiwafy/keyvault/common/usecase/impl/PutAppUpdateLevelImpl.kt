package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.AppUpdateLevel
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutAppUpdateLevel

class PutAppUpdateLevelImpl(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutAppUpdateLevel {
    override fun invoke(level: AppUpdateLevel): IO<Unit> = settingsReadWriteRepository
        .setAppUpdateLevel(level)
}
