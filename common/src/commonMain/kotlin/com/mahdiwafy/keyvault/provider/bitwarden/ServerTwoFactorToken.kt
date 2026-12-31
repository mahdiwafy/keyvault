package com.mahdiwafy.keyvault.provider.bitwarden

import arrow.optics.optics
import com.mahdiwafy.keyvault.provider.bitwarden.model.TwoFactorProviderType

@optics
data class ServerTwoFactorToken(
    val token: String,
    val provider: TwoFactorProviderType,
    val remember: Boolean = false,
) {
    companion object
}
