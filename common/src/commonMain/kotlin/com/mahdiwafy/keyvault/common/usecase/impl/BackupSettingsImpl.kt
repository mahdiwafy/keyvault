package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.BackupSettings

class BackupSettingsImpl(
    private val settingsReadRepository: SettingsReadRepository,
) : BackupSettings {
    override fun invoke(): IO<Unit> = settingsReadRepository
        .backup()
        .effectMap {
            // For now we only print the contents of the
            // backup for testing purposes.
            println(it)
        }
}
