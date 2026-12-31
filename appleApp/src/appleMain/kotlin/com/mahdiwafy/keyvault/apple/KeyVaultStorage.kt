package com.mahdiwafy.keyvault.apple

import com.mahdiwafy.keyvault.platform.appleAppGroupContainerPath
import com.mahdiwafy.keyvault.platform.prepareAppleStorage

/** Storage preflight that is safe to call from Swift before constructing KeyVaultCore. */
object KeyVaultStorage {
    /** Returns a localization key on failure; failed resolution is never cached. */
    fun prepare(): String? = prepareAppleStorage()

    fun sharedContainerPath(): String? = if (prepare() == null) appleAppGroupContainerPath() else null
}
