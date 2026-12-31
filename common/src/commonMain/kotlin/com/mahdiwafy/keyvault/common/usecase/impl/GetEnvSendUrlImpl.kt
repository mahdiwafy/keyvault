package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.DSend
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.service.text.url
import com.mahdiwafy.keyvault.common.usecase.GetEnvSendUrl
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.buildSendUrl
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenTokenRepository

class GetEnvSendUrlImpl(
    private val tokenRepository: BitwardenTokenRepository,
    private val base64Service: Base64Service,
) : GetEnvSendUrl {
    override fun invoke(
        send: DSend,
    ): IO<String> = tokenRepository
        .getById(AccountId(send.accountId))
        .effectMap { token ->
            val baseUrl = token?.env?.back()?.buildSendUrl()
            requireNotNull(baseUrl) { "Failed to get base send url." }

            val accessId = send.accessId.takeIf { it.isNotEmpty() }
            requireNotNull(accessId) { "Failed to get access id." }

            val sendUrl = buildString {
                append(baseUrl)
                append(accessId)
                append('/')

                val key = send.keyBase64
                    ?.let(base64Service::url)
                if (key != null) {
                    append(key)
                }
            }
            sendUrl
        }
}
