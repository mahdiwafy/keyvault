package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO

/**
 * Opens the OS settings for launch at login.
 */
interface OpenLaunchAtLoginSettings : () -> IO<Unit>
