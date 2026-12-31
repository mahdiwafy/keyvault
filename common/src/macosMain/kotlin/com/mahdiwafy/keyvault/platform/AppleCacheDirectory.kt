package com.mahdiwafy.keyvault.platform

import com.mahdiwafy.keyvault.util.io.resolve

internal actual fun appleKeyVaultCacheDirectory(): LocalPath =
    appleKeyVaultDataDirectory().resolve("cache")
