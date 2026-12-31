package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.service.startup.LaunchAtLoginService
import com.mahdiwafy.keyvault.common.usecase.PutLaunchAtLogin

/** A failure is published in [LaunchAtLoginService.state]. */
class PutLaunchAtLoginImpl(
    private val service: LaunchAtLoginService,
) : PutLaunchAtLogin {
    override fun invoke(enabled: Boolean): IO<Unit> = {
        service.setEnabled(enabled)
    }
}
