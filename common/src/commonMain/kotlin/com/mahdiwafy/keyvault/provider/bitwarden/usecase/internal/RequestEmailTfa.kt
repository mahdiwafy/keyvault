package com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.usecase.DeviceIdUseCase
import com.mahdiwafy.keyvault.provider.bitwarden.ServerEnv
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.api
import com.mahdiwafy.keyvault.provider.bitwarden.api.builder.requestEmailCode
import com.mahdiwafy.keyvault.provider.bitwarden.api.obtainSecrets
import com.mahdiwafy.keyvault.provider.bitwarden.entity.TwoFactorEmailRequestEntity
import com.mahdiwafy.keyvault.provider.bitwarden.transport.BitwardenHttpClientProvider

interface RequestEmailTfa : (
    ServerEnv,
    String, // email
    String, // password
) -> IO<Unit>

class RequestEmailTfaImpl(
    private val deviceIdUseCase: DeviceIdUseCase,
    private val cryptoGenerator: CryptoGenerator,
    private val base64Service: Base64Service,
    private val httpClientProvider: BitwardenHttpClientProvider,
) : RequestEmailTfa {
    override fun invoke(
        env: ServerEnv,
        email: String,
        password: String,
    ): IO<Unit> = ioEffect {
        val secrets = obtainSecrets(
            cryptoGenerator = cryptoGenerator,
            httpClient = httpClientProvider.client(env),
            env = env,
            email = email,
            password = password,
        )
        val request = TwoFactorEmailRequestEntity(
            email = email,
            masterPasswordHash = base64Service.encodeToString(secrets.passwordKey),
            deviceIdentifier = deviceIdUseCase().bind(),
        )
        env.api.twoFactor.requestEmailCode(
            httpClient = httpClientProvider.client(env),
            env = env,
            model = request,
        )
    }
}
