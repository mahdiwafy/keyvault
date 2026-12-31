package com.mahdiwafy.keyvault

import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.service.startup.LaunchAtLoginRegistration
import com.mahdiwafy.keyvault.common.service.startup.LaunchAtLoginService
import com.mahdiwafy.keyvault.common.service.startup.LaunchAtLoginStatus
import com.mahdiwafy.keyvault.common.service.startup.impl.LaunchAtLoginServiceImpl
import com.mahdiwafy.keyvault.util.launchatlogin.LaunchAtLogin
import com.mahdiwafy.keyvault.util.launchatlogin.LaunchAtLoginTarget
import com.mahdiwafy.keyvault.util.launchatlogin.LaunchAtLoginStatus as NativeLaunchAtLoginStatus
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

internal class MacosLaunchAtLoginService(
    readStatus: () -> NativeLaunchAtLoginStatus,
    writeEnabled: (Boolean) -> NativeLaunchAtLoginStatus,
    showSettings: () -> Unit,
    logRepository: LogRepository,
    dispatcher: CoroutineDispatcher,
) : LaunchAtLoginService by LaunchAtLoginServiceImpl(
    createRegistration = { MacosLaunchAtLoginRegistration(readStatus, writeEnabled, showSettings) },
    logRepository = logRepository,
    dispatcher = dispatcher,
) {
    constructor(logRepository: LogRepository) : this(LaunchAtLogin(LaunchAtLoginTarget.MacOSMainApp), logRepository)

    private constructor(client: LaunchAtLogin, logRepository: LogRepository) : this(
        readStatus = client::status,
        writeEnabled = client::setEnabled,
        showSettings = client::openSettings,
        logRepository = logRepository,
        dispatcher = Dispatchers.IO,
    )
}

private class MacosLaunchAtLoginRegistration(
    private val readStatus: () -> NativeLaunchAtLoginStatus,
    private val writeEnabled: (Boolean) -> NativeLaunchAtLoginStatus,
    private val showSettings: () -> Unit,
) : LaunchAtLoginRegistration {
    override suspend fun status() = readStatus().toLaunchAtLoginStatus()

    override suspend fun setEnabled(enabled: Boolean) = writeEnabled(enabled).toLaunchAtLoginStatus()

    override suspend fun openSettings() = showSettings()
}

private fun NativeLaunchAtLoginStatus.toLaunchAtLoginStatus() = LaunchAtLoginStatus.valueOf(name)
