package com.mahdiwafy.keyvault.android.companion

import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.file.FileService
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.usecase.CipherUnsecureUrlCheck
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.DeviceIdUseCase
import com.mahdiwafy.keyvault.feature.auth.companion.CompanionAuthBridgeAndroid
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.provider.bitwarden.transport.BitwardenHttpClientFactory
import com.mahdiwafy.keyvault.provider.bitwarden.transport.BitwardenHttpClientProvider
import com.mahdiwafy.keyvault.provider.bitwarden.transport.BitwardenHttpClientProviderImpl
import com.mahdiwafy.keyvault.provider.bitwarden.transport.MutualTlsService
import com.mahdiwafy.keyvault.provider.bitwarden.transport.MutualTlsServiceNative
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.DiscoverBitwardenServer
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.RequestEmailTfa
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.RequestEmailTfaImpl
import io.ktor.client.HttpClient
import kotlinx.serialization.json.Json

/**
 * Dependencies of the screen that signs a watch in to Bitwarden.
 *
 * The phone signs the watch in without unlocking its own vault, so
 * everything comes from the root scope, never from the vault session.
 * The screen owns an instance and closes it when it leaves.
 */
class CompanionBitwardenLoginDependencies(
    httpClient: HttpClient,
    httpClientFactory: BitwardenHttpClientFactory,
    val companionAuthBridge: CompanionAuthBridgeAndroid,
    val cryptoGenerator: CryptoGenerator,
    val base64Service: Base64Service,
    val deviceIdUseCase: DeviceIdUseCase,
    val json: Json,
    val cipherUnsecureUrlCheck: CipherUnsecureUrlCheck,
    val dateFormatter: DateFormatter,
    val fileService: FileService,
    val confirmationRouteFactory: ConfirmationRouteFactory,
    val discoverBitwardenServer: DiscoverBitwardenServer,
) : AutoCloseable {
    val httpClientProvider: BitwardenHttpClientProvider = BitwardenHttpClientProviderImpl(
        httpClient = httpClient,
        factory = httpClientFactory,
    )

    val requestEmailTfa: RequestEmailTfa = RequestEmailTfaImpl(
        deviceIdUseCase = deviceIdUseCase,
        cryptoGenerator = cryptoGenerator,
        base64Service = base64Service,
        httpClientProvider = httpClientProvider,
    )

    val mutualTlsService: MutualTlsService = MutualTlsServiceNative()

    override fun close() {
        httpClientProvider.close()
    }
}
