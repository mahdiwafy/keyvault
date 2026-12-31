package com.mahdiwafy.keyvault.apple

import com.mahdiwafy.keyvault.common.model.PIN_CODE_MAX_LENGTH as SHARED_PIN_CODE_MAX_LENGTH
import com.mahdiwafy.keyvault.common.service.hibp.HIBP_API_TOKEN_LENGTH as SHARED_HIBP_API_TOKEN_LENGTH
import com.mahdiwafy.keyvault.feature.remotepicker.KEEPASS_DATABASE_EXTENSION as SHARED_KEEPASS_DATABASE_EXTENSION

/** Re-exports shared constants to Swift, which can't see the top-level declarations of `:common`. */
object KeyVaultConstants {
    const val HIBP_API_TOKEN_LENGTH = SHARED_HIBP_API_TOKEN_LENGTH
    const val KEEPASS_DATABASE_EXTENSION = SHARED_KEEPASS_DATABASE_EXTENSION
    const val PIN_CODE_MAX_LENGTH = SHARED_PIN_CODE_MAX_LENGTH
}
