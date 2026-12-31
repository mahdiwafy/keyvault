package com.mahdiwafy.keyvault.common.service.download

import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenToken
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenCipherRepository
import com.mahdiwafy.keyvault.provider.bitwarden.repository.ServiceTokenRepository
import com.mahdiwafy.keyvault.provider.bitwarden.transport.BitwardenHttpClientProvider
import com.mahdiwafy.keyvault.provider.bitwarden.transport.AccountHttpClient
import com.mahdiwafy.keyvault.provider.bitwarden.transport.accountClientForUrl

fun interface BitwardenAttachmentHttpClientProvider {
    suspend operator fun invoke(localCipherId: String, url: String): AccountHttpClient
}

internal class BitwardenAttachmentHttpClientProviderImpl(
    private val tokenRepository: ServiceTokenRepository,
    private val cipherRepository: BitwardenCipherRepository,
    private val httpClientProvider: BitwardenHttpClientProvider,
) : BitwardenAttachmentHttpClientProvider {
    override suspend fun invoke(localCipherId: String, url: String): AccountHttpClient {
        val cipher = requireNotNull(cipherRepository.getById(localCipherId).bind())
        val token = tokenRepository.getById(AccountId(cipher.accountId)).bind() as? BitwardenToken
        return httpClientProvider.accountClientForUrl(requireNotNull(token).env.back(), url)
    }
}
