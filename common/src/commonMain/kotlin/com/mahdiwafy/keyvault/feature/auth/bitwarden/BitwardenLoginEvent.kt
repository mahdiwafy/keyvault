package com.mahdiwafy.keyvault.feature.auth.bitwarden

import com.mahdiwafy.keyvault.feature.auth.bitwarden.twofactor.BitwardenLoginTwofaRoute

/**
 * @author Wafy
 */
sealed interface BitwardenLoginEvent {
    sealed interface Error : BitwardenLoginEvent {
        data class OtpRequired(
            val args: BitwardenLoginTwofaRoute.Args,
        ) : Error
    }
}