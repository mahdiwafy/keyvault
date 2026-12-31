package com.mahdiwafy.keyvault.common.service.gpmprivapps

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DPrivilegedApp

interface PrivilegedAppsService {
    fun get(): IO<String>

    fun stringify(
        privilegedApps: List<DPrivilegedApp>,
    ): IO<String>
}
