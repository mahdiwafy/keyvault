package com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.usecase.DeviceIdUseCase
import com.mahdiwafy.keyvault.provider.bitwarden.ServerEnv
import com.mahdiwafy.keyvault.provider.bitwarden.ServerTwoFactorToken
import com.mahdiwafy.keyvault.provider.bitwarden.api.login
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenTokenRepository
import com.mahdiwafy.keyvault.provider.bitwarden.transport.BitwardenHttpClientProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.Json

/**
 * @author Wafy
 */
class AddAccountImpl(
    private val deviceIdUseCase: DeviceIdUseCase,
    private val cryptoGenerator: CryptoGenerator,
    private val base64Service: Base64Service,
    private val httpClientProvider: BitwardenHttpClientProvider,
    private val json: Json,
    private val tokenRepository: BitwardenTokenRepository,
    private val saveAccount: SaveBitwardenAccount,
) : AddAccount {
    override fun invoke(
        accountId: String?,
        env: ServerEnv,
        twoFactorToken: ServerTwoFactorToken?,
        clientSecret: String?,
        email: String,
        password: String,
    ): IO<AccountId> = ioEffect(Dispatchers.Default) {
        // Checked before signing in to the server.
        if (accountId == null) tokenRepository.requireNewAccount(email, env)
        val (cryptoSecrets, apiSecrets) = login(
            deviceIdUseCase = deviceIdUseCase,
            cryptoGenerator = cryptoGenerator,
            base64Service = base64Service,
            httpClient = httpClientProvider.client(env),
            json = json,
            env = env,
            twoFactorToken = twoFactorToken,
            clientSecret = clientSecret?.takeUnless { it.isBlank() },
            email = email,
            password = password,
        )
        base64Service.bitwardenToken(
            id = accountId ?: cryptoGenerator.uuid(),
            secrets = cryptoSecrets,
            login = apiSecrets,
            email = email,
            env = env,
        )
    }.let { saveAccount(it, existingAccountId = accountId) }
}
