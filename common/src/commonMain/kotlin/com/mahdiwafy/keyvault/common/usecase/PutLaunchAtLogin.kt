package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO

/**
 * Registers / unregisters the app to launch at login
 */
interface PutLaunchAtLogin : (Boolean) -> IO<Unit>
