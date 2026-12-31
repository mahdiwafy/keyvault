package com.mahdiwafy.keyvault.common.model

import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.usecase.GetGravatarUrl
import com.mahdiwafy.keyvault.feature.favicon.GravatarUrl

sealed interface UsernameVariation2 {
    data class Email(
        val gravatarUrl: GravatarUrl? = null,
    ) : UsernameVariation2

    data object Username : UsernameVariation2

    data object Phone : UsernameVariation2

    data object Ssid : UsernameVariation2

    companion object {
        val default get() = Username

        suspend fun of(
            getGravatarUrl: GetGravatarUrl,
            username: String,
        ) = when (UsernameVariation.of(username)) {
            UsernameVariation.EMAIL -> {
                val gravatarUrl = getGravatarUrl(username)
                    .attempt()
                    .bind()
                    .getOrNull()
                Email(
                    gravatarUrl = gravatarUrl,
                )
            }

            UsernameVariation.PHONE -> Phone
            UsernameVariation.USERNAME -> Username
            else -> default
        }
    }
}
