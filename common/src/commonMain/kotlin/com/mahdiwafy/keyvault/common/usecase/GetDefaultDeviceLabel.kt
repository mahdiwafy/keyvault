package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO

/**
 * Returns the name this device suggests for itself when it joins a sync
 * group, using a localized fallback when its system name is unavailable.
 */
interface GetDefaultDeviceLabel : () -> IO<String>
