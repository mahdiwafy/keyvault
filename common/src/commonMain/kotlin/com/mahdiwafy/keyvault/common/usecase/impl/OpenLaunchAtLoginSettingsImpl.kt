package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.startup.LaunchAtLoginService
import com.mahdiwafy.keyvault.common.usecase.OpenLaunchAtLoginSettings

/** A failure is published in [LaunchAtLoginService.state]. */
class OpenLaunchAtLoginSettingsImpl(
    private val service: LaunchAtLoginService,
) : OpenLaunchAtLoginSettings {
    override fun invoke(): IO<Unit> = {
        service.openSettings()
    }
}
