package com.mahdiwafy.keyvault.common.model

import com.mahdiwafy.keyvault.feature.auth.common.util.REGEX_EMAIL
import com.mahdiwafy.keyvault.feature.auth.common.util.REGEX_PHONE_NUMBER

enum class UsernameVariation {
    USERNAME,
    EMAIL,
    PHONE,
    SSID,
    ;

    companion object {
        val default get() = USERNAME

        fun of(username: String) = when {
            REGEX_EMAIL.matches(username) -> EMAIL
            REGEX_PHONE_NUMBER.matches(username) -> PHONE
            else -> default
        }
    }
}
